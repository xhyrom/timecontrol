package dev.xhyrom.timecontrol.mixin.client;

import dev.xhyrom.timecontrol.accessor.ClientWorldAccessor;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LocalPlayer.class)
public abstract class LocalPlayerMixin {
    @Inject(method = {"tick"}, at = {@At(value = "HEAD")}, cancellable = true)
    private void onTick(CallbackInfo ci) {
        LocalPlayer self = (LocalPlayer) (Object) this;
        if (!(self.level() instanceof ClientWorldAccessor accessor)) return;

        int timeStopperId = accessor.getTimeStopperId();
        if (timeStopperId == -1 || timeStopperId == self.getId()) {
            return;
        }
        ci.cancel();
        self.snapTo(self.getX(), self.getY(), self.getZ(), self.getYRot(), self.getXRot());
        self.setSpeed(0.0f);
        if (self.hurtTime > 0) {
            --self.hurtTime;
        }
    }
}
