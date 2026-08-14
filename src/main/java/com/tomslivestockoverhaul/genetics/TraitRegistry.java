package com.tomslivestockoverhaul.genetics;

import java.util.*;

/**
 * Static registry of every Trait for every Species, in dominance order (index 0 = most dominant),
 * plus a default climate tag per trait (including "default" itself, per-species). Both the
 * dominance order and climate tags below are only *seeds* used to generate RAGConfig the first
 * time - after that the config file is the source of truth, so everything here stays adjustable
 * in-game without recompiling.
 */
public final class TraitRegistry {

    private static final Map<Species, List<Trait>> TRAITS = new EnumMap<>(Species.class);

    /** One trait's id plus which climate(s) it's allowed to naturally spawn in. */
    private record Spec(String id, Climate... climates) {}

    static {
        register(Species.SHEEP, EnumSet.of(Climate.TEMPERATE, Climate.HOT),
                new Spec("patched", Climate.TEMPERATE),
                new Spec("rocky", Climate.TEMPERATE, Climate.HOT),
                new Spec("fuzzy", Climate.COLD));

        register(Species.CHICKEN, EnumSet.of(Climate.TEMPERATE),
                new Spec("stormy", Climate.COLD),
                new Spec("bronzed", Climate.TEMPERATE),
                new Spec("gold_crested", Climate.TEMPERATE),
                new Spec("midnight", Climate.TEMPERATE),
                new Spec("skewbald", Climate.TEMPERATE, Climate.HOT),
                new Spec("duck", Climate.TEMPERATE),
                new Spec("amber", Climate.HOT));

        register(Species.COW, EnumSet.of(Climate.TEMPERATE),
                new Spec("wooly", Climate.COLD),
                new Spec("pinto", Climate.TEMPERATE),
                new Spec("dairy", Climate.TEMPERATE),
                new Spec("sunset", Climate.HOT),
                new Spec("ashen", Climate.COLD),
                new Spec("cookie", Climate.TEMPERATE, Climate.COLD),
                new Spec("umbra", Climate.COLD));

        register(Species.PIG, EnumSet.of(Climate.TEMPERATE, Climate.HOT),
                new Spec("spotted", Climate.TEMPERATE),
                new Spec("mottled", Climate.COLD, Climate.TEMPERATE),
                new Spec("piebald", Climate.TEMPERATE),
                new Spec("pink_footed", Climate.TEMPERATE),
                new Spec("sooty", Climate.COLD, Climate.TEMPERATE));

        // Wolf left unchanged from the original proposal - "default" spawns in every climate.
        register(Species.WOLF, EnumSet.allOf(Climate.class),
                new Spec("ashen", Climate.COLD),
                new Spec("basenji", Climate.HOT),
                new Spec("black", Climate.TEMPERATE),
                new Spec("chestnut", Climate.TEMPERATE),
                new Spec("french_bulldog", Climate.TEMPERATE),
                new Spec("german_shepherd", Climate.TEMPERATE),
                new Spec("golden_retriever", Climate.TEMPERATE),
                new Spec("husky", Climate.COLD),
                new Spec("jupiter", Climate.TEMPERATE),
                new Spec("rusty", Climate.HOT),
                new Spec("snowy", Climate.COLD),
                new Spec("spotted", Climate.TEMPERATE),
                new Spec("striped", Climate.HOT),
                new Spec("white_terrier", Climate.COLD),
                new Spec("woods", Climate.TEMPERATE));
    }

    private static void register(Species species, Set<Climate> defaultTraitClimates, Spec... specs) {
        List<Trait> list = new ArrayList<>();
        int n = specs.length;
        for (int i = 0; i < n; i++) {
            Spec spec = specs[i];
            int weight = n - i; // most dominant (first listed) gets highest weight
            Set<Climate> climates = EnumSet.copyOf(Arrays.asList(spec.climates()));
            list.add(new Trait(species, spec.id(), species.id + "/" + spec.id(), weight, climates));
        }
        // "default" is always present, least dominant, and has no mod texture - but which
        // climate(s) it naturally spawns in is now configurable per species like any other trait.
        list.add(new Trait(species, "default", null, 0, EnumSet.copyOf(defaultTraitClimates)));
        TRAITS.put(species, Collections.unmodifiableList(list));
    }

    public static List<Trait> get(Species species) {
        return TRAITS.get(species);
    }

    public static Trait byId(Species species, String id) {
        for (Trait t : TRAITS.get(species)) {
            if (t.id().equals(id)) return t;
        }
        return defaultTrait(species);
    }

    public static Trait defaultTrait(Species species) {
        return byId0(species, "default");
    }

    private static Trait byId0(Species species, String id) {
        for (Trait t : TRAITS.get(species)) {
            if (t.id().equals(id)) return t;
        }
        throw new IllegalStateException("Missing default trait for " + species);
    }

    public static Collection<Species> speciesValues() {
        return List.of(Species.values());
    }

    private TraitRegistry() {}
}
