package com.tomslivestockoverhaul.genetics;

import com.tomslivestockoverhaul.config.RAGConfig;
import com.tomslivestockoverhaul.network.GenotypeSyncPayload;
import com.tomslivestockoverhaul.registry.RAGAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.level.ServerLevelAccessor;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.BabyEntitySpawnEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.Random;

/**
 * Hooks natural spawns via FinalizeSpawnEvent and breeding via BabyEntitySpawnEvent
 * (both net.neoforged.neoforge.event.entity.living), confirmed against the NeoForge 1.21.x javadoc.
 */
@EventBusSubscriber
public final class GeneticsEvents {

    private static final Random RANDOM = new Random();

    /** Resolves which Species an entity is, or null if it's not one this mod tracks. */
    public static Species speciesOf(Entity entity) {
        if (entity instanceof Sheep) return Species.SHEEP;
        if (entity instanceof Chicken) return Species.CHICKEN;
        if (entity instanceof Cow) return Species.COW;
        if (entity instanceof Pig) return Species.PIG;
        if (entity instanceof Wolf) return Species.WOLF;
        return null;
    }

    // --- Natural spawns: whole groups share one random homozygous trait, chosen from whichever
    // traits are eligible for the biome's climate at the spawn location ---
    @SubscribeEvent
    public static void onFinalizeSpawn(FinalizeSpawnEvent event) {
        Mob mob = event.getEntity();
        Species species = speciesOf(mob);
        if (species == null) return;

        String traitId;
        if (event.getSpawnData() instanceof RAGGroupData group && group.species == species) {
            traitId = group.traitId;
        } else {
            Climate climate = climateAt(event.getLevel(), mob.blockPosition());
            Trait picked = randomTrait(species, climate);
            traitId = picked.id();
            event.setSpawnData(new RAGGroupData(species, traitId));
        }
        syncGenotype(mob, Genotype.homozygous(species, traitId));
    }

    // --- Breeding: offspring genotype is a Punnett-square draw from both parents, regardless of
    // the biome they're born in - climate only gates wild spawns, not inheritance ---
    @SubscribeEvent
    public static void onBabySpawn(BabyEntitySpawnEvent event) {
        Species species = speciesOf(event.getParentA());
        if (species == null || speciesOf(event.getParentB()) != species) return;
        if (!(event.getChild() instanceof Mob childMob)) return;

        Genotype gA = event.getParentA().getData(RAGAttachments.GENOTYPE.get());
        Genotype gB = event.getParentB().getData(RAGAttachments.GENOTYPE.get());
        Genotype offspring = Genotype.breed(gA, gB, RANDOM);
        syncGenotype(childMob, offspring);
    }

    // --- Safety net: entities that slip in without ever hitting FinalizeSpawn (e.g. spawn eggs
    // used in ways that bypass it, or entities loaded from old saves before this mod existed)
    // get a climate-appropriate homozygous genotype the first time we see them.
    @SubscribeEvent
    public static void onJoinLevel(EntityJoinLevelEvent event) {
        Species species = speciesOf(event.getEntity());
        if (species == null || event.getLevel().isClientSide()) return;
        Mob mob = (Mob) event.getEntity();
        if (!mob.hasData(RAGAttachments.GENOTYPE.get())) {
            Climate climate = event.getLevel() instanceof ServerLevel serverLevel
                    ? climateAt(serverLevel, mob.blockPosition())
                    : Climate.TEMPERATE;
            Trait picked = randomTrait(species, climate);
            syncGenotype(mob, Genotype.homozygous(species, picked.id()));
        }
    }

    // --- Catch-up sync: a player who only just came within render range of an already-tagged
    // animal (e.g. walked up to it, or logged in nearby) needs the genotype sent to them directly,
    // since the broadcast in syncGenotype() only reaches players tracking the entity at that moment.
    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        Species species = speciesOf(event.getTarget());
        if (species == null) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Mob mob = (Mob) event.getTarget();
        Genotype genotype = mob.getData(RAGAttachments.GENOTYPE.get());
        PacketDistributor.sendToPlayer(player, new GenotypeSyncPayload(mob.getId(), genotype));
    }

    /** Sets the genotype server-side and pushes it to every client currently tracking the animal. */
    private static void syncGenotype(Mob mob, Genotype genotype) {
        mob.setData(RAGAttachments.GENOTYPE.get(), genotype);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(mob, new GenotypeSyncPayload(mob.getId(), genotype));
    }

    /** Picks a random trait among those eligible for the given climate; falls back to Default if none are. */
    private static Trait randomTrait(Species species, Climate climate) {
        List<Trait> eligible = TraitRegistry.get(species).stream()
                .filter(t -> RAGConfig.spawnsInClimate(t, climate))
                .toList();
        if (eligible.isEmpty()) return TraitRegistry.defaultTrait(species);
        return eligible.get(RANDOM.nextInt(eligible.size()));
    }

    /** Resolves the Climate bucket for a block position from the biome's base temperature. */
    private static Climate climateAt(ServerLevelAccessor level, BlockPos pos) {
        float temperature = level.getBiome(pos).value().getBaseTemperature();
        return RAGConfig.climateOf(temperature);
    }

    private GeneticsEvents() {}
}

