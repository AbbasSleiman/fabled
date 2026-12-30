package dev.fabled.client.customization;

import dev.fabled.Fabled;
import dev.fabled.config.FabledTheme;
import java.util.EnumSet;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;

/** One texture contract for both the settings preview and world speech bubbles. */
public final class SpeechThemeTextures implements SimpleSynchronousResourceReloadListener {
    private static final EnumSet<FabledTheme> AVAILABLE = EnumSet.noneOf(FabledTheme.class);
    private static final EnumSet<FabledTheme> SETTINGS_AVAILABLE = EnumSet.noneOf(FabledTheme.class);

    public static Identifier body(FabledTheme theme) {
        return Identifier.of(Fabled.MOD_ID, "textures/gui/speech/bubble_" + theme.textureSuffix() + ".png");
    }

    public static Identifier tail(FabledTheme theme) {
        return Identifier.of(Fabled.MOD_ID, "textures/gui/speech/bubble_tail_" + theme.textureSuffix() + ".png");
    }

    public static boolean available(FabledTheme theme) {
        return AVAILABLE.contains(theme);
    }

    public static Identifier panel(FabledTheme theme) {
        return Identifier.of(Fabled.MOD_ID, "textures/gui/settings/panel_" + theme.textureSuffix() + ".png");
    }

    public static Identifier button(FabledTheme theme, String state) {
        return Identifier.of(Fabled.MOD_ID, "textures/gui/settings/button_" + state + "_" + theme.textureSuffix() + ".png");
    }

    public static boolean settingsAvailable(FabledTheme theme) {
        return SETTINGS_AVAILABLE.contains(theme);
    }

    @Override
    public Identifier getFabricId() {
        return Identifier.of(Fabled.MOD_ID, "speech_themes");
    }

    @Override
    public void reload(ResourceManager manager) {
        AVAILABLE.clear();
        SETTINGS_AVAILABLE.clear();
        for (FabledTheme theme : FabledTheme.values()) {
            if (manager.getResource(body(theme)).isPresent() && manager.getResource(tail(theme)).isPresent()) {
                AVAILABLE.add(theme);
                nearest(body(theme));
                nearest(tail(theme));
            }
            if (manager.getResource(panel(theme)).isPresent()
                    && java.util.stream.Stream.of("normal", "hovered", "pressed", "disabled")
                    .allMatch(state -> manager.getResource(button(theme, state)).isPresent())) {
                SETTINGS_AVAILABLE.add(theme);
                nearest(panel(theme));
                java.util.stream.Stream.of("normal", "hovered", "pressed", "disabled")
                        .forEach(state -> nearest(button(theme, state)));
            }
        }
    }

    private static void nearest(Identifier texture) {
        // These tiny sprites must not inherit linear filtering or mipmaps on resource reload.
        MinecraftClient.getInstance().getTextureManager().getTexture(texture).setFilter(false, false);
    }

    public static void drawPreviewBody(DrawContext context, FabledTheme theme, int x, int y, int width, int height) {
        if (!available(theme)) {
            return;
        }
        drawNineSlice(context, body(theme), x, y, width, height, 9, 3);
        context.drawTexture(tail(theme), x + (width - 7) / 2, y + height - 1, 0, 0, 7, 4, 7, 4);
    }

    public static void drawPanel(DrawContext context, FabledTheme theme, int x, int y, int width, int height) {
        if (settingsAvailable(theme)) {
            drawNineSlice(context, panel(theme), x, y, width, height, 13, 4);
        }
    }

    static void drawNineSlice(DrawContext context, Identifier texture, int x, int y,
                              int width, int height, int sourceSize, int border) {
        int[] xs = {x, x + border, x + width - border, x + width};
        int[] ys = {y, y + border, y + height - border, y + height};
        int[] source = {0, border, sourceSize - border, sourceSize};
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                context.drawTexture(texture, xs[column], ys[row], xs[column + 1] - xs[column],
                        ys[row + 1] - ys[row], (float) source[column], (float) source[row],
                        source[column + 1] - source[column], source[row + 1] - source[row], sourceSize, sourceSize);
            }
        }
    }
}
