package de.openai.atmadminxray.network;

import de.openai.atmadminxray.AdminXrayMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Server-authoritative result packet. entries format: x,y,z@namespace:block_id; */
public record XrayDataPayload(boolean allowed, boolean enabled, int radius, String entries)
        implements CustomPacketPayload {

    public static final Type<XrayDataPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(AdminXrayMod.MOD_ID, "data")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, XrayDataPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.BOOL, XrayDataPayload::allowed,
                    ByteBufCodecs.BOOL, XrayDataPayload::enabled,
                    ByteBufCodecs.VAR_INT, XrayDataPayload::radius,
                    ByteBufCodecs.STRING_UTF8, XrayDataPayload::entries,
                    XrayDataPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
