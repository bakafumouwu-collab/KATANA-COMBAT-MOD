package com.katanacombat.network;

import com.katanacombat.KatanaEffects;
import com.katanacombat.ModComponents;
import com.katanacombat.forge.KatanaLevels;
import com.katanacombat.item.KatanaItem;
import com.katanacombat.item.KatanaType;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoItem;

/** Вся серверная логика катаны: клиенту не доверяем, всё проверяется здесь. */
public final class KatanaActions {
    private static final int SHEATHE_TICKS = 10;

    private record Pending(ItemStack stack, int ticksLeft) {}

    private static final Map<UUID, Pending> SHEATHING = new HashMap<>();
    private static final Map<UUID, Long> LAST_SLASH = new HashMap<>();

    public static void register() {
        PayloadTypeRegistry.playC2S().register(KatanaActionPayload.TYPE, KatanaActionPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(KatanaActionPayload.TYPE,
                (payload, context) -> handle(context.player(), payload.action()));
        ServerTickEvents.END_SERVER_TICK.register(server -> SHEATHING.entrySet().removeIf(entry -> {
            Pending p = entry.getValue();
            if (p.ticksLeft() > 1) {
                entry.setValue(new Pending(p.stack(), p.ticksLeft() - 1));
                return false;
            }
            p.stack().remove(ModComponents.DRAWN);
            return true;
        }));
    }

    private static void handle(ServerPlayer player, int action) {
        ItemStack stack = player.getMainHandItem();
        if (player.isSpectator() || !(stack.getItem() instanceof KatanaItem katana)) return;
        ServerLevel level = (ServerLevel) player.level();
        boolean drawn = stack.has(ModComponents.DRAWN);

        switch (action) {
            case KatanaActionPayload.TOGGLE -> {
                if (SHEATHING.containsKey(player.getUUID())) return;
                if (drawn) {
                    play(katana, player, level, stack, "sheathe");
                    SHEATHING.put(player.getUUID(), new Pending(stack, SHEATHE_TICKS));
                } else {
                    stack.set(ModComponents.DRAWN, true);
                    play(katana, player, level, stack, "draw");
                }
            }
            case KatanaActionPayload.SLASH -> {
                if (!drawn || SHEATHING.containsKey(player.getUUID())) return;
                long now = level.getGameTime();
                if (now - LAST_SLASH.getOrDefault(player.getUUID(), -100L) < 5) return;
                LAST_SLASH.put(player.getUUID(), now);
                play(katana, player, level, stack, "slash");
                KatanaEffects.slash(level, player, katana.type, 2.0, 3 + 4 * KatanaLevels.level(stack));
            }
            case KatanaActionPayload.SPECIAL -> {
                if (!drawn || SHEATHING.containsKey(player.getUUID())) return;
                if (player.getCooldowns().isOnCooldown(stack)) return;
                int rank = KatanaLevels.level(stack);
                player.getCooldowns().addCooldown(stack, KatanaLevels.cooldown(rank));
                player.swing(InteractionHand.MAIN_HAND, true);
                play(katana, player, level, stack, "slash");
                KatanaEffects.slash(level, player, katana.type, 3.0, 11 + 4 * rank);
                special(level, player, katana.type, rank);
                if (katana.type == KatanaType.FALLEN) {   // особая атака катаны Падшего: рывок вперёд
                    Vec3 dash = player.getLookAngle().multiply(1.2, 0.0, 1.2);
                    player.push(dash.x, 0.15, dash.z);
                    player.hurtMarked = true;
                }
            }
            default -> {}
        }
    }

    /** Специальная атака: широкий взмах по всем целям перед игроком. */
    private static void special(ServerLevel level, ServerPlayer player, KatanaType type, int rank) {
        Vec3 look = player.getLookAngle();
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(3.5), e -> e != player && e.isAlive()
                        && !player.isAlliedTo(e) && player.hasLineOfSight(e))) {
            Vec3 to = target.position().subtract(player.position()).normalize();
            if (look.dot(to) > 0.4) {
                if (target.hurtServer(level, level.damageSources().playerAttack(player), KatanaLevels.specialDamage(rank))) {
                    KatanaEffects.onSpecialHit(player, type, target, rank);
                }
            }
        }
    }

    private static void play(KatanaItem katana, ServerPlayer player, ServerLevel level,
                             ItemStack stack, String animation) {
        katana.triggerAnim(player, GeoItem.getOrAssignId(stack, level), KatanaItem.CONTROLLER, animation);
    }

    private KatanaActions() {}
}
