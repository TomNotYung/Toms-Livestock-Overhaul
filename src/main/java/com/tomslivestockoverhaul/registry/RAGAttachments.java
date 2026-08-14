package com.tomslivestockoverhaul.registry;

import com.tomslivestockoverhaul.TomsLivestockOverhaul;
import com.tomslivestockoverhaul.genetics.Genotype;
import com.tomslivestockoverhaul.genetics.Species;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public final class RAGAttachments {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, TomsLivestockOverhaul.MODID);

    /**
     * Holds the two hidden alleles for whichever of the five species this entity is.
     * Not present (or meaningless) on any entity that isn't one of Sheep/Chicken/Cow/Pig/Wolf -
     * always check the entity's actual type before trusting this, since the default value below
     * is just a placeholder used until the real genotype is assigned on spawn/breed.
     */
    public static final Supplier<AttachmentType<Genotype>> GENOTYPE = ATTACHMENT_TYPES.register(
            "genotype",
            () -> AttachmentType.builder(() -> Genotype.homozygous(Species.SHEEP, "default"))
                    .serialize(Genotype.CODEC)
                    .build());

    private RAGAttachments() {}
}
