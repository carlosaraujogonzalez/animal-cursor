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

    private boolean sleeping, looping;
    private long nextHappy = Long.MIN_VALUE;

    Sounds(EnumMap<Cue, Clip> loaded) { clips.putAll(loaded); }

    Sounds() {
        for (Cue cue : Cue.values()) {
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

    boolean available() { return !clips.isEmpty(); }

    void volume(double value) {
        volume = value;
        if (volume <= 0) stopEffect();
        else if (playing != null) gain(playing, volume);
        syncPurr();
    }

    private static void gain(Clip clip, double level) {
        var control = (FloatControl)clip.getControl(FloatControl.Type.MASTER_GAIN);
        control.setValue(Math.clamp((float)(20*Math.log10(level)), control.getMinimum(), control.getMaximum()));
    }

    // The looping clip is independent of one-shot sounds, including previews.
    private void syncPurr() {
        Clip purr = clips.get(Cue.SLEEP);
        if (purr == null) return;
        if (!sleeping || volume <= 0) {
            if (looping) purr.stop();
            looping = false;
            return;
        }
        gain(purr, volume * .65);
        if (!looping) {
            purr.setFramePosition(0);
            purr.loop(Clip.LOOP_CONTINUOUSLY);
            looping = true;
        }
    }

    void change(Motion.Pose before, Motion.Pose after, long now, Personality profile) {
        if (before == after) return;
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
        clips.values().forEach(Clip::close);
    }
}
