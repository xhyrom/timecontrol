package dev.xhyrom.timecontrol.accessor;

import net.minecraft.server.level.ServerPlayer;

public interface MinecraftServerAccessor {
    double getTimeRate();

    void setTimeRate(double var1);

    ServerPlayer getTimeStopper();

    void setTimeStopper(ServerPlayer var1);

    void sendTimeStatus(ServerPlayer var1);
}
