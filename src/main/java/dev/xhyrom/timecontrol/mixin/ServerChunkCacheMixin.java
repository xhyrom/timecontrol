package dev.xhyrom.timecontrol.mixin;

import dev.xhyrom.timecontrol.accessor.MinecraftServerAccessor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.profiling.ProfilerFiller;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ServerChunkCache.class)
public abstract class ServerChunkCacheMixin {
    @Shadow
    @Final
    private ServerLevel level;

    @Inject(method = {"tickChunks(Lnet/minecraft/util/profiling/ProfilerFiller;J)V"}, at = {@At(value = "HEAD")}, cancellable = true)
    private void onTickChunks(ProfilerFiller profiler, long elapsed, CallbackInfo ci) {
        MinecraftServer server = this.level.getServer();
        if (server != null && ((MinecraftServerAccessor) server).getTimeStopper() != null) {
            ci.cancel();
        }
    }
}
