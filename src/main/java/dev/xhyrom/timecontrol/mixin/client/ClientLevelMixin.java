package dev.xhyrom.timecontrol.mixin.client;

import dev.xhyrom.timecontrol.accessor.ClientWorldAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BooleanSupplier;

@Mixin(value = ClientLevel.class)
public abstract class ClientLevelMixin implements ClientWorldAccessor {
    @Unique
    private double timeRate = 1.0;
    @Unique
    private int timeStopperId = -1;

    @Override
    public double getTimeRate() {
        return this.timeRate;
    }

    @Override
    public int getTimeStopperId() {
        return this.timeStopperId;
    }

    @Override
    public void updateTimeStatus(double timeRate, int timeStopperId) {
        this.timeRate = timeRate;
        this.timeStopperId = timeStopperId;
    }

    @Inject(method = {"tick"}, at = {@At(value = "HEAD")}, cancellable = true)
    private void onTick(BooleanSupplier haveTime, CallbackInfo ci) {
        if (this.timeStopperId != -1) {
            ci.cancel();
        }
    }

    @Inject(method = {"tickNonPassenger"}, at = {@At(value = "HEAD")}, cancellable = true)
    private void onTickNonPassenger(Entity entity, CallbackInfo ci) {
        if (this.timeStopperId == -1 || this.timeStopperId == entity.getId() || entity == Minecraft.getInstance().player) {
            return;
        }
        ci.cancel();
        entity.snapTo(entity.getX(), entity.getY(), entity.getZ(), entity.getYRot(), entity.getXRot());
        if (entity instanceof LivingEntity livingEntity && !livingEntity.isDeadOrDying() && livingEntity.hurtTime > 0) {
            --livingEntity.hurtTime;
        }
    }

    @Inject(method = {"doAnimateTick"}, at = {@At(value = "HEAD")}, cancellable = true)
    private void onDoAnimateTick(int xt, int yt, int zt, int r, RandomSource animateRandom, Block markerParticleTarget, BlockPos.MutableBlockPos pos, CallbackInfo ci) {
        if (this.timeStopperId != -1) {
            ci.cancel();
        }
    }
}
