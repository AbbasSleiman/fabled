package dev.fabled.client.customization;

import dev.fabled.Fabled;
import dev.fabled.config.FabledTheme;
import dev.fabled.config.AppearanceSettings;
import dev.fabled.config.SpeechFontSize;
import dev.fabled.config.ThemePreferences;
import java.io.IOException;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.resource.ResourceType;
import org.lwjgl.glfw.GLFW;

public final class FabledCustomization {
    private static final ThemePreferences PREFERENCES = new ThemePreferences(
            FabricLoader.getInstance().getConfigDir().resolve("fabled-client.json"));
    private static AppearanceSettings applied = AppearanceSettings.defaults();
    private static KeyBinding openSettings;

    private FabledCustomization() { }

    public static void initialize() {
        try {
            applied = PREFERENCES.load();
        } catch (IOException exception) {
            Fabled.LOGGER.warn("Could not read Fabled client preferences; using Dark", exception);
        }
        ResourceManagerHelper.get(ResourceType.CLIENT_RESOURCES).registerReloadListener(new SpeechThemeTextures());
        openSettings = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.fabled.customization",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_F7, "category.fabled"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openSettings.wasPressed()) {
                if (client.player != null && client.currentScreen == null) {
                    client.setScreen(new CustomizationScreen());
                }
            }
        });
    }

    public static FabledTheme theme() {
        return applied.theme();
    }

    public static SpeechFontSize fontSize() {
        return applied.fontSize();
    }

    static void apply(FabledTheme theme, SpeechFontSize fontSize) throws IOException {
        // Persist first so a failed save cannot silently change the applied preference.
        AppearanceSettings settings = new AppearanceSettings(theme, fontSize);
        PREFERENCES.save(settings);
        applied = settings;
    }

    static boolean matchesKey(int keyCode, int scanCode) {
        return openSettings != null && openSettings.matchesKey(keyCode, scanCode);
    }
}
