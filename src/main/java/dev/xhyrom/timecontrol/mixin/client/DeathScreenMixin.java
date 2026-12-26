package dev.xhyrom.timecontrol.mixin.client;

import dev.xhyrom.timecontrol.accessor.ClientWorldAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = DeathScreen.class)
public abstract class DeathScreenMixin {
    @Inject(method = {"extractRenderState"}, at = {@At(value = "HEAD")}, cancellable = true)
    private void onExtractRenderState(CallbackInfo ci) {
        cancelIfStopped(ci);
    }

    @Inject(method = {"extractBackground"}, at = {@At(value = "HEAD")}, cancellable = true)
    private void onExtractBackground(CallbackInfo ci) {
        cancelIfStopped(ci);
    }

    private void cancelIfStopped(CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        if (client.level instanceof ClientWorldAccessor accessor && client.player != null) {
            int timeStoppedId = accessor.getTimeStopperId();
            if (timeStoppedId != -1 && timeStoppedId != client.player.getId()) {
                ci.cancel();
            }
        }
    }
}
