package dev.xhyrom.timecontrol.mixin;

import dev.xhyrom.timecontrol.accessor.MinecraftServerAccessor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.entity.EntityTickList;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BooleanSupplier;

@Mixin(value = ServerLevel.class)
public abstract class ServerLevelMixin {
    @Shadow
    @Final
    private MinecraftServer server;
    @Shadow
    @Final
    private EntityTickList entityTickList;
    @Shadow
    @Final
    private PersistentEntitySectionManager<Entity> entityManager;

    @Shadow
    public abstract ServerChunkCache getChunkSource();

    @Inject(method = {"tick"}, at = {@At(value = "HEAD")}, cancellable = true)
    private void onTick(BooleanSupplier shouldKeepTicking, CallbackInfo ci) {
        ServerPlayer timeStopper = ((MinecraftServerAccessor) this.server).getTimeStopper();
        if (timeStopper == null) {
            return;
        }
        ci.cancel();
        ProfilerFiller profiler = Profiler.get();
        profiler.push("chunkSource");
        this.getChunkSource().tick(shouldKeepTicking, true);
        profiler.pop();
        profiler.push("entities");
        profiler.push("tick");
        ServerLevel self = (ServerLevel) (Object) this;
        self.guardEntityTick(self::tickNonPassenger, timeStopper);
        this.entityTickList.forEach(entity -> {
            if (!entity.isRemoved() && entity instanceof LivingEntity livingEntity) {
                if (livingEntity.hurtTime > 0) {
                    --livingEntity.hurtTime;
                }
            }
        });
        profiler.pop();
        profiler.pop();
        profiler.push("entityManagement");
        this.entityManager.tick();
        profiler.pop();
    }
}
