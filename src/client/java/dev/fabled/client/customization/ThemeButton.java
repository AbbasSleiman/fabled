package dev.fabled.client.customization;

import dev.fabled.config.FabledTheme;
import java.util.function.Supplier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

/** Retains vanilla click, keyboard, and narration behavior while using the supplied artwork. */
final class ThemeButton extends ButtonWidget {
    private final Supplier<FabledTheme> themeSupplier;
    private long pressedUntil;

    ThemeButton(int x, int y, int width, int height, Text text, PressAction action, Supplier<FabledTheme> theme) {
        super(x, y, width, height, text, action, DEFAULT_NARRATION_SUPPLIER);
        themeSupplier = theme;
    }

    @Override
    public void onPress() {
        pressedUntil = Util.getMeasuringTimeMs() + 100;
        super.onPress();
    }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
        FabledTheme theme = themeSupplier.get();
        if (!SpeechThemeTextures.settingsAvailable(theme)) {
            super.renderWidget(context, mouseX, mouseY, delta);
            return;
        }
        String state = !active ? "disabled" : Util.getMeasuringTimeMs() < pressedUntil
                ? "pressed" : isHovered() || isFocused() ? "hovered" : "normal";
        SpeechThemeTextures.drawNineSlice(context, SpeechThemeTextures.button(theme, state),
                getX(), getY(), getWidth(), getHeight(), 9, 3);
        if (isFocused()) {
            context.drawBorder(getX() + 1, getY() + 1, getWidth() - 2, getHeight() - 2, theme.accent());
        }
        var font = MinecraftClient.getInstance().textRenderer;
        // Dark labels on White should not have the doubled edge produced by a text shadow.
        context.enableScissor(getX() + 5, getY(), getX() + getWidth() - 5, getY() + getHeight());
        try {
            context.drawText(font, getMessage(), getX() + (getWidth() - font.getWidth(getMessage())) / 2,
                    getY() + (getHeight() - font.fontHeight) / 2, theme.text(), false);
        } finally {
            context.disableScissor();
        }
    }
}
