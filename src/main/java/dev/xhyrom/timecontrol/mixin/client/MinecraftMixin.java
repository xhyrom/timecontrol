package dev.xhyrom.timecontrol.mixin.client;

import dev.xhyrom.timecontrol.accessor.ClientWorldAccessor;
import dev.xhyrom.timecontrol.items.TimeManipulationItem;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.text.DecimalFormat;

@Mixin(value = Minecraft.class)
public abstract class MinecraftMixin {
    @Inject(method = {"tick"}, at = {@At(value = "HEAD")})
    private void onTick(CallbackInfo ci) {
        Minecraft self = (Minecraft) (Object) this;
        if (self.level == null || self.player == null) return;
        if (!(self.level instanceof ClientWorldAccessor accessor)) return;
        if (!(self.player.getInventory().getSelectedItem().getItem() instanceof TimeManipulationItem)) return;

        String rate = new DecimalFormat("#.######").format(accessor.getTimeRate() * 100.0) + "%";
        Component message = accessor.getTimeStopperId() != -1
                ? Component.translatable("overlay.timecontrol.rate.stopped", rate)
                : Component.translatable("overlay.timecontrol.rate", rate);
        self.gui.hud.setOverlayMessage(message, false);
    }

    @Inject(method = {"handleKeybinds"}, at = {@At(value = "HEAD")}, cancellable = true)
    private void onHandleKeybinds(CallbackInfo ci) {
        Minecraft self = (Minecraft) (Object) this;
        if (self.level == null || self.player == null) return;
        if (!(self.level instanceof ClientWorldAccessor accessor)) return;

        int timeStopperId = accessor.getTimeStopperId();
        if (timeStopperId == -1 || timeStopperId == self.player.getId()) {
            return;
        }
        ci.cancel();
    }
}
