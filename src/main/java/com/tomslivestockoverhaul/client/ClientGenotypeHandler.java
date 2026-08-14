package com.tomslivestockoverhaul.client;

import com.tomslivestockoverhaul.network.GenotypeSyncPayload;
import com.tomslivestockoverhaul.registry.RAGAttachments;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class ClientGenotypeHandler {

    public static void handle(GenotypeSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            var level = Minecraft.getInstance().level;
            if (level == null) return;
            Entity entity = level.getEntity(payload.entityId());
            if (entity != null) {
                entity.setData(RAGAttachments.GENOTYPE.get(), payload.genotype());
            }
        });
    }

    private ClientGenotypeHandler() {}
}
