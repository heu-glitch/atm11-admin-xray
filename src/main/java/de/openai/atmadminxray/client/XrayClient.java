package de.openai.atmadminxray.client;

import de.openai.atmadminxray.network.XrayControlPayload;
import de.openai.atmadminxray.network.XrayDataPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class XrayClient {
    private static boolean allowed;
    private static boolean enabled;
    private static int radius = 16;
    private static final List<OreEntry> ENTRIES = new ArrayList<>();

    private XrayClient() { }

    public static void toggle() {
        if (Minecraft.getInstance().player == null) return;
        ClientPacketDistributor.sendToServer(
                new XrayControlPayload(XrayControlPayload.ACTION_TOGGLE, false, radius)
        );
    }

    public static void openMenu() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return;
        minecraft.setScreen(new XrayScreen());
    }

    public static void requestSync() {
        if (Minecraft.getInstance().player == null) return;
        ClientPacketDistributor.sendToServer(
                new XrayControlPayload(XrayControlPayload.ACTION_SYNC, false, radius)
        );
    }

    public static void setSettings(boolean newEnabled, int newRadius) {
        if (Minecraft.getInstance().player == null) return;
        radius = Math.max(8, Math.min(24, newRadius));
        ClientPacketDistributor.sendToServer(
                new XrayControlPayload(XrayControlPayload.ACTION_SET, newEnabled, radius)
        );
    }

    public static void apply(XrayDataPayload payload) {
        allowed = payload.allowed();
        enabled = payload.allowed() && payload.enabled();
        radius = Math.max(8, Math.min(24, payload.radius()));
        ENTRIES.clear();

        if (payload.allowed() && !payload.entries().isBlank()) {
            for (String token : payload.entries().split(";")) {
                try {
                    String[] halves = token.split("@", 2);
                    String[] xyz = halves[0].split(",", 3);
                    if (xyz.length != 3 || halves.length != 2) continue;
                    ENTRIES.add(new OreEntry(
                            Integer.parseInt(xyz[0]),
                            Integer.parseInt(xyz[1]),
                            Integer.parseInt(xyz[2]),
                            halves[1]
                    ));
                } catch (RuntimeException ignored) {
                    // Ignore a malformed entry rather than breaking the HUD.
                }
            }
        }

        if (Minecraft.getInstance().screen instanceof XrayScreen screen) {
            screen.refreshLabels();
        }
    }

    public static boolean allowed() { return allowed; }
    public static boolean enabled() { return enabled; }
    public static int radius() { return radius; }

    public static List<OreEntry> sortedEntries() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return List.of();
        BlockPos playerPos = minecraft.player.blockPosition();
        return ENTRIES.stream()
                .sorted(Comparator.comparingDouble(e -> distanceSquared(playerPos, e)))
                .toList();
    }

    public static double distance(BlockPos playerPos, OreEntry entry) {
        return Math.sqrt(distanceSquared(playerPos, entry));
    }

    private static double distanceSquared(BlockPos playerPos, OreEntry entry) {
        double dx = entry.x() + 0.5 - (playerPos.getX() + 0.5);
        double dy = entry.y() + 0.5 - (playerPos.getY() + 0.5);
        double dz = entry.z() + 0.5 - (playerPos.getZ() + 0.5);
        return dx * dx + dy * dy + dz * dz;
    }

    public record OreEntry(int x, int y, int z, String blockId) { }
}
