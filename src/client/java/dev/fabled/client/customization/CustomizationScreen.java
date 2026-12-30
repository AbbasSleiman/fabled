package dev.fabled.client.customization;

import dev.fabled.Fabled;
import dev.fabled.config.FabledTheme;
import dev.fabled.config.SpeechFontSize;
import java.io.IOException;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

/** Selection is a draft until Apply; closing discards only unapplied changes. */
public final class CustomizationScreen extends Screen {
    private FabledTheme selected = FabledCustomization.theme();
    private SpeechFontSize selectedFontSize = FabledCustomization.fontSize();
    private ButtonWidget applyButton;
    private Text feedback = Text.empty();
    private boolean saveFailed;
    private int panelX;
    private int panelY;
    private int panelWidth;
    private int panelHeight;

    public CustomizationScreen() {
        super(Text.translatable("screen.fabled.customization.title"));
    }

    @Override
    protected void init() {
        panelWidth = Math.min(360, width - 20);
        panelHeight = Math.min(276, height - 12);
        panelX = (width - panelWidth) / 2;
        panelY = (height - panelHeight) / 2;
        int gap = 6;
        int buttonWidth = (panelWidth - 24 - gap * 2) / 3;
        FabledTheme[] themes = FabledTheme.values();
        for (int index = 0; index < themes.length; index++) {
            FabledTheme theme = themes[index];
            addDrawableChild(new ThemeButton(panelX + 12 + index * (buttonWidth + gap), panelY + 45,
                    buttonWidth, 20, Text.translatable(theme.translationKey()), button -> {
                selected = theme;
                feedback = Text.empty();
                saveFailed = false;
                updateApplyButton();
            }, () -> selected));
        }
        SpeechFontSize[] sizes = SpeechFontSize.values();
        for (int index = 0; index < sizes.length; index++) {
            SpeechFontSize size = sizes[index];
            addDrawableChild(new ThemeButton(panelX + 12 + index * (buttonWidth + gap), panelY + 82,
                    buttonWidth, 20, Text.translatable(size.translationKey()), button -> {
                selectedFontSize = size;
                feedback = Text.empty();
                saveFailed = false;
                updateApplyButton();
            }, () -> selected));
        }
        int actionsY = panelY + panelHeight - 30;
        applyButton = addDrawableChild(new ThemeButton(panelX + 12, actionsY, (panelWidth - 30) / 2, 20,
                Text.translatable("screen.fabled.customization.apply"), button -> apply(), () -> selected));
        addDrawableChild(new ThemeButton(panelX + panelWidth / 2 + 3, actionsY, (panelWidth - 30) / 2, 20,
                Text.translatable("gui.done"), button -> close(), () -> selected));
        updateApplyButton();
    }

    private void updateApplyButton() {
        applyButton.active = selected != FabledCustomization.theme() || selectedFontSize != FabledCustomization.fontSize();
    }

    private void apply() {
        try {
            FabledCustomization.apply(selected, selectedFontSize);
            feedback = Text.translatable("screen.fabled.customization.saved");
            saveFailed = false;
            updateApplyButton();
        } catch (IOException exception) {
            Fabled.LOGGER.error("Could not save Fabled customization", exception);
            feedback = Text.translatable("screen.fabled.customization.save_failed");
            saveFailed = true;
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xA0000000);
        SpeechThemeTextures.drawPanel(context, selected, panelX, panelY, panelWidth, panelHeight);
        drawCentered(context, title, width / 2, panelY + 12, selected.text());
        context.drawText(textRenderer, Text.translatable("screen.fabled.customization.theme"),
                panelX + 12, panelY + 30, selected.text(), false);
        context.drawBorder(panelX + 11 + selected.ordinal() * ((panelWidth - 36) / 3 + 6),
                panelY + 44, (panelWidth - 36) / 3 + 2, 22, selected.accent());
        context.drawText(textRenderer, Text.translatable("screen.fabled.customization.font_size"),
                panelX + 12, panelY + 70, selected.text(), false);
        context.drawBorder(panelX + 11 + selectedFontSize.ordinal() * ((panelWidth - 36) / 3 + 6),
                panelY + 81, (panelWidth - 36) / 3 + 2, 22, selected.accent());
        renderPreview(context);
        Text status = feedback.getString().isEmpty()
                ? Text.translatable("screen.fabled.customization.current", Text.translatable(FabledCustomization.theme().translationKey()),
                        Text.translatable(FabledCustomization.fontSize().translationKey()))
                : feedback;
        drawCentered(context, status, width / 2, panelY + panelHeight - 47,
                saveFailed ? 0xFFFF7777 : selected.text());
        super.render(context, mouseX, mouseY, delta);
    }

    private void renderPreview(DrawContext context) {
        int x = panelX + 12;
        int y = panelY + 110;
        int previewWidth = panelWidth - 24;
        int previewHeight = panelHeight - 167;
        SpeechThemeTextures.drawPanel(context, selected, x, y, previewWidth, previewHeight);
        context.drawText(textRenderer, Text.translatable("screen.fabled.customization.preview",
                Text.translatable(selected.translationKey())), x + 8, y + 7, selected.text(), false);
        int[] palette = {selected.background(), selected.surface(), selected.border(), selected.accent(), selected.text()};
        for (int index = 0; index < palette.length; index++) {
            context.fill(x + previewWidth - 53 + index * 9, y + 7,
                    x + previewWidth - 46 + index * 9, y + 14, palette[index]);
        }
        if (!SpeechThemeTextures.available(selected)) {
            int lineY = y + 31;
            for (OrderedText line : textRenderer.wrapLines(Text.translatable("screen.fabled.customization.art_pending"), previewWidth - 20)) {
                context.drawText(textRenderer, line, x + 10, lineY, selected.text(), false);
                lineY += textRenderer.fontHeight + 1;
            }
            return;
        }
        var lines = textRenderer.wrapLines(Text.translatable("speech.fabled.villager.greeting.1"), Math.min(140, previewWidth - 30));
        float scale = selectedFontSize.scale();
        int bubbleWidth = Math.max(32, (int) Math.ceil(lines.stream().mapToInt(textRenderer::getWidth).max().orElse(0) * scale) + 10);
        int bubbleHeight = Math.max(18, (int) Math.ceil(lines.size() * (textRenderer.fontHeight + 1) * scale) + 10);
        int bubbleX = x + (previewWidth - bubbleWidth) / 2;
        int bubbleY = y + 23;
        SpeechThemeTextures.drawPreviewBody(context, selected, bubbleX, bubbleY, bubbleWidth, bubbleHeight);
        context.getMatrices().push();
        try {
            context.getMatrices().translate(bubbleX + bubbleWidth / 2, bubbleY + 5, 0);
            context.getMatrices().scale(scale, scale, 1);
            for (int index = 0; index < lines.size(); index++) {
                OrderedText line = lines.get(index);
                context.drawText(textRenderer, line, -textRenderer.getWidth(line) / 2,
                        index * (textRenderer.fontHeight + 1), selected.text(), false);
            }
        } finally {
            context.getMatrices().pop();
        }
    }

    private void drawCentered(DrawContext context, Text text, int centerX, int y, int color) {
        context.drawText(textRenderer, text, centerX - textRenderer.getWidth(text) / 2, y, color, false);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (FabledCustomization.matchesKey(keyCode, scanCode)) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
