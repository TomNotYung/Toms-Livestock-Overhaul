package com.tomslivestockoverhaul.config;

import com.tomslivestockoverhaul.genetics.Climate;
import com.tomslivestockoverhaul.genetics.Species;
import com.tomslivestockoverhaul.genetics.Trait;
import com.tomslivestockoverhaul.genetics.TraitRegistry;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.HashMap;
import java.util.Map;

/**
 * Two kinds of live-tunable, per-trait config values:
 * - dominance weight (which allele wins when an animal is heterozygous)
 * - which biome-temperature climate(s) the trait is allowed to naturally spawn in
 * Plus the global temperature thresholds that sort a biome into COLD / TEMPERATE / HOT.
 * Edit the generated config/tomslivestockoverhaul-common.toml to rebalance any of this without
 * touching code.
 */
public final class RAGConfig {

    public static final ModConfigSpec SPEC;
    private static final Map<String, ModConfigSpec.DoubleValue> WEIGHTS = new HashMap<>();
    private static final Map<String, ModConfigSpec.BooleanValue> CLIMATES = new HashMap<>();
    private static final ModConfigSpec.DoubleValue COLD_MAX_TEMP;
    private static final ModConfigSpec.DoubleValue HOT_MIN_TEMP;
    private static final ModConfigSpec.DoubleValue CROWD_RADIUS;
    private static final ModConfigSpec.IntValue CROWD_THRESHOLD;
    private static final ModConfigSpec.IntValue CROWD_CHECK_INTERVAL_TICKS;
    private static final ModConfigSpec.DoubleValue CRAMMED_DAMAGE_AMOUNT;
    private static final ModConfigSpec.IntValue CRAMMED_DAMAGE_INTERVAL_TICKS;
    private static final ModConfigSpec.DoubleValue PANIC_RADIUS;
    private static final ModConfigSpec.DoubleValue FLEE_SPEED;
    private static final ModConfigSpec.DoubleValue FLEE_DISTANCE;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.push("biome_temperature");
        builder.comment(
                "Thresholds used to sort a spawn location's biome temperature into COLD / TEMPERATE / HOT.",
                "Vanilla biome temperatures roughly range from about -0.5 (frozen peaks) to 2.0 (deserts/badlands);",
                "0.8 is roughly plains/forest. A location is COLD at or below cold_max_temperature,",
                "HOT at or above hot_min_temperature, and TEMPERATE in between.");
        COLD_MAX_TEMP = builder.defineInRange("cold_max_temperature", 0.2, -2.0, 2.0);
        HOT_MIN_TEMP = builder.defineInRange("hot_min_temperature", 0.95, -2.0, 2.0);
        builder.pop();

        builder.push("dominance_weights");
        builder.comment(
                "Dominance weight per genetic trait. When an animal is heterozygous (carries two",
                "different trait alleles), the allele with the HIGHER weight here determines its visible skin.",
                "Equal weights fall back to whichever allele came from parent A.",
                "Defaults follow the order the traits were designed in, most dominant first; 'default'",
                "(vanilla texture) starts at 0, the most recessive.");
        for (Species species : Species.values()) {
            builder.push(species.id);
            for (Trait trait : TraitRegistry.get(species)) {
                ModConfigSpec.DoubleValue value = builder
                        .comment(species.id + "'s '" + trait.id() + "' trait dominance weight")
                        .defineInRange(trait.id(), (double) trait.defaultWeight(), 0.0, 1000.0);
                WEIGHTS.put(trait.configKey(), value);
            }
            builder.pop();
        }
        builder.pop();

        builder.push("climate_spawning");
        builder.comment(
                "Which biome-temperature categories each trait (including 'default', the vanilla texture)",
                "is allowed to naturally spawn in. A wild group's location is checked once when it spawns;",
                "if none of a species' traits are eligible for that biome, 'default' spawns anyway as an",
                "absolute last-resort fallback regardless of this config, so groups are never left without",
                "a trait. This has no effect on breeding: offspring can inherit any allele from their",
                "parents regardless of what biome they're born in.");
        for (Species species : Species.values()) {
            builder.push(species.id);
            for (Trait trait : TraitRegistry.get(species)) {
                builder.push(trait.id());
                for (Climate climate : Climate.values()) {
                    ModConfigSpec.BooleanValue value = builder.define(
                            climate.name().toLowerCase(), trait.defaultClimates().contains(climate));
                    CLIMATES.put(climateKey(trait, climate), value);
                }
                builder.pop();
            }
            builder.pop();
        }
        builder.pop();

