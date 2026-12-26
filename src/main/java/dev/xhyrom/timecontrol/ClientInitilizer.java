package dev.xhyrom.timecontrol;

import dev.xhyrom.timecontrol.accessor.ClientWorldAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class ClientInitilizer implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(TimeControlTimePayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                if (context.client().level instanceof ClientWorldAccessor accessor) {
                    accessor.updateTimeStatus(payload.timeRate(), payload.timeStopperId());
                }
            });
        });
    }
}
