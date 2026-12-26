package dev.xhyrom.timecontrol.mixin;

import dev.xhyrom.timecontrol.accessor.ServerItemCooldownsAccessor;
import net.minecraft.world.item.ServerItemCooldowns;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = ServerItemCooldowns.class)
public abstract class ServerItemCooldownsMixin implements ServerItemCooldownsAccessor {
    @Unique
    private long timeManipulationTime;

    @Override
    public long getTimeManipulationTime() {
        return this.timeManipulationTime;
    }

    @Override
    public void setTimeManipulationTime(long timeManipulationTime) {
        this.timeManipulationTime = timeManipulationTime;
    }
}
