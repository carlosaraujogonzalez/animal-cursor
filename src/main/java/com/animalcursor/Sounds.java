package com.animalcursor;

import javax.sound.sampled.*;
import java.util.EnumMap;
import java.util.concurrent.ThreadLocalRandom;

final class Sounds implements AutoCloseable {
    enum Cue { TAP, SLEEP, WAKE, CHIRP, HAPPY, YAWN }

    static final class Events {
        private long nextTap = Long.MIN_VALUE;

        Cue select(Motion.Pose before, Motion.Pose after, long now) {
            if (before == after) return null;
            if (after == Motion.Pose.SLEEP) return Cue.SLEEP;
            if (before == Motion.Pose.SLEEP) return Cue.WAKE;
            if (after == Motion.Pose.LIE) return Cue.YAWN;
            if (after == Motion.Pose.TAP && now >= nextTap) {
                nextTap = now + 1500;
                return Cue.TAP;
            }
            return null;
        }
    }

    private final EnumMap<Cue, Clip> clips = new EnumMap<>(Cue.class);
    private final Events events = new Events();
    private double volume;
    private Clip playing;

    private boolean sleeping, previewing, petting;

    void petting(boolean active) {
        if (active == petting) return;
        petting = active;
        syncPurr();
    }
    private long nextHappy = Long.MIN_VALUE;

    private Purr purr;

    Sounds(Purr purr) { this.purr = purr; }

    Sounds() {
        SourceDataLine line = null;
        try {
            line = AudioSystem.getSourceDataLine(new AudioFormat(22050,16,1,true,false));
            purr = new Purr(line);
        } catch (Exception ex) {
            if (line != null) line.close();
            System.err.println("Ronroneo no disponible · " + ex);
        }
        for (Cue cue : Cue.values()) {
            if (cue == Cue.SLEEP) continue;
            Clip clip = null;
            String name = cue.name().toLowerCase(java.util.Locale.ROOT);
            try (var stream = AudioSystem.getAudioInputStream(getClass().getResource("/cat/"+name+".wav"))) {
                clip = AudioSystem.getClip();
                clip.open(stream);
                if (!clip.isControlSupported(FloatControl.Type.MASTER_GAIN))
                    throw new IllegalStateException("El dispositivo no permite ajustar el volumen");
                clips.put(cue, clip);
            } catch (Exception ex) {
                if (clip != null) clip.close();
                System.err.println("Audio no disponible para " + name + " · " + ex);
            }
        }
    }

    boolean available() { return purr != null || !clips.isEmpty(); }

    boolean hasPurr() { return purr != null; }

    void previewPurr(boolean enabled) {
        previewing = enabled && volume > 0;
        syncPurr();
    }

    void volume(double value) {
        volume = value;
        if (volume <= 0) { previewing = false; stopEffect(); }
        else if (playing != null) gain(playing, volume);
        syncPurr();
    }

    private static void gain(Clip clip, double level) {
        var control = (FloatControl)clip.getControl(FloatControl.Type.MASTER_GAIN);
        control.setValue(Math.clamp((float)(20*Math.log10(level)), control.getMinimum(), control.getMaximum()));
    }

    private void syncPurr() {
        if (purr != null) purr.volume(sleeping || previewing || petting ? volume : 0);
    }

    void change(Motion.Pose before, Motion.Pose after, long now, Personality profile) {
        if (before == after) {
            if (purr != null) purr.pump();
            return;
        }
        sleeping = after == Motion.Pose.SLEEP;
        if (sleeping) stopEffect();
        syncPurr();
        var cue = events.select(before, after, now);
        if (cue == Cue.WAKE) meow();
        else if (cue == Cue.TAP && now >= nextHappy && clips.containsKey(Cue.HAPPY)
                && ThreadLocalRandom.current().nextDouble() < profile.happyChance) {
            nextHappy = now + 12000;
            play(Cue.HAPPY);
        } else if (cue != null && cue != Cue.SLEEP) play(cue);
    }

    void happy() { play(Cue.HAPPY); }

    void meow() {
        boolean chirp = clips.containsKey(Cue.CHIRP)
                && (!clips.containsKey(Cue.WAKE) || ThreadLocalRandom.current().nextBoolean());
        play(chirp ? Cue.CHIRP : Cue.WAKE);
    }

    private void play(Cue cue) {
        if (volume <= 0 || !clips.containsKey(cue)) return;
        stopEffect();
        playing = clips.get(cue);
        gain(playing, volume);
        playing.setFramePosition(0);
        playing.start();
    }

    private void stopEffect() {
        if (playing != null) playing.stop();
        playing = null;
    }

    @Override public void close() {
        volume(0);
        if (purr != null) purr.close();
        clips.values().forEach(Clip::close);
    }
}
