package com.animalcursor;

import javax.sound.sampled.*;
import java.util.EnumMap;

final class Sounds implements AutoCloseable {
    enum Cue { TAP, SLEEP, WAKE }

    static final class Events {
        private long nextTap = Long.MIN_VALUE;

        Cue select(Motion.Pose before, Motion.Pose after, long now) {
            if (before == after) return null;
            if (after == Motion.Pose.SLEEP) return Cue.SLEEP;
            if (before == Motion.Pose.SLEEP) return Cue.WAKE;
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
        if (volume <= 0) stop();
        else if (playing != null) applyGain();
    }

    private void applyGain() {
        var gain = (FloatControl)playing.getControl(FloatControl.Type.MASTER_GAIN);
        gain.setValue(Math.clamp((float)(20*Math.log10(volume)), gain.getMinimum(), gain.getMaximum()));
    }

    void change(Motion.Pose before, Motion.Pose after, long now) {
        var cue = events.select(before, after, now);
        if (cue != null) play(cue);
    }

    void play(Cue cue) {
        if (volume <= 0 || !clips.containsKey(cue)) return;
        stop();
        playing = clips.get(cue);
        applyGain();
        playing.setFramePosition(0);
        playing.start();
    }

    void stop() {
        if (playing != null) playing.stop();
        playing = null;
    }

    @Override public void close() {
        stop();
        clips.values().forEach(Clip::close);
    }
}
