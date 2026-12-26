package dev.xhyrom.timecontrol;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record TimeControlTimePayload(double timeRate, int timeStopperId) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<TimeControlTimePayload> ID = new CustomPacketPayload.Type<>(TimeControlMod.CHANNEL_TIME_STATUS);
    public static final StreamCodec<RegistryFriendlyByteBuf, TimeControlTimePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.DOUBLE, TimeControlTimePayload::timeRate,
            ByteBufCodecs.INT, TimeControlTimePayload::timeStopperId,
            TimeControlTimePayload::new
    );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
