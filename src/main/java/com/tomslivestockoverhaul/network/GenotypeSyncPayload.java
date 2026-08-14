package com.tomslivestockoverhaul.network;

import com.tomslivestockoverhaul.TomsLivestockOverhaul;
import com.tomslivestockoverhaul.genetics.Genotype;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * 1.21.1 has no built-in attachment auto-sync (that was added in a later version), so genotype
 * has to be pushed to clients by hand with this packet - see GeneticsEvents (sends it) and
 * ClientGenotypeHandler (receives it).
 */
public record GenotypeSyncPayload(int entityId, Genotype genotype) implements CustomPacketPayload {

    public static final Type<GenotypeSyncPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TomsLivestockOverhaul.MODID, "genotype_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, GenotypeSyncPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, GenotypeSyncPayload::entityId,
            Genotype.STREAM_CODEC, GenotypeSyncPayload::genotype,
            GenotypeSyncPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
