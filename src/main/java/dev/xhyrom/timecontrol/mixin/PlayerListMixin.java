package dev.xhyrom.timecontrol.mixin;

import dev.xhyrom.timecontrol.accessor.MinecraftServerAccessor;
import net.minecraft.network.Connection;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = PlayerList.class)
public abstract class PlayerListMixin {
    @Shadow
    @Final
    private MinecraftServer server;

    @Inject(method = {"placeNewPlayer"}, at = {@At(value = "TAIL")})
    private void onPlaceNewPlayer(Connection connection, ServerPlayer player, CommonListenerCookie cookie, CallbackInfo ci) {
        ((MinecraftServerAccessor) this.server).sendTimeStatus(player);
    }

    @Inject(method = {"respawn"}, at = {@At(value = "TAIL")})
    private void onRespawn(ServerPlayer player, boolean keepAllPlayerData, Entity.RemovalReason removalReason, CallbackInfoReturnable<ServerPlayer> cir) {
        ServerPlayer respawned = cir.getReturnValue();
        if (respawned != null) {
            ((MinecraftServerAccessor) this.server).sendTimeStatus(respawned);
        }
    }

    @Inject(method = {"sendAllPlayerInfo"}, at = {@At(value = "TAIL")})
    private void onSendAllPlayerInfo(ServerPlayer player, CallbackInfo ci) {
        ((MinecraftServerAccessor) this.server).sendTimeStatus(player);
    }
}
