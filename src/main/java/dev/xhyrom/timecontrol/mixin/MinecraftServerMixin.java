package dev.xhyrom.timecontrol.mixin;

import dev.xhyrom.timecontrol.TimeControlMod;
import dev.xhyrom.timecontrol.accessor.MinecraftServerAccessor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;
import java.util.function.BooleanSupplier;

@Mixin(value = MinecraftServer.class)
public abstract class MinecraftServerMixin implements MinecraftServerAccessor {
    @Shadow
    private PlayerList playerList;

    @Unique
    private double timeRate = 1.0;
    @Unique
    private UUID timeStopperId = Util.NIL_UUID;

    @Override
    public double getTimeRate() {
        return this.timeRate;
    }

    @Override
    public void setTimeRate(double timeRate) {
        this.timeRate = timeRate;
        ((MinecraftServer)(Object)this).tickRateManager().setTickRate((float) timeRate * 20.0F);
        this.sendTimeStatus();
    }

    @Override
    public ServerPlayer getTimeStopper() {
        if (this.timeStopperId == Util.NIL_UUID) {
            return null;
        }
        ServerPlayer timeStopper = this.playerList.getPlayer(this.timeStopperId);
        if (timeStopper == null) {
            this.timeStopperId = Util.NIL_UUID;
        }
        return timeStopper;
    }

    @Override
    public void setTimeStopper(ServerPlayer timeStopper) {
        this.timeStopperId = timeStopper == null ? Util.NIL_UUID : timeStopper.getUUID();
        this.sendTimeStatus();
    }

    @Override
    public void sendTimeStatus(ServerPlayer serverPlayerEntity) {
        serverPlayerEntity.connection.send(TimeControlMod.createTimeStatusPacket(this.getTimeRate(), this.getTimeStopper()));
    }

    private void sendTimeStatus() {
        this.playerList.broadcastAll(TimeControlMod.createTimeStatusPacket(this.getTimeRate(), this.getTimeStopper()));
    }

    @Inject(method = {"tickServer"}, at = @At("HEAD"))
    private void onTick(BooleanSupplier shouldKeepTicking, CallbackInfo ci) {
        ServerPlayer timeStopper = this.getTimeStopper();
        if (timeStopper != null && timeStopper.hasDisconnected()) {
            this.setTimeStopper(null);
        }
    }
}
