package com.tomslivestockoverhaul.client;

import com.tomslivestockoverhaul.TomsLivestockOverhaul;
import com.tomslivestockoverhaul.genetics.Trait;
import net.minecraft.resources.ResourceLocation;

/**
 * Builds the ResourceLocation for a trait's texture file. Trait.textureBase() is already
 * "<species>/<id>" (e.g. "sheep/patched"), matching assets/rag/textures/entity/<species>/<id>.png.
 */
public final class TraitTextures {

    public static ResourceLocation of(Trait trait) {
        return ResourceLocation.fromNamespaceAndPath(TomsLivestockOverhaul.MODID, "textures/entity/" + trait.textureBase() + ".png");
    }

    /** Sheep: appends "_sheared" when sheared, matching the provided *_sheared.png files. */
    public static ResourceLocation sheepOf(Trait trait, boolean sheared) {
        String path = trait.textureBase() + (sheared ? "_sheared" : "");
        return ResourceLocation.fromNamespaceAndPath(TomsLivestockOverhaul.MODID, "textures/entity/" + path + ".png");
    }

    /** Wolf: appends "_wild" / "_tame" / "_angry", matching the provided files. */
    public static ResourceLocation wolfOf(Trait trait, String state) {
        String path = trait.textureBase() + "_" + state;
        return ResourceLocation.fromNamespaceAndPath(TomsLivestockOverhaul.MODID, "textures/entity/" + path + ".png");
    }

    private TraitTextures() {}
}
