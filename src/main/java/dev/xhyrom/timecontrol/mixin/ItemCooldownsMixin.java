package dev.xhyrom.timecontrol.mixin;

import dev.xhyrom.timecontrol.accessor.ServerItemCooldownsAccessor;
import dev.xhyrom.timecontrol.items.TimeManipulationItem;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ItemCooldowns.class)
public class ItemCooldownsMixin {
    @Inject(method = "getCooldownPercent", at = @At("HEAD"), cancellable = true)
    public void getCooldownPercent(ItemStack stack, float partialTicks, CallbackInfoReturnable<Float> cir) {
        if (!(stack.getItem() instanceof TimeManipulationItem)) return;
        if (!(this instanceof ServerItemCooldownsAccessor accessor)) return;

        float progress = (float)(System.currentTimeMillis() - accessor.getTimeManipulationTime()) / 250.0f;
        if (progress < 0.0f || progress >= 1.0f) {
            progress = 0.0f;
        }
        cir.setReturnValue(progress);
    }
}
