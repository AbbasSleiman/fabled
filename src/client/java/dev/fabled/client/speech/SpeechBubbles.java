package dev.fabled.client.speech;

import dev.fabled.network.SpeechBubblePayload;
import static dev.fabled.speech.SpeechSettings.AUDIENCE_RANGE;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

public final class SpeechBubbles {
    private static final Map<UUID, Bubble> BUBBLES = new HashMap<>();
    private static ClientWorld lastWorld;

    private SpeechBubbles() { }

    public static void initialize() {
        SpeechBubbleRenderer renderer = new SpeechBubbleRenderer();
        ClientPlayNetworking.registerGlobalReceiver(SpeechBubblePayload.ID,
                (payload, context) -> context.client().execute(() -> receive(context.client(), payload)));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> clear());
        ClientTickEvents.END_CLIENT_TICK.register(SpeechBubbles::tick);
        WorldRenderEvents.AFTER_ENTITIES.register(context -> renderer.render(context, BUBBLES.values()));
    }

    private static void receive(MinecraftClient client, SpeechBubblePayload payload) {
        if (client.world == null || !client.world.getRegistryKey().getValue().equals(payload.dimension())) {
            return;
        }
        if (lastWorld != client.world) {
            clear();
            lastWorld = client.world;
        }
        if (payload.durationTicks() == 0) {
            BUBBLES.remove(payload.entityUuid());
        } else {
            BUBBLES.put(payload.entityUuid(), new Bubble(payload.entityId(), payload.entityUuid(),
                    payload.translationKey(), client.world.getTime(), payload.durationTicks()));
        }
    }

    private static void tick(MinecraftClient client) {
        if (client.world != lastWorld) {
            clear();
            lastWorld = client.world;
        }
        if (client.world == null || client.player == null) {
            return;
        }
        BUBBLES.values().removeIf(bubble -> !visible(client, bubble));
    }

    static boolean visible(MinecraftClient client, Bubble bubble) {
        Entity entity = client.world.getEntityById(bubble.entityId());
        return client.world.getTime() < bubble.startTick() + bubble.durationTicks()
                && entity instanceof LivingEntity living && entity.getUuid().equals(bubble.entityUuid())
                && living.isAlive() && !living.isSleeping() && !entity.isInvisibleTo(client.player)
                && entity.squaredDistanceTo(client.player) <= AUDIENCE_RANGE * AUDIENCE_RANGE;
    }

    private static void clear() {
        BUBBLES.clear();
        lastWorld = null;
    }

    record Bubble(int entityId, UUID entityUuid, String translationKey, long startTick, int durationTicks) { }
}
