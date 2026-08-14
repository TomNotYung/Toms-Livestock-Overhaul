package com.tomslivestockoverhaul.client;

import com.tomslivestockoverhaul.TomsLivestockOverhaul;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** CLIENT-only: replaces the vanilla renderers for the 5 tracked species with genotype-aware ones. */
@EventBusSubscriber(modid = TomsLivestockOverhaul.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class RAGClientSetup {

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(EntityType.SHEEP, GeneticSheepRenderer::new);
        event.registerEntityRenderer(EntityType.CHICKEN, GeneticChickenRenderer::new);
        event.registerEntityRenderer(EntityType.COW, GeneticCowRenderer::new);
        event.registerEntityRenderer(EntityType.PIG, GeneticPigRenderer::new);
        event.registerEntityRenderer(EntityType.WOLF, GeneticWolfRenderer::new);
    }

    private RAGClientSetup() {}
}
