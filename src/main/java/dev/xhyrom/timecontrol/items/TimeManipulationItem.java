package dev.xhyrom.timecontrol.items;

import dev.xhyrom.timecontrol.accessor.MinecraftServerAccessor;
import dev.xhyrom.timecontrol.accessor.ServerItemCooldownsAccessor;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class TimeManipulationItem extends Item {
    public final Type type;

    public TimeManipulationItem(Properties properties, Type type) {
        super(properties);
        this.type = type;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide()) {
            MinecraftServerAccessor server = (MinecraftServerAccessor) level.getServer();
            if (this.type == Type.STOPPER) {
                server.setTimeStopper(server.getTimeStopper() == null ? (ServerPlayer) player : null);
            } else {
                double timeRate = server.getTimeRate();
                timeRate = timeRate >= 1.0 ? timeRate + (this.type == Type.ACCELERATOR ? 0.5 : -0.5) : timeRate * (this.type == Type.ACCELERATOR ? 2.0 : 0.5);
                server.setTimeRate(Math.max(0.03125, Math.min(8.0, timeRate)));
            }
            ((ServerItemCooldownsAccessor) player.getCooldowns()).setTimeManipulationTime(System.currentTimeMillis());
        }
        return InteractionResult.SUCCESS;
    }

    public enum Type {
        ACCELERATOR,
        DECELERATOR,
        STOPPER;
    }
}
