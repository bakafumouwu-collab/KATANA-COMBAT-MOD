package com.katanacombat;

import com.katanacombat.item.KatanaType;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Короткие эффекты: цветная дуга плюс немного тематических частиц. */
public final class KatanaEffects {
    public static void slash(ServerLevel level, ServerPlayer player, KatanaType type, double radius, int points) {
        ParticleOptions accent = switch (type) {
            case SAMURAI, DIVINE -> ParticleTypes.END_ROD;
            case DEMONIC, FALLEN -> ParticleTypes.SMOKE;
            case FROST -> ParticleTypes.SNOWFLAKE;
            case THUNDER, CYBER -> ParticleTypes.ELECTRIC_SPARK;
        };
        DustParticleOptions trail = new DustParticleOptions(type.color, 0.8F);
        DustParticleOptions second = new DustParticleOptions(0xA050FF, 0.8F); // фиолетовый у Cyber
        Vec3 look = player.getLookAngle();
        double yaw = Math.atan2(look.z, look.x);
        for (int i = 0; i < points; i++) {
            double t = (double) i / (points - 1);
            double a = yaw + Math.toRadians(-60 + 120 * t);
            double x = player.getX() + Math.cos(a) * radius;
            double y = player.getEyeY() - 0.2 - 0.5 * t;
            double z = player.getZ() + Math.sin(a) * radius;
            level.sendParticles(type == KatanaType.CYBER && i % 2 == 1 ? second : trail,
                    x, y, z, 2, 0.04, 0.04, 0.04, 0.0);
            if (i % 3 == 1) level.sendParticles(accent, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.6F, 1.4F);
    }

    /** Дополнительный эффект специальной атаки по цели. */
    public static void onSpecialHit(ServerPlayer player, KatanaType type, LivingEntity target, int rank) {
        switch (type) {
            case FROST -> target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40 + 10 * rank, 1), player);
            case DEMONIC -> target.igniteForSeconds(2.0F + rank);
            default -> {}
        }
    }

    private KatanaEffects() {}
}
