package chai.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

import java.util.concurrent.ThreadLocalRandom;

public final class TriggerBot {
    private static long nextAttackAtMs = 0L;

    private TriggerBot() {
    }

    public static void tick(MinecraftClient client) {
        if (ChaiVisuals.config == null || !ChaiVisuals.config.triggerbot) {
            return;
        }
        if (client.player == null || client.world == null || client.interactionManager == null) {
            return;
        }
        if (client.currentScreen != null || client.player.isUsingItem()) {
            return;
        }

        HitResult hit = client.crosshairTarget;
        if (!(hit instanceof EntityHitResult entityHit)) {
            return;
        }

        Entity target = entityHit.getEntity();
        if (!isValidTarget(client.player, target)) {
            return;
        }

        // Legit reach check (~3.05 blocks)
        if (client.player.squaredDistanceTo(target) > 3.05 * 3.05) {
            return;
        }

        // Wait for attack cooldown to be nearly full
        if (client.player.getAttackCooldownProgress(0.5f) < 0.93f) {
            return;
        }

        long now = System.currentTimeMillis();
        if (now < nextAttackAtMs) {
            return;
        }

        client.interactionManager.attackEntity(client.player, target);
        client.player.swingHand(Hand.MAIN_HAND);

        // Humanized randomized delay between hits
        nextAttackAtMs = now + ThreadLocalRandom.current().nextLong(55L, 130L);
    }

    private static boolean isValidTarget(PlayerEntity self, Entity target) {
        if (target == self || !target.isAlive() || target.isRemoved()) {
            return false;
        }
        if (!(target instanceof LivingEntity living) || living.deathTime > 0) {
            return false;
        }
        if (target instanceof PlayerEntity other) {
            if (other.isCreative() || other.isSpectator()) {
                return false;
            }
        }
        return true;
    }
}
