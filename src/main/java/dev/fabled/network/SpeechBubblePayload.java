package dev.fabled.network;

import dev.fabled.Fabled;
import dev.fabled.speech.SpeechTiming;
import java.util.UUID;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record SpeechBubblePayload(int entityId, UUID entityUuid, Identifier dimension,
                                 String translationKey, int durationTicks) implements CustomPayload {
    public static final Id<SpeechBubblePayload> ID = new Id<>(Identifier.of(Fabled.MOD_ID, "speech_bubble"));
    public static final PacketCodec<RegistryByteBuf, SpeechBubblePayload> CODEC = PacketCodec.of(
            SpeechBubblePayload::write, SpeechBubblePayload::read);

    public SpeechBubblePayload {
        if (translationKey.length() > 128 || durationTicks < 0 || durationTicks > SpeechTiming.DURATION_TICKS
                || (durationTicks > 0 && translationKey.isBlank())) {
            throw new IllegalArgumentException("Invalid speech bubble payload");
        }
    }

    private static SpeechBubblePayload read(RegistryByteBuf buffer) {
        return new SpeechBubblePayload(buffer.readVarInt(), buffer.readUuid(), buffer.readIdentifier(),
                buffer.readString(128), buffer.readVarInt());
    }

    private void write(RegistryByteBuf buffer) {
        buffer.writeVarInt(entityId);
        buffer.writeUuid(entityUuid);
        buffer.writeIdentifier(dimension);
        buffer.writeString(translationKey, 128);
        buffer.writeVarInt(durationTicks);
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
