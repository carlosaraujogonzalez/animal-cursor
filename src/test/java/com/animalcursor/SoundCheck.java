package com.animalcursor;

import static com.animalcursor.Motion.Pose.*;
import javax.sound.sampled.*;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Proxy;

public class SoundCheck {
    public static void main(String[] args) throws Exception {
        var events = new Sounds.Events();
        assert events.select(IDLE,TAP,0) == Sounds.Cue.TAP;
        assert events.select(WALK,TAP,1499) == null;
        assert events.select(WALK,TAP,1500) == Sounds.Cue.TAP;
        assert events.select(LIE,SLEEP,30000) == Sounds.Cue.SLEEP;
        assert events.select(SLEEP,SLEEP,31000) == null;
        assert events.select(SLEEP,STRETCH,32000) == Sounds.Cue.WAKE;
        assert events.select(SLEEP,TAP,35000) == Sounds.Cue.WAKE;
        for (String file : new String[]{"tap","sleep","wake","happy","chirp","yawn"}) {
            try (var wav = AudioSystem.getAudioInputStream(SoundCheck.class.getResource("/cat/"+file+".wav"))) {
                assert wav.getFormat().getChannels() == 1;
                assert wav.getFormat().getSampleSizeInBits() == 16;
                assert wav.getFrameLength() > 0;
            }
        }
        assert events.select(SIT,LIE,15000) == Sounds.Cue.YAWN;
        checkLoop();
        for (var profile : Personality.values()) {
            var motion = new Motion(0,0,0);
            motion.profile = profile;
            motion.update(profile.sleepMs-1,0,0,false,32);
            assert motion.pose == LIE;
            motion.update(profile.sleepMs,0,0,false,32);
            assert motion.pose == SLEEP;
        }
        System.out.println("Sound OK");
    }

    private static void checkLoop() throws Exception {
        int[] counts = new int[2];
        var played = new ByteArrayOutputStream();
        var line = (SourceDataLine)Proxy.newProxyInstance(SoundCheck.class.getClassLoader(),
                new Class<?>[]{SourceDataLine.class}, (proxy, method, args) -> {
            switch (method.getName()) {
                case "available" -> { return 1024; }
                case "write" -> {
                    played.write((byte[])args[0],0,(int)args[2]);
                    return args[2];
                }
                case "start" -> counts[0]++;
                case "stop" -> counts[1]++;
            }
            return null;
        });
        try (var sounds = new Sounds(new Purr(line))) {
            sounds.volume(.35);
            sounds.previewPurr(true);
            sounds.previewPurr(false);
            assert counts[0] == 1 && counts[1] == 1;
            sounds.petting(true);
            sounds.petting(true);
            sounds.petting(false);
            assert counts[0] == 2 && counts[1] == 2;
            counts[0] = counts[1] = 0;
            played.reset();
            sounds.change(LIE,SLEEP,30000,Personality.NORMAL);
            for (int i=0; i<900; i++) sounds.change(SLEEP,SLEEP,30000+i*23,Personality.NORMAL);
            byte[] data = played.toByteArray();
            try (var wav = AudioSystem.getAudioInputStream(SoundCheck.class.getResource("/cat/sleep.wav"))) {
                int length = (int)wav.getFrameLength()*2;
                assert data.length > 3*length;
                assert !java.util.Arrays.equals(data,new byte[data.length]);
                for (int i=length;i<data.length;i++) assert data[i] == data[i%length];
            }
            sounds.volume(.5);
            assert counts[0] == 1 && counts[1] == 0;
            sounds.volume(0);
            assert counts[1] == 1;
            sounds.volume(.4);
            assert counts[0] == 2;
            sounds.change(SLEEP,STRETCH,91000,Personality.NORMAL);
            assert counts[1] == 2;
            sounds.change(LIE,SLEEP,130000,Personality.NORMAL);
            sounds.change(SLEEP,TAP,131000,Personality.NORMAL);
            assert counts[1] == 3;
            sounds.change(LIE,SLEEP,170000,Personality.NORMAL);
        }
        assert counts[0] == 4 && counts[1] == 4;
    }
}
