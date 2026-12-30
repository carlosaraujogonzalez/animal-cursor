package com.animalcursor;

import static com.animalcursor.Motion.Pose.*;
import javax.sound.sampled.AudioSystem;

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
        for (String file : new String[]{"tap","sleep","wake"}) {
            try (var wav = AudioSystem.getAudioInputStream(SoundCheck.class.getResource("/cat/"+file+".wav"))) {
                assert wav.getFormat().getChannels() == 1;
                assert wav.getFormat().getSampleSizeInBits() == 16;
                assert wav.getFrameLength() > 0;
            }
        }
        System.out.println("Sound OK");
    }
}
