package dev.xhyrom.timecontrol.mixin.client;

import dev.xhyrom.timecontrol.accessor.ClientWorldAccessor;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = {DeltaTracker.Timer.class})
public abstract class DeltaTrackerMixin {
    @Shadow
    @Final
    private float msPerTick;

    @Redirect(method = "advanceGameTime(J)I", at = @At(value = "FIELD", target = "Lnet/minecraft/client/DeltaTracker$Timer;msPerTick:F", opcode = 180, ordinal = 0))
    private float redirectMsPerTick(DeltaTracker.Timer instance) {
        Minecraft client = Minecraft.getInstance();
        if (!(client.level instanceof ClientWorldAccessor accessor)) {
            return this.msPerTick;
        }
        return (float) ((double) this.msPerTick / accessor.getTimeRate());
    }
}
