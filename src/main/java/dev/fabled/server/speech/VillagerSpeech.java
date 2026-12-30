package dev.fabled.server.speech;

import dev.fabled.Fabled;
import dev.fabled.network.SpeechBubblePayload;
import dev.fabled.speech.SpeechCategory;
import dev.fabled.speech.SpeechDictionary;
import dev.fabled.speech.SpeechTiming;
import static dev.fabled.speech.SpeechSettings.AUDIENCE_RANGE;
import java.io.Reader;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.entity.ai.brain.Activity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;

public final class VillagerSpeech {
    private static final int APPROACH_RANGE = 5;
    private static final int MAX_NEARBY_BUBBLES = 3;
    private static final Map<UUID, State> STATES = new HashMap<>();
    private static volatile SpeechDictionary dictionary;

    private VillagerSpeech() { }

    public static void initialize() {
        PayloadTypeRegistry.playS2C().register(SpeechBubblePayload.ID, SpeechBubblePayload.CODEC);
        ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(new DictionaryReload());
        ServerTickEvents.END_WORLD_TICK.register(VillagerSpeech::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            STATES.clear();
            dictionary = null;
        });
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damage, blocked) -> {
            if (entity instanceof VillagerEntity villager && damage > 0) {
                request(villager, SpeechCategory.DANGER);
            }
        });
    }

    public static void request(VillagerEntity villager, SpeechCategory category) {
        if (villager.getWorld() instanceof ServerWorld world && eligible(villager)) {
            state(villager, world.getTime()).timing.request(category, world.getTime());
        }
    }

    private static boolean eligible(VillagerEntity villager) {
        return villager.isAlive() && !villager.isRemoved() && !villager.isSleeping() && !villager.isInvisible();
    }

    private static State state(VillagerEntity villager, long now) {
        State existing = STATES.get(villager.getUuid());
        if (existing == null || existing.entity != villager) {
            existing = new State(villager, now + ambientDelay(villager));
            STATES.put(villager.getUuid(), existing);
        }
        return existing;
    }

    private static int ambientDelay(VillagerEntity villager) {
        return 30 * 20 + villager.getRandom().nextInt(30 * 20 + 1);
    }

    private static void tick(ServerWorld world) {
        long now = world.getTime();
        if (now % 20 != 0 || dictionary == null) {
            return;
        }
        List<ServerPlayerEntity> players = world.getPlayers(player -> player.isAlive() && !player.isSpectator());
        Set<UUID> seen = new HashSet<>();
        // Query only loaded villagers around players; never scan the world's entity list or load chunks.
        for (ServerPlayerEntity player : players) {
            for (VillagerEntity villager : world.getEntitiesByClass(VillagerEntity.class,
                    player.getBoundingBox().expand(AUDIENCE_RANGE), entity -> entity.squaredDistanceTo(player)
                            <= AUDIENCE_RANGE * AUDIENCE_RANGE)) {
                if (!seen.add(villager.getUuid())) {
                    continue;
                }
                State state = state(villager, now);
                if (!eligible(villager)) {
                    silence(state);
                    state.approaching.clear();
                    continue;
                }
                syncAudience(state, now);
                updateApproach(state, players, now);
                if (!state.timing.canSpeak(now)) {
                    continue;
                }
                SpeechCategory category = category(state, now);
                if (category != null && hasRoom(villager, players, now)) {
                    speak(state, category, now);
                }
            }
        }
        STATES.entrySet().removeIf(entry -> {
            State state = entry.getValue();
            if (state.entity.getWorld() == world && !seen.contains(entry.getKey())) {
                silence(state);
                return true;
            }
            return false;
        });
    }

    private static void updateApproach(State state, List<ServerPlayerEntity> players, long now) {
        Set<UUID> nearby = new HashSet<>();
        for (ServerPlayerEntity player : players) {
            if (state.entity.squaredDistanceTo(player) <= APPROACH_RANGE * APPROACH_RANGE && state.entity.canSee(player)) {
                nearby.add(player.getUuid());
                if (!state.approaching.contains(player.getUuid())) {
                    state.timing.request(SpeechCategory.GREETING, now);
                }
            }
        }
        state.approaching = nearby;
    }

    private static SpeechCategory category(State state, long now) {
        VillagerEntity villager = state.entity;
        SpeechCategory pending = state.timing.pending(now);
        boolean danger = villager.getBrain().hasActivity(Activity.PANIC)
                || villager.getBrain().hasActivity(Activity.HIDE) || villager.getBrain().hasActivity(Activity.RAID);
        if (danger) {
            return SpeechCategory.DANGER;
        }
        if (pending != null) {
            return pending;
        }
        if (!state.timing.ambientDue(now)) {
            return null;
        }
        if (villager.getCustomer() != null) {
            return SpeechCategory.TRADING;
        }
        if (villager.getBrain().hasActivity(Activity.REST) || villager.getWorld().isNight()) {
            return SpeechCategory.BEDTIME;
        }
        if (villager.getBrain().hasActivity(Activity.WORK)) {
            return SpeechCategory.WORKING;
        }
        if (villager.getBrain().hasActivity(Activity.MEET)) {
            return SpeechCategory.SOCIALIZING;
        }
        if (!villager.isBaby() && !state.approaching.isEmpty() && !villager.getOffers().isEmpty()) {
            return SpeechCategory.TRADE_INVITATION;
        }
        return SpeechCategory.WANDERING;
    }

    private static boolean hasRoom(VillagerEntity villager, List<ServerPlayerEntity> players, long now) {
        for (ServerPlayerEntity player : players) {
            if (villager.squaredDistanceTo(player) > AUDIENCE_RANGE * AUDIENCE_RANGE) {
                continue;
            }
            long active = STATES.values().stream().filter(state -> state.activeUntil > now
                    && state.entity.getWorld() == villager.getWorld()
                    && state.entity.squaredDistanceTo(player) <= AUDIENCE_RANGE * AUDIENCE_RANGE).count();
            if (active >= MAX_NEARBY_BUBBLES) {
                return false;
            }
        }
        return true;
    }

    private static void speak(State state, SpeechCategory category, long now) {
        String key = dictionary.choose(category, state.previous.get(category), state.entity.getRandom()::nextInt);
        state.previous.put(category, key);
        state.currentKey = key;
        state.activeUntil = now + SpeechTiming.DURATION_TICKS;
        state.timing.spoken(now, ambientDelay(state.entity));
        state.audience.clear();
        syncAudience(state, now);
    }

    private static void syncAudience(State state, long now) {
        if (state.activeUntil <= now) {
            return;
        }
        Set<UUID> nearby = new HashSet<>();
        for (ServerPlayerEntity player : PlayerLookup.tracking(state.entity)) {
            if (state.entity.squaredDistanceTo(player) <= AUDIENCE_RANGE * AUDIENCE_RANGE
                    && ServerPlayNetworking.canSend(player, SpeechBubblePayload.ID)) {
                nearby.add(player.getUuid());
                if (!state.audience.contains(player.getUuid())) {
                    ServerPlayNetworking.send(player, new SpeechBubblePayload(state.entity.getId(),
                            state.entity.getUuid(), state.entity.getWorld().getRegistryKey().getValue(),
                            state.currentKey, (int) (state.activeUntil - now)));
                }
            }
        }
        state.audience = nearby;
    }

    private static void silence(State state) {
        if (state.activeUntil > 0) {
            send(state.entity, "", 0);
            state.activeUntil = 0;
        }
        state.timing.clearPending();
        state.audience.clear();
    }

    private static void send(VillagerEntity villager, String key, int duration) {
        SpeechBubblePayload payload = new SpeechBubblePayload(villager.getId(), villager.getUuid(),
                villager.getWorld().getRegistryKey().getValue(), key, duration);
        for (ServerPlayerEntity player : PlayerLookup.tracking(villager)) {
            if (villager.squaredDistanceTo(player) <= AUDIENCE_RANGE * AUDIENCE_RANGE
                    && ServerPlayNetworking.canSend(player, SpeechBubblePayload.ID)) {
                ServerPlayNetworking.send(player, payload);
            }
        }
    }

    private static final class State {
        private final VillagerEntity entity;
        private final SpeechTiming timing;
        private final Map<SpeechCategory, String> previous = new EnumMap<>(SpeechCategory.class);
        private Set<UUID> approaching = new HashSet<>();
        private Set<UUID> audience = new HashSet<>();
        private String currentKey;
        private long activeUntil;

        private State(VillagerEntity entity, long nextAmbientTick) {
            this.entity = entity;
            timing = new SpeechTiming(nextAmbientTick);
        }
    }

    private static final class DictionaryReload implements SimpleSynchronousResourceReloadListener {
        @Override
        public Identifier getFabricId() {
            return Identifier.of(Fabled.MOD_ID, "villager_speech");
        }

        @Override
        public void reload(ResourceManager manager) {
            try (Reader reader = manager.getResourceOrThrow(
                    Identifier.of(Fabled.MOD_ID, "speech/villager.json")).getReader()) {
                SpeechDictionary loaded = SpeechDictionary.parse(reader);
                dictionary = loaded;
            } catch (Exception exception) {
                Fabled.LOGGER.error("Could not load villager speech dictionary; keeping the last valid dictionary", exception);
            }
        }
    }
}
