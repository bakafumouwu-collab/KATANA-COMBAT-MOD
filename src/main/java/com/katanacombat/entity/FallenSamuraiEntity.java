package com.katanacombat.entity;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animatable.manager.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * Падший самурай. Каждый удар имеет замах: урон наносится позже начала анимации,
 * поэтому от него можно отойти. Ниже половины здоровья бьёт быстрее.
 */
public class FallenSamuraiEntity extends Monster implements GeoEntity {
    private static final String PREFIX = "animation.fallen_samurai.";
    private static final RawAnimation IDLE = loop("idle");
    private static final RawAnimation WALK = loop("walk");
    private static final RawAnimation RUN = loop("run");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final ServerBossEvent bossBar = new ServerBossEvent(
            Component.translatable("entity.katana_combat.fallen_samurai"),
            BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);

    private int windup;
    private float pendingDamage;
    private int combo;
    private boolean secondPhase;

    public FallenSamuraiEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 100;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 200.0)
                .add(Attributes.ATTACK_DAMAGE, 9.0)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.ARMOR, 8.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0F));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        if (windup > 0) return false;
        int step = combo++ % 3;
        boolean heavy = step == 2;
        windup = heavy ? 14 : 8;
        if (secondPhase) windup -= 2;
        pendingDamage = (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * (heavy ? 1.6F : 1.0F);
        action(heavy ? "heavy_attack" : step == 0 ? "attack_1" : "attack_2");
        return true;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        bossBar.setProgress(getHealth() / getMaxHealth());
        if (tickCount == 5) action("intro");

        if (!secondPhase && getHealth() < getMaxHealth() / 2) {
            secondPhase = true;
            action("phase_transition");
            getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.34);
            playSound(SoundEvents.WITHER_AMBIENT, 1.0F, 0.7F);
        }

        if (windup > 0 && --windup == 0) {
            LivingEntity target = getTarget();
            if (target != null && distanceToSqr(target) <= 12.0 && hasLineOfSight(target)) {
                target.hurtServer(level, damageSources().mobAttack(this), pendingDamage);
            }
            playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.8F);
        }
    }

    /** Четверть ударов в ближнем бою самурай блокирует, и сразу готов контратаковать. */
    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.getDirectEntity() instanceof Player && random.nextFloat() < 0.25F) {
            action("parry");
            playSound(SoundEvents.SHIELD_BLOCK.value(), 1.0F, 1.0F);
            windup = 0;
            return super.hurtServer(level, source, amount * 0.2F);
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!level().isClientSide()) {
            windup = 0;
            action("death");
            bossBar.removeAllPlayers();
        }
    }

    /** Даём доиграть анимацию смерти (1,8 секунды). */
    @Override
    protected void tickDeath() {
        if (++deathTime >= 36 && !level().isClientSide()) {
            level().broadcastEntityEvent(this, (byte) 60);
            remove(Entity.RemovalReason.KILLED);
        }
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        bossBar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bossBar.removePlayer(player);
    }

    private void action(String name) {
        triggerAnim("action", name);
    }

    private static RawAnimation loop(String name) {
        return RawAnimation.begin().thenLoop(PREFIX + name);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<FallenSamuraiEntity>("movement", 4,
                test -> test.setAndContinue(!test.isMoving() ? IDLE : isAggressive() ? RUN : WALK)));

        AnimationController<FallenSamuraiEntity> actions =
                new AnimationController<FallenSamuraiEntity>("action", 2, test -> PlayState.STOP);
        for (String name : new String[] {"attack_1", "attack_2", "heavy_attack", "parry", "intro", "phase_transition"}) {
            actions.triggerableAnim(name, RawAnimation.begin().thenPlay(PREFIX + name));
        }
        actions.triggerableAnim("death", RawAnimation.begin().thenPlayAndHold(PREFIX + "death"));
        controllers.add(actions);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
