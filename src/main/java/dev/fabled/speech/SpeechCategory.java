package dev.fabled.speech;

import java.util.Locale;

public enum SpeechCategory {
    GREETING(60), TRADE_INVITATION(20), TRADING(70), SUCCESSFUL_TRADE(90),
    UNAVAILABLE_TRADE(80), WORKING(40), WANDERING(10), SOCIALIZING(30),
    BEDTIME(50), DANGER(100);

    private final int priority;

    SpeechCategory(int priority) {
        this.priority = priority;
    }

    public int priority() {
        return priority;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }
}
