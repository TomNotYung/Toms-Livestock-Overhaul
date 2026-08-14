package com.tomslivestockoverhaul.genetics;

import java.util.Set;

/**
 * One genetic trait belonging to a {@link Species}.
 *
 * id              - lowercase key, e.g. "patched", "default"
 * textureBase     - path (no extension, relative to assets/tomslivestockoverhaul/textures/entity/<species>/)
 *                   used to build the actual texture ResourceLocation. Null for the special "default" trait,
 *                   which just falls back to the vanilla texture instead of a mod texture.
 * defaultWeight   - starting dominance weight; higher wins in a heterozygous pairing. This is only
 *                   the *default* used to seed the config the first time it's generated - the live
 *                   value used at runtime always comes from RAGConfig so it stays adjustable.
 * defaultClimates - starting set of biome-temperature categories this trait can naturally spawn in.
 *                   Also just a seed for the config - live values come from RAGConfig. Doesn't affect
 *                   breeding, only which traits are eligible when a wild group first spawns.
 */
public record Trait(Species species, String id, String textureBase, int defaultWeight, Set<Climate> defaultClimates) {

    public boolean isDefault() {
        return "default".equals(id);
    }

    public String configKey() {
        return species.id + "_" + id;
    }
}
