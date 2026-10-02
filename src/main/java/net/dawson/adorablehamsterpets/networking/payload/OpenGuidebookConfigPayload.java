package net.dawson.adorablehamsterpets.networking.payload;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record OpenGuidebookConfigPayload() implements CustomPacketPayload {
    public static final OpenGuidebookConfigPayload INSTANCE = new OpenGuidebookConfigPayload();
    public static final Type<OpenGuidebookConfigPayload> ID = new Type<>(Identifier.fromNamespaceAndPath("adorablehamsterpets", "open_guidebook_config"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenGuidebookConfigPayload> CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() { return ID; }
}
