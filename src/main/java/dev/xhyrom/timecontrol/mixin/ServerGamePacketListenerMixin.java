package dev.xhyrom.timecontrol.mixin;

import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerMixin {
    @Inject(method = {"tick"}, at = {@At(value = "HEAD")})
    private void onTick(CallbackInfo ci) {
        ((ServerGamePacketListenerImpl) (Object) this).resetFlyingTicks();
    }
}
