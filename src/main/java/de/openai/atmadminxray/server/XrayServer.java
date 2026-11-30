package de.openai.atmadminxray.server;

import de.openai.atmadminxray.AdminXrayMod;
import de.openai.atmadminxray.network.XrayControlPayload;
import de.openai.atmadminxray.network.XrayDataPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = AdminXrayMod.MOD_ID)
public final class XrayServer {
    private static final int DEFAULT_RADIUS = 16;
    private static final int MIN_RADIUS = 8;
    private static final int MAX_RADIUS = 24;
    private static final int SCAN_INTERVAL_TICKS = 40; // 2 seconds
    private static final int MAX_RESULTS = 96;
    private static final Map<UUID, Session> SESSIONS = new HashMap<>();
    private static int tickCounter = 0;

    private XrayServer() { }

    public static void handleControl(XrayControlPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) {
            return;
        }

        if (!player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
            SESSIONS.remove(player.getUUID());
            send(player, false, false, DEFAULT_RADIUS, "");
            return;
        }

        Session session = SESSIONS.computeIfAbsent(player.getUUID(), ignored -> new Session());
        switch (payload.action()) {
            case XrayControlPayload.ACTION_TOGGLE -> session.enabled = !session.enabled;
            case XrayControlPayload.ACTION_SET -> {
                session.enabled = payload.enabled();
                session.radius = clampRadius(payload.radius());
            }
            case XrayControlPayload.ACTION_SYNC -> {
                // A sync request only reads the server's state; it cannot enable X-ray.
            }
            default -> {
                return;
            }
        }

        String results = session.enabled ? scan(player.level(), player, session.radius) : "";
        send(player, true, session.enabled, session.radius, results);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (++tickCounter % SCAN_INTERVAL_TICKS != 0 || SESSIONS.isEmpty()) {
            return;
        }

        MinecraftServer server = event.getServer();
        Iterator<Map.Entry<UUID, Session>> iterator = SESSIONS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, Session> entry = iterator.next();
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            Session session = entry.getValue();

            if (player == null) {
                iterator.remove();
                continue;
            }
            if (!player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
                send(player, false, false, DEFAULT_RADIUS, "");
                iterator.remove();
                continue;
            }
            if (!session.enabled) {
                continue;
            }

            String results = scan(player.level(), player, session.radius);
            send(player, true, true, session.radius, results);
        }
    }

    private static String scan(ServerLevel level, ServerPlayer player, int radius) {
        BlockPos center = BlockPos.containing(player.getX(), player.getY(), player.getZ());
        int verticalRadius = Math.max(6, radius / 2);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        List<OreHit> hits = new ArrayList<>();
        int radiusSquared = radius * radius;

        for (int x = center.getX() - radius; x <= center.getX() + radius; x++) {
            for (int y = Math.max(level.getMinY(), center.getY() - verticalRadius);
                 y <= Math.min(level.getMaxY() - 1, center.getY() + verticalRadius); y++) {
                for (int z = center.getZ() - radius; z <= center.getZ() + radius; z++) {
                    int dx = x - center.getX();
                    int dy = y - center.getY();
                    int dz = z - center.getZ();
                    long distanceSquared = (long) dx * dx + (long) dy * dy + (long) dz * dz;
                    if (distanceSquared > radiusSquared) {
                        continue;
                    }

                    cursor.set(x, y, z);
                    // Do not load new chunks just to scan them.
                    if (!level.hasChunkAt(cursor)) {
                        continue;
                    }

                    BlockState state = level.getBlockState(cursor);
                    var blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock());
                    if (blockId == null || !looksLikeOre(blockId.getPath())) {
                        continue;
                    }

                    hits.add(new OreHit(x, y, z, blockId.toString(), distanceSquared));
                }
            }
        }

        hits.sort(Comparator.comparingLong(OreHit::distanceSquared));
        StringBuilder serialized = new StringBuilder();
        for (int i = 0; i < Math.min(MAX_RESULTS, hits.size()); i++) {
            OreHit hit = hits.get(i);
            serialized.append(hit.x()).append(',')
                    .append(hit.y()).append(',')
                    .append(hit.z()).append('@')
                    .append(hit.blockId()).append(';');
        }
        return serialized.toString();
    }

    private static boolean looksLikeOre(String path) {
        String normalized = path.toLowerCase(Locale.ROOT);
        return normalized.contains("ore") && !normalized.contains("ore_dictionary");
    }

    private static int clampRadius(int radius) {
        return Math.max(MIN_RADIUS, Math.min(MAX_RADIUS, radius));
    }

    private static void send(ServerPlayer player, boolean allowed, boolean enabled, int radius, String entries) {
        PacketDistributor.sendToPlayer(
                player,
                new XrayDataPayload(allowed, enabled, clampRadius(radius), entries)
        );
    }

    private record OreHit(int x, int y, int z, String blockId, long distanceSquared) { }

    private static final class Session {
        private boolean enabled;
        private int radius = DEFAULT_RADIUS;
    }
}
