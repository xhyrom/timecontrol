package dev.xhyrom.timecontrol.mixin;

import dev.xhyrom.timecontrol.accessor.MinecraftServerAccessor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerMixin {
    @Inject(method = {"tick"}, at = {@At(value = "HEAD")}, cancellable = true)
    private void onTick(CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer serverPlayer) {
            MinecraftServer server = serverPlayer.level().getServer();
            if (server != null) {
                ServerPlayer timeStopper = ((MinecraftServerAccessor) server).getTimeStopper();
                if (timeStopper != null && timeStopper != serverPlayer) {
                    ci.cancel();
                }
            }
        }
    }
}
