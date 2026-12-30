package dev.fabled.speech;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SpeechTimingTest {
    @Test
    void enforcesTwentySecondGapAndSeparateAmbientDelay() {
        SpeechTiming timing = new SpeechTiming(600);
        assertTrue(timing.canSpeak(0));
        assertFalse(timing.ambientDue(599));
        assertTrue(timing.ambientDue(600));
        timing.spoken(100, 1200);
        assertFalse(timing.canSpeak(499));
        assertTrue(timing.canSpeak(500));
        assertFalse(timing.ambientDue(1299));
        assertTrue(timing.ambientDue(1300));
    }

    @Test
    void importantReactionsReplaceLessImportantOnes() {
        SpeechTiming timing = new SpeechTiming(600);
        timing.request(SpeechCategory.WORKING, 0);
        timing.request(SpeechCategory.SUCCESSFUL_TRADE, 0);
        timing.request(SpeechCategory.GREETING, 1);
        assertEquals(SpeechCategory.SUCCESSFUL_TRADE, timing.pending(1));
        timing.request(SpeechCategory.DANGER, 2);
        assertEquals(SpeechCategory.DANGER, timing.pending(2));
    }

    @Test
    void staleReactionsExpireAndCannotReappearAfterCooldown() {
        SpeechTiming timing = new SpeechTiming(600);
        timing.request(SpeechCategory.GREETING, 0);
        assertNull(timing.pending(61));
        timing.spoken(100, 600);
        timing.request(SpeechCategory.SUCCESSFUL_TRADE, 101);
        assertNull(timing.pending(500));
    }

    @Test
    void silencingClearsReactionsWithoutResettingCooldown() {
        SpeechTiming timing = new SpeechTiming(600);
        timing.request(SpeechCategory.GREETING, 0);
        timing.clearPending();
        assertNull(timing.pending(0));
        timing.spoken(10, 600);
        timing.clearPending();
        assertFalse(timing.canSpeak(11));
    }
}
