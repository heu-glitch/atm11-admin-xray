package de.openai.atmadminxray.client;

import de.openai.atmadminxray.AdminXrayMod;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = AdminXrayMod.MOD_ID, value = Dist.CLIENT)
public final class ClientKeyEvents {
    private static final KeyMapping.Category CATEGORY = new KeyMapping.Category(
            Identifier.fromNamespaceAndPath(AdminXrayMod.MOD_ID, "keys")
    );

    private static final KeyMapping TOGGLE = new KeyMapping(
            "key.atmadminxray.toggle", GLFW.GLFW_KEY_X, CATEGORY
    );
    private static final KeyMapping OPEN_MENU = new KeyMapping(
            "key.atmadminxray.menu", GLFW.GLFW_KEY_O, CATEGORY
    );

    private ClientKeyEvents() { }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        event.register(TOGGLE);
        event.register(OPEN_MENU);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        while (TOGGLE.consumeClick()) {
            XrayClient.toggle();
        }
        while (OPEN_MENU.consumeClick()) {
            XrayClient.openMenu();
        }
    }
}
