package de.openai.atmadminxray.client;

import de.openai.atmadminxray.AdminXrayMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

import java.util.List;

@EventBusSubscriber(modid = AdminXrayMod.MOD_ID, value = Dist.CLIENT)
public final class ClientHudEvents {
    private ClientHudEvents() { }

    @SubscribeEvent
    public static void renderHud(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!XrayClient.allowed() || !XrayClient.enabled()
                || minecraft.player == null || minecraft.screen != null) {
            return;
        }

        GuiGraphicsExtractor graphics = event.getGuiGraphics();
        List<XrayClient.OreEntry> entries = XrayClient.sortedEntries();
        int shown = Math.min(8, entries.size());
        int x = 8;
        int y = 8;
        int width = 246;
        int height = 28 + shown * 13;
        graphics.fill(x, y, x + width, y + height, 0xC9141B24);
        graphics.outline(x, y, width, height, 0xFF66D9FF);
        graphics.text(minecraft.font, "ADMIN X-RAY  |  " + entries.size() + " Treffer", x + 8, y + 6, 0xFFFFFFFF);

        BlockPos playerPos = minecraft.player.blockPosition();
        for (int i = 0; i < shown; i++) {
            XrayClient.OreEntry entry = entries.get(i);
            String name = displayName(entry.blockId());
            double distance = XrayClient.distance(playerPos, entry);
            String line = String.format(java.util.Locale.ROOT,
                    "%s  %.1fm  [%d %d %d]", name, distance, entry.x(), entry.y(), entry.z());
            graphics.text(minecraft.font, line, x + 8, y + 22 + i * 13, 0xFFFFFFFF);
        }
    }

    private static String displayName(String blockId) {
        String path = blockId;
        int colon = path.indexOf(':');
        if (colon >= 0) path = path.substring(colon + 1);
        return path.replace('_', ' ');
    }
}
