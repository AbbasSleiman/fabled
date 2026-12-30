package dev.fabled.client;

import net.fabricmc.api.ClientModInitializer;
import dev.fabled.client.speech.SpeechBubbles;
import dev.fabled.client.customization.FabledCustomization;

public final class FabledClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FabledCustomization.initialize();
        SpeechBubbles.initialize();
    }
}
