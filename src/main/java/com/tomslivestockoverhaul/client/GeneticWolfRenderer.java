package com.tomslivestockoverhaul.client;

import com.tomslivestockoverhaul.genetics.Genotype;
import com.tomslivestockoverhaul.genetics.Species;
import com.tomslivestockoverhaul.genetics.Trait;
import com.tomslivestockoverhaul.registry.RAGAttachments;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.WolfRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Wolf;

public class GeneticWolfRenderer extends WolfRenderer {

    public GeneticWolfRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(Wolf wolf) {
        Genotype genotype = wolf.getData(RAGAttachments.GENOTYPE.get());
        if (genotype.species() != Species.WOLF) return super.getTextureLocation(wolf);
        Trait trait = genotype.phenotype();
        if (trait.isDefault()) return super.getTextureLocation(wolf);

        String state = wolf.isAngry() ? "angry" : wolf.isTame() ? "tame" : "wild";
        return TraitTextures.wolfOf(trait, state);
    }
}
