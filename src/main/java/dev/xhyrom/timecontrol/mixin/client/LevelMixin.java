package dev.xhyrom.timecontrol.mixin.client;

import dev.xhyrom.timecontrol.accessor.ClientWorldAccessor;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Level.class)
public abstract class LevelMixin {
    @Inject(method = {"tickBlockEntities"}, at = {@At(value = "HEAD")}, cancellable = true)
    private void onTickBlockEntities(CallbackInfo ci) {
        if ((Object) this instanceof ClientWorldAccessor accessor && accessor.getTimeStopperId() != -1) {
            ci.cancel();
        }
    }
}
