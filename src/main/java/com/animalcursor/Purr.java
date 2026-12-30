package com.animalcursor;

import javax.sound.sampled.*;
import java.io.IOException;

// Feed the mixer only the frames it can accept without blocking the JavaFX pulse.
final class Purr implements AutoCloseable {
    private final SourceDataLine line;
    private final byte[] pcm;
    private final byte[] buffer;
    private int position;
    private double level;

    Purr(SourceDataLine line) throws IOException, UnsupportedAudioFileException, LineUnavailableException {
        this.line = line;
        try (var wav = AudioSystem.getAudioInputStream(Purr.class.getResource("/cat/sleep.wav"))) {
            var format = wav.getFormat();
            if (format.getFrameSize()!=2 || format.isBigEndian() || format.getSampleSizeInBits()!=16
                    || !AudioFormat.Encoding.PCM_SIGNED.equals(format.getEncoding()))
                throw new UnsupportedAudioFileException("Se esperaba PCM de 16 bits mono");
            pcm = wav.readAllBytes();
            if (pcm.length == 0) throw new IOException("Ronroneo vacío");
            buffer = new byte[2*(int)(format.getSampleRate()*.16)];
            line.open(format, buffer.length);
        }
    }

    void volume(double value) {
        boolean wasOn = level > 0;
        level = value;
        if (value <= 0 && wasOn) {
            line.stop();
            line.flush();
            position = 0;
        } else if (value > 0 && !wasOn) {
            line.start();
            pump();
        }
    }

    void pump() {
        if (level <= 0) return;
        int n = Math.min(buffer.length, line.available()) & ~1;
        if (n == 0) return;
        int index = position;
        for (int i=0; i<n; i+=2) {
            int sample = (pcm[index]&255) | (pcm[index+1]<<8);
            int scaled = (int)Math.round(sample*level);
            buffer[i] = (byte)scaled;
            buffer[i+1] = (byte)(scaled>>8);
            index += 2;
            if (index == pcm.length) index = 0;
        }
        position = (position + line.write(buffer,0,n)) % pcm.length;
    }

    @Override public void close() {
        volume(0);
        line.close();
    }
}
