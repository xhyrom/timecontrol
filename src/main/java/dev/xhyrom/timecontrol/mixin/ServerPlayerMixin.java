package dev.xhyrom.timecontrol.mixin;

import dev.xhyrom.timecontrol.accessor.MinecraftServerAccessor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.level.portal.TeleportTransition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;

@Mixin(value = ServerPlayer.class)
public abstract class ServerPlayerMixin {
    @Inject(method = {"teleport(Lnet/minecraft/world/level/portal/TeleportTransition;)Lnet/minecraft/server/level/ServerPlayer;"}, at = {@At(value = "RETURN")})
    private void onTeleport(TeleportTransition transition, CallbackInfoReturnable<ServerPlayer> cir) {
        ServerPlayer self = cir.getReturnValue();
        if (self != null) {
            sendTimeStatus(self);
        }
    }

    @Inject(method = {"teleportTo(Lnet/minecraft/server/level/ServerLevel;DDDLjava/util/Set;FFZ)Z"}, at = {@At(value = "RETURN")})
    private void onTeleportTo(ServerLevel level, double x, double y, double z, Set<Relative> relatives, float yRot, float xRot, boolean resetCamera, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue()) {
            sendTimeStatus((ServerPlayer) (Object) this);
        }
    }

    private static void sendTimeStatus(ServerPlayer player) {
        MinecraftServer server = player.level().getServer();
        if (server != null) {
            ((MinecraftServerAccessor) server).sendTimeStatus(player);
        }
    }
}
