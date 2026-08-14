package com.tomslivestockoverhaul.event;

import com.tomslivestockoverhaul.config.RAGConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * When a Pig/Cow/Sheep/Chicken is attacked, nearby animals of the same four species panic too.
 *
 * Still sets vanilla's lastHurtByMob hint (harmless, keeps other vanilla systems consistent), but
 * relies primarily on directly commanding each bystander's PathNavigation to move away from the
 * attacker - Mob#getNavigation() is a long-stable, unrelated system, so this guarantees visible
 * fleeing regardless of whatever conditions vanilla's own PanicGoal internally requires beyond
 * just the lastHurtByMob flag (confirmed via testing that the flag alone wasn't sufficient).
 * Doesn't apply to Wolves.
 */
@EventBusSubscriber
public final class PanicHandler {

    private static final Map<Mob, Integer> LAST_SEEN_HURT_TIMESTAMP = new WeakHashMap<>();

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof Mob hurtMob) || !isPanicEligible(hurtMob)) return;
        if (!(hurtMob.level() instanceof ServerLevel serverLevel)) return;

        LivingEntity attacker = hurtMob.getLastHurtByMob();
        int timestamp = hurtMob.getLastHurtByMobTimestamp();
        Integer previous = LAST_SEEN_HURT_TIMESTAMP.put(hurtMob, timestamp);

        boolean isFreshAttack = attacker != null && previous != null && previous != timestamp;
        if (!isFreshAttack) return;

        double radius = RAGConfig.panicRadius();
        AABB area = hurtMob.getBoundingBox().inflate(radius);
        List<Mob> nearby = serverLevel.getEntitiesOfClass(Mob.class, area, PanicHandler::isPanicEligible);

        for (Mob mob : nearby) {
            if (mob == hurtMob) continue; // it's already handling its own flee reaction
            mob.setLastHurtByMob(attacker);
            LAST_SEEN_HURT_TIMESTAMP.put(mob, mob.getLastHurtByMobTimestamp());
            flee(mob, attacker);
        }
    }

    /** Directly commands the mob to run away from the attacker's position. */
    private static void flee(Mob mob, LivingEntity attacker) {
        Vec3 away = mob.position().subtract(attacker.position());
        if (away.lengthSqr() < 1.0E-4) {
            away = new Vec3(mob.getRandom().nextDouble() - 0.5, 0.0, mob.getRandom().nextDouble() - 0.5);
        }
        Vec3 target = mob.position().add(away.normalize().scale(RAGConfig.fleeDistance()));
        mob.getNavigation().moveTo(target.x, target.y, target.z, RAGConfig.fleeSpeed());
    }

    private static boolean isPanicEligible(Entity entity) {
        return entity instanceof Pig || entity instanceof Cow || entity instanceof Sheep || entity instanceof Chicken;
    }

    private PanicHandler() {}
}