        builder.push("crowding");
        builder.comment(
                "Controls direct damage + particles applied when too many Pigs, Cows, Sheep, and Chickens",
                "are packed into a small space together - all four species count toward the same limit, and",
                "Wolves are never affected. Animals need room to graze!");
        CROWD_RADIUS = builder
                .comment("Radius in blocks used to count nearby animals around each one.")
                .defineInRange("crowd_radius", 3.0, 0.5, 16.0);
        CROWD_THRESHOLD = builder
                .comment("Number of eligible animals within crowd_radius (including the animal itself) before it's considered crammed.")
                .defineInRange("crowd_threshold", 8, 2, 128);
        CROWD_CHECK_INTERVAL_TICKS = builder
                .comment("How often (in ticks) each animal re-checks its surroundings. 20 ticks = 1 second.")
                .defineInRange("crowd_check_interval_ticks", 20, 1, 200);
        CRAMMED_DAMAGE_AMOUNT = builder
                .comment("Damage dealt per hit while crammed. 1 heart = 2.0.")
                .defineInRange("crammed_damage_amount", 2.0, 0.0, 40.0);
        CRAMMED_DAMAGE_INTERVAL_TICKS = builder
                .comment("Ticks between each damage hit while crammed. 20 ticks = 1 second; default 100 = 5 seconds.")
                .defineInRange("crammed_damage_interval_ticks", 100, 20, 2000);
        builder.pop();

        builder.push("panic");
        builder.comment(
                "Controls panic spreading: when a Pig, Cow, Sheep, or Chicken is attacked, nearby animals",
                "of the same four species flee too, just as if they'd been struck themselves. Doesn't apply",
                "to Wolves.");
        PANIC_RADIUS = builder
                .comment("Radius in blocks around an attacked animal that nearby animals will also panic within.")
                .defineInRange("panic_radius", 8.0, 0.5, 32.0);
        FLEE_SPEED = builder
                .comment("Speed multiplier bystanders move at while fleeing (1.0 = normal walk speed).")
                .defineInRange("flee_speed", 1.5, 0.5, 5.0);
        FLEE_DISTANCE = builder
                .comment("How far in blocks a bystander tries to run away from the attacker.")
                .defineInRange("flee_distance", 6.0, 1.0, 20.0);
        builder.pop();

        SPEC = builder.build();
    }

    public static double weightOf(Trait trait) {
        ModConfigSpec.DoubleValue value = WEIGHTS.get(trait.configKey());
        if (value == null || !SPEC.isLoaded()) {
            return trait.defaultWeight();
        }
        return value.get();
    }

    public static boolean spawnsInClimate(Trait trait, Climate climate) {
        ModConfigSpec.BooleanValue value = CLIMATES.get(climateKey(trait, climate));
        if (value == null || !SPEC.isLoaded()) {
            return trait.defaultClimates().contains(climate);
        }
        return value.get();
    }

    public static Climate climateOf(double biomeTemperature) {
        double coldMax = SPEC.isLoaded() ? COLD_MAX_TEMP.get() : 0.2;
        double hotMin = SPEC.isLoaded() ? HOT_MIN_TEMP.get() : 0.95;
        if (biomeTemperature <= coldMax) return Climate.COLD;
        if (biomeTemperature >= hotMin) return Climate.HOT;
        return Climate.TEMPERATE;
    }

    private static String climateKey(Trait trait, Climate climate) {
        return trait.configKey() + "_" + climate.name();
    }

    public static double crowdRadius() {
        return SPEC.isLoaded() ? CROWD_RADIUS.get() : 3.0;
    }

    public static int crowdThreshold() {
        return SPEC.isLoaded() ? CROWD_THRESHOLD.get() : 8;
    }

    public static int crowdCheckIntervalTicks() {
        return SPEC.isLoaded() ? CROWD_CHECK_INTERVAL_TICKS.get() : 20;
    }

    public static double crammedDamageAmount() {
        return SPEC.isLoaded() ? CRAMMED_DAMAGE_AMOUNT.get() : 2.0;
    }

    public static int crammedDamageIntervalTicks() {
        return SPEC.isLoaded() ? CRAMMED_DAMAGE_INTERVAL_TICKS.get() : 100;
    }

    public static double panicRadius() {
        return SPEC.isLoaded() ? PANIC_RADIUS.get() : 8.0;
    }

    public static double fleeSpeed() {
        return SPEC.isLoaded() ? FLEE_SPEED.get() : 1.5;
    }

    public static double fleeDistance() {
        return SPEC.isLoaded() ? FLEE_DISTANCE.get() : 6.0;
    }

    private RAGConfig() {}
}
