package com.tomslivestockoverhaul.genetics;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.tomslivestockoverhaul.config.RAGConfig;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.Random;

/**
 * The two hidden alleles an animal carries for its species' genetic trait.
 * The visible skin (phenotype) is whichever allele currently has the higher dominance weight
 * in RAGConfig; ties resolve to alleleA.
 */
public record Genotype(Species species, String alleleA, String alleleB) {

    public static final Codec<Genotype> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.STRING.xmap(Species::valueOf, s -> s.name()).fieldOf("species").forGetter(Genotype::species),
            Codec.STRING.fieldOf("allele_a").forGetter(Genotype::alleleA),
            Codec.STRING.fieldOf("allele_b").forGetter(Genotype::alleleB)
    ).apply(inst, Genotype::new));

    /** Needed so the server actually tells the client what an animal's genotype is, for rendering. */
    public static final StreamCodec<RegistryFriendlyByteBuf, Genotype> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8.map(Species::valueOf, Enum::name), Genotype::species,
            ByteBufCodecs.STRING_UTF8, Genotype::alleleA,
            ByteBufCodecs.STRING_UTF8, Genotype::alleleB,
            Genotype::new
    );

    public Trait phenotype() {
        Trait a = TraitRegistry.byId(species, alleleA);
        Trait b = TraitRegistry.byId(species, alleleB);
        double wa = RAGConfig.weightOf(a);
        double wb = RAGConfig.weightOf(b);
        return wb > wa ? b : a;
    }

    /** A homozygous genotype - both alleles the same trait. Used for fresh/default spawns. */
    public static Genotype homozygous(Species species, String alleleId) {
        return new Genotype(species, alleleId, alleleId);
    }

    /** Random homozygous genotype, used when a natural spawn starts a brand new group. */
    public static Genotype randomHomozygous(Species species, Random random) {
        var traits = TraitRegistry.get(species);
        Trait picked = traits.get(random.nextInt(traits.size()));
        return homozygous(species, picked.id());
    }

    /** Punnett-square style offspring: one random allele from each parent. */
    public static Genotype breed(Genotype parentA, Genotype parentB, Random random) {
        if (parentA.species() != parentB.species()) {
            throw new IllegalArgumentException("Cannot breed genotypes of different species");
        }
        String fromA = random.nextBoolean() ? parentA.alleleA() : parentA.alleleB();
        String fromB = random.nextBoolean() ? parentB.alleleA() : parentB.alleleB();
        return new Genotype(parentA.species(), fromA, fromB);
    }
}
