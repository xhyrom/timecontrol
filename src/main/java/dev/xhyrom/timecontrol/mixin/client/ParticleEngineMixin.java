package dev.xhyrom.timecontrol.mixin.client;

import dev.xhyrom.timecontrol.accessor.ClientWorldAccessor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Queue;

@Mixin(value = {ParticleEngine.class})
public abstract class ParticleEngineMixin {
    @Shadow
    protected ClientLevel level;
    @Shadow
    @Final
    private Queue<Particle> particlesToAdd;

    @Inject(method = {"tick"}, at = {@At(value = "HEAD")}, cancellable = true)
    private void onTick(CallbackInfo ci) {
        if (this.level instanceof ClientWorldAccessor accessor && accessor.getTimeStopperId() != -1) {
            ci.cancel();
            this.particlesToAdd.clear();
        }
    }

    @ModifyVariable(method = "extract", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private float modifyTickDelta(float partialTickTime) {
        if (this.level instanceof ClientWorldAccessor accessor && accessor.getTimeStopperId() != -1) {
            return 0.0f;
        }
        return partialTickTime;
    }
}
