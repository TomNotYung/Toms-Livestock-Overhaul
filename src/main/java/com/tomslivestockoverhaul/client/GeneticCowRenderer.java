package com.tomslivestockoverhaul.client;

import com.tomslivestockoverhaul.genetics.Genotype;
import com.tomslivestockoverhaul.genetics.Species;
import com.tomslivestockoverhaul.genetics.Trait;
import com.tomslivestockoverhaul.registry.RAGAttachments;
import net.minecraft.client.renderer.entity.CowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Cow;

public class GeneticCowRenderer extends CowRenderer {

    public GeneticCowRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(Cow cow) {
        Genotype genotype = cow.getData(RAGAttachments.GENOTYPE.get());
        if (genotype.species() != Species.COW) return super.getTextureLocation(cow);
        Trait trait = genotype.phenotype();
        return trait.isDefault() ? super.getTextureLocation(cow) : TraitTextures.of(trait);
    }
}
