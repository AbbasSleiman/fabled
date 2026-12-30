package dev.fabled.client.speech;

import dev.fabled.client.customization.FabledCustomization;
import dev.fabled.client.customization.SpeechThemeTextures;
import dev.fabled.config.FabledTheme;
import java.util.Collection;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Camera-facing textured bubbles, depth-tested against the world like entity names. */
final class SpeechBubbleRenderer {
    private static final int BORDER = 3;
    private static final int PADDING = 5;
    private static final int MAX_TEXT_WIDTH = 140;

    void render(WorldRenderContext context, Collection<SpeechBubbles.Bubble> bubbles) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!SpeechThemeTextures.available(FabledCustomization.theme()) || client.world == null || client.player == null || client.options.hudHidden
                || context.matrixStack() == null || context.consumers() == null) {
            return;
        }
        for (SpeechBubbles.Bubble bubble : bubbles) {
            if (SpeechBubbles.visible(client, bubble) && I18n.hasTranslation(bubble.translationKey())) {
                renderBubble(client, context, bubble);
            }
        }
    }

    private void renderBubble(MinecraftClient client, WorldRenderContext context, SpeechBubbles.Bubble bubble) {
        float delta = context.tickCounter().getTickDelta(false);
        float age = client.world.getTime() - bubble.startTick() + delta;
        float opacity = MathHelper.clamp(Math.min(age / 3.0F, (bubble.durationTicks() - age) / 4.0F), 0, 1);
        int alpha = (int) (255 * opacity);
        if (alpha < 4) {
            return;
        }
        Entity entity = client.world.getEntityById(bubble.entityId());
        float fontScale = FabledCustomization.fontSize().scale();
        List<OrderedText> lines = client.textRenderer.wrapLines(Text.translatable(bubble.translationKey()), MAX_TEXT_WIDTH);
        int width = Math.max(32, MathHelper.ceil(lines.stream().mapToInt(client.textRenderer::getWidth).max().orElse(0) * fontScale) + 2 * PADDING);
        int height = Math.max(18, MathHelper.ceil(lines.size() * (client.textRenderer.fontHeight + 1) * fontScale) + 2 * PADDING);
        Vec3d position = entity.getLerpedPos(delta).subtract(context.camera().getPos());
        MatrixStack matrices = context.matrixStack();
        matrices.push();
        try {
            matrices.translate(position.x, position.y + entity.getHeight() + 0.45 + 0.05 * opacity, position.z);
            matrices.multiply(context.camera().getRotation());
            // Match vanilla's name-label transform: mirroring X back-face-culls the font glyphs.
            matrices.scale(0.025F, -0.025F, 0.025F);
            FabledTheme theme = FabledCustomization.theme();
            VertexConsumerProvider consumers = context.consumers();
            float left = -width / 2.0F;
            float top = -height - 3;
            drawBody(matrices, consumers, theme, left, top, width, height, alpha);
            VertexConsumer tail = consumers.getBuffer(RenderLayer.getEntityTranslucent(SpeechThemeTextures.tail(theme)));
            quad(tail, matrices.peek(), -3.5F, -4, 7, 4, 0, 0, 1, 1, alpha);
            // Keep glyphs in front of the textured panel even when render buffers flush separately.
            matrices.translate(0, 0, 0.1);
            // Scale only the letters; keep the sprite border, tail, and padding at their original size.
            matrices.scale(fontScale, fontScale, 1);
            for (int index = 0; index < lines.size(); index++) {
                OrderedText line = lines.get(index);
                client.textRenderer.draw(line, -client.textRenderer.getWidth(line) / 2.0F,
                        (top + PADDING) / fontScale + index * (client.textRenderer.fontHeight + 1),
                        (alpha << 24) | (theme.text() & 0xFFFFFF), false, matrices.peek().getPositionMatrix(), consumers,
                        TextRenderer.TextLayerType.NORMAL, 0, LightmapTextureManager.MAX_LIGHT_COORDINATE);
            }
        } finally {
            matrices.pop();
        }
    }

    private static void drawBody(MatrixStack matrices, VertexConsumerProvider consumers, FabledTheme theme,
                                 float x, float y, int width, int height, int alpha) {
        VertexConsumer vertices = consumers.getBuffer(RenderLayer.getEntityTranslucent(SpeechThemeTextures.body(theme)));
        // The supplied 9x9 sprites have 3-pixel fixed borders and a stretchable 3x3 center.
        float[] xs = {x, x + BORDER, x + width - BORDER, x + width};
        float[] ys = {y, y + BORDER, y + height - BORDER, y + height};
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                quad(vertices, matrices.peek(), xs[column], ys[row], xs[column + 1] - xs[column],
                        ys[row + 1] - ys[row], column / 3.0F, row / 3.0F,
                        (column + 1) / 3.0F, (row + 1) / 3.0F, alpha);
            }
        }
    }

    private static void quad(VertexConsumer vertices, MatrixStack.Entry matrix, float x, float y,
                             float width, float height, float u0, float v0, float u1, float v1, int alpha) {
        vertex(vertices, matrix, x, y + height, u0, v1, alpha);
        vertex(vertices, matrix, x + width, y + height, u1, v1, alpha);
        vertex(vertices, matrix, x + width, y, u1, v0, alpha);
        vertex(vertices, matrix, x, y, u0, v0, alpha);
    }

    private static void vertex(VertexConsumer vertices, MatrixStack.Entry matrix,
                               float x, float y, float u, float v, int alpha) {
        vertices.vertex(matrix, x, y, 0).color(255, 255, 255, alpha).texture(u, v)
                .overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE)
                .normal(matrix, 0, 0, 1);
    }
}
