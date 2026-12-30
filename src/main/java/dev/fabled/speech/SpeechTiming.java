package dev.fabled.speech;

/** Transient scheduling rules, independent of Minecraft and world persistence. */
public final class SpeechTiming {
    public static final int MIN_GAP_TICKS = 20 * 20;
    public static final int DURATION_TICKS = 4 * 20;
    private long nextAllowedTick;
    private long nextAmbientTick;
    private long pendingUntil;
    private SpeechCategory pending;

    public SpeechTiming(long nextAmbientTick) {
        this.nextAmbientTick = nextAmbientTick;
    }

    public boolean canSpeak(long now) {
        return now >= nextAllowedTick;
    }

    public boolean ambientDue(long now) {
        return now >= nextAmbientTick;
    }

    public void request(SpeechCategory category, long now) {
        // Reactions expire quickly instead of appearing out of context after a cooldown.
        if (!canSpeak(now)) {
            return;
        }
        if (pending == null || now > pendingUntil || category.priority() >= pending.priority()) {
            pending = category;
            pendingUntil = now + 3 * 20;
        }
    }

    public SpeechCategory pending(long now) {
        if (now > pendingUntil) {
            pending = null;
        }
        return pending;
    }

    public void spoken(long now, int ambientDelay) {
        nextAllowedTick = now + MIN_GAP_TICKS;
        nextAmbientTick = now + ambientDelay;
        pending = null;
    }

    public void clearPending() {
        pending = null;
    }
}
