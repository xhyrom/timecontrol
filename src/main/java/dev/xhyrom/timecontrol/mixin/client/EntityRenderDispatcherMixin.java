package dev.xhyrom.timecontrol.mixin.client;

import dev.xhyrom.timecontrol.accessor.ClientWorldAccessor;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
    @ModifyVariable(
            method = "extractEntity",
            at = @At("HEAD"),
            ordinal = 0,
            argsOnly = true)
    private float modifyTickDelta(float tickDelta, Entity entity) {
        if (!(entity.level() instanceof ClientWorldAccessor accessor)) return tickDelta;

        int timeStopperId = accessor.getTimeStopperId();
        if (timeStopperId == -1 || timeStopperId == entity.getId()) {
            return tickDelta;
        }
        return 0.0f;
    }
}
