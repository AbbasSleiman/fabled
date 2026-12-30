package dev.fabled;

import net.fabricmc.api.ModInitializer;
import dev.fabled.server.speech.VillagerSpeech;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Fabled implements ModInitializer {
    public static final String MOD_ID = "fabled";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        VillagerSpeech.initialize();
        LOGGER.info("Fabled initialized");
    }
}
