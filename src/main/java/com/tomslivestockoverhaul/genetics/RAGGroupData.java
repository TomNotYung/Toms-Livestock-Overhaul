package com.tomslivestockoverhaul.genetics;

import net.minecraft.world.entity.AgeableMob;

/**
 * Threaded through NeoForge's FinalizeSpawnEvent for every member of one natural spawn
 * group (e.g. one flock of sheep spawned together), so every member of the group ends up with the
 * same homozygous starting genotype/skin - matching vanilla's own pattern for Sheep wool colour.
 *
 * Must extend AgeableMob.AgeableMobGroupData (not just implement SpawnGroupData directly) -
 * vanilla's own AgeableMob/Animal spawn code casts the group data to that type internally, and
 * a plain SpawnGroupData causes a ClassCastException during chunk/world generation.
 */
public class RAGGroupData extends AgeableMob.AgeableMobGroupData {
    public final Species species;
    public final String traitId;

    public RAGGroupData(Species species, String traitId) {
        super(true);
        this.species = species;
        this.traitId = traitId;
    }
}

