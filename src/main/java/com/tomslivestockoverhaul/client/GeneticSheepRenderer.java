package com.tomslivestockoverhaul.client;

import com.tomslivestockoverhaul.genetics.Genotype;
import com.tomslivestockoverhaul.genetics.Species;
import com.tomslivestockoverhaul.genetics.Trait;
import com.tomslivestockoverhaul.registry.RAGAttachments;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.SheepRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Sheep;

public class GeneticSheepRenderer extends SheepRenderer {

    public GeneticSheepRenderer(EntityRendererProvider.Context context) {
        super(context);
        // Deliberately not touching the wool layer: it's a separate 3D cube in vanilla, not part
        // of the texture, so we let it render normally (tinted per the sheep's dye color) for every
        // sheep. Our trait textures still show on the skin underneath (head, legs, torso edges).
    }

    @Override
    public ResourceLocation getTextureLocation(Sheep sheep) {
        Genotype genotype = sheep.getData(RAGAttachments.GENOTYPE.get());
        if (genotype.species() != Species.SHEEP) return super.getTextureLocation(sheep);
        Trait trait = genotype.phenotype();
        if (trait.isDefault()) return super.getTextureLocation(sheep);
        return TraitTextures.sheepOf(trait, sheep.isSheared());
    }
}
