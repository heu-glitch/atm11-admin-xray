package de.openai.atmadminxray.network;

import de.openai.atmadminxray.AdminXrayMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record XrayControlPayload(int action, boolean enabled, int radius) implements CustomPacketPayload {
    public static final int ACTION_SYNC = 0;
    public static final int ACTION_TOGGLE = 1;
    public static final int ACTION_SET = 2;

    public static final Type<XrayControlPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(AdminXrayMod.MOD_ID, "control")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, XrayControlPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, XrayControlPayload::action,
                    ByteBufCodecs.BOOL, XrayControlPayload::enabled,
                    ByteBufCodecs.VAR_INT, XrayControlPayload::radius,
                    XrayControlPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
