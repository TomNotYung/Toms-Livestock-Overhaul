package com.tomslivestockoverhaul.event;

import com.tomslivestockoverhaul.config.RAGConfig;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import org.joml.Vector3f;

import java.util.List;

/**
 * Directly damages and particle-spawns on any Pig/Cow/Sheep/Chicken that's crammed together with
 * too many others (all four species count toward the same limit, not per-species). No custom
 * MobEffect/status icon involved - just vanilla dust particles (color set to brown) and direct
 * damage on a timer. Doesn't apply to Wolves.
 */
@EventBusSubscriber
public final class CrowdingHandler {

    private static final DustParticleOptions BROWN_DUST = new DustParticleOptions(new Vector3f(0.48F, 0.35F, 0.24F), 1.2F);

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof LivingEntity living) || !isCrowdEligible(living)) return;
        if (!(living.level() instanceof ServerLevel serverLevel)) return;

        int checkInterval = RAGConfig.crowdCheckIntervalTicks();
        if (checkInterval <= 0 || living.tickCount % checkInterval != 0) return;

        double radius = RAGConfig.crowdRadius();
        AABB area = living.getBoundingBox().inflate(radius);
        List<LivingEntity> nearby = serverLevel.getEntitiesOfClass(LivingEntity.class, area, CrowdingHandler::isCrowdEligible);
        if (nearby.size() < RAGConfig.crowdThreshold()) return;

        // Brown particles rise off the animal every check while it's crammed.
        serverLevel.sendParticles(BROWN_DUST,
                living.getX(), living.getY() + living.getBbHeight() * 0.5, living.getZ(),
                6, living.getBbWidth() * 0.3, living.getBbHeight() * 0.3, living.getBbWidth() * 0.3, 0.01);

        // Damage lands on its own slower cadence, independent of how often we check crowding.
        int damageInterval = RAGConfig.crammedDamageIntervalTicks();
        if (damageInterval > 0 && living.tickCount % damageInterval == 0) {
            living.hurt(living.damageSources().magic(), (float) RAGConfig.crammedDamageAmount());
        }
    }

    private static boolean isCrowdEligible(Entity entity) {
        return entity instanceof Pig || entity instanceof Cow || entity instanceof Sheep || entity instanceof Chicken;
    }

    private CrowdingHandler() {}
}
