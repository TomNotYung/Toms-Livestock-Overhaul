package com.tomslivestockoverhaul.client;

import com.tomslivestockoverhaul.genetics.Genotype;
import com.tomslivestockoverhaul.genetics.Species;
import com.tomslivestockoverhaul.genetics.Trait;
import com.tomslivestockoverhaul.registry.RAGAttachments;
import net.minecraft.client.renderer.entity.ChickenRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Chicken;

public class GeneticChickenRenderer extends ChickenRenderer {

    public GeneticChickenRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(Chicken chicken) {
        Genotype genotype = chicken.getData(RAGAttachments.GENOTYPE.get());
        if (genotype.species() != Species.CHICKEN) return super.getTextureLocation(chicken);
        Trait trait = genotype.phenotype();
        return trait.isDefault() ? super.getTextureLocation(chicken) : TraitTextures.of(trait);
    }
}
