package de.openai.atmadminxray.network;

import de.openai.atmadminxray.AdminXrayMod;
import de.openai.atmadminxray.server.XrayServer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = AdminXrayMod.MOD_ID)
public final class NetworkEvents {
    private NetworkEvents() { }

    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(
                XrayControlPayload.TYPE,
                XrayControlPayload.STREAM_CODEC,
                XrayServer::handleControl
        );
        // The client-side receiver is registered in ClientNetworkEvents to keep client classes
        // out of dedicated-server class loading.
        registrar.playToClient(XrayDataPayload.TYPE, XrayDataPayload.STREAM_CODEC);
    }
}
