package com.tomslivestockoverhaul.client;

import com.tomslivestockoverhaul.genetics.Genotype;
import com.tomslivestockoverhaul.genetics.Species;
import com.tomslivestockoverhaul.genetics.Trait;
import com.tomslivestockoverhaul.registry.RAGAttachments;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.PigRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Pig;

public class GeneticPigRenderer extends PigRenderer {

    public GeneticPigRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(Pig pig) {
        Genotype genotype = pig.getData(RAGAttachments.GENOTYPE.get());
        if (genotype.species() != Species.PIG) return super.getTextureLocation(pig);
        Trait trait = genotype.phenotype();
        return trait.isDefault() ? super.getTextureLocation(pig) : TraitTextures.of(trait);
    }
}
