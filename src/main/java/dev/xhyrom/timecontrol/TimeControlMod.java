package dev.xhyrom.timecontrol;

import dev.xhyrom.timecontrol.commands.ModCommands;
import dev.xhyrom.timecontrol.items.ModItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public class TimeControlMod implements ModInitializer {
	public static final Identifier CHANNEL_TIME_STATUS = Identifier.fromNamespaceAndPath("timecontrol", "time_status");

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.clientboundPlay().register(TimeControlTimePayload.ID, TimeControlTimePayload.CODEC);

		ModItems.init();
		ModCommands.init();
	}

	public static ClientboundCustomPayloadPacket createTimeStatusPacket(double timeRate, ServerPlayer timeStopper) {
		return new ClientboundCustomPayloadPacket(new TimeControlTimePayload(timeRate, timeStopper == null ? -1 : timeStopper.getId()));
	}
}
