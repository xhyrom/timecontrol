package dev.xhyrom.timecontrol.mixin.client;

import dev.xhyrom.timecontrol.accessor.ClientWorldAccessor;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Entity.class)
public abstract class EntityMixin {
    @Inject(method = {"turn"}, at = {@At(value = "HEAD")}, cancellable = true)
    private void onTurn(double yRot, double xRot, CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (!(self.level() instanceof ClientWorldAccessor accessor)) return;

        int timeStopperId = accessor.getTimeStopperId();
        if (timeStopperId == -1 || timeStopperId == self.getId()) {
            return;
        }
        ci.cancel();
    }
}
