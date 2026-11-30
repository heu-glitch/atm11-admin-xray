package de.openai.atmadminxray.client;

import de.openai.atmadminxray.AdminXrayMod;
import de.openai.atmadminxray.network.XrayDataPayload;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;

@EventBusSubscriber(modid = AdminXrayMod.MOD_ID, value = Dist.CLIENT)
public final class ClientNetworkEvents {
    private ClientNetworkEvents() { }

    @SubscribeEvent
    public static void registerClientPayloads(RegisterClientPayloadHandlersEvent event) {
        event.register(XrayDataPayload.TYPE, (payload, context) -> XrayClient.apply(payload));
    }
}
