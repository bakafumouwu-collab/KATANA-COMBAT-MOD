package com.katanacombat.entity;

import com.katanacombat.ModEntities;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

/** Босс «после игры»: появляется только в мире, где уже убит Эндер-дракон. */
public final class FallenSamuraiSpawner {
    private static final int CHECK_TICKS = 1200;
    private static final float CHANCE = 0.1F;

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % CHECK_TICKS == 0 && dragonDefeated(server)) trySpawn(server.overworld());
        });
    }

    private static boolean dragonDefeated(MinecraftServer server) {
        ServerLevel end = server.getLevel(Level.END);
        return end != null && end.getDragonFight() != null && end.getDragonFight().hasPreviouslyKilledDragon();
    }

    private static void trySpawn(ServerLevel level) {
        if (level.getDifficulty() == Difficulty.PEACEFUL || !level.isDarkOutside()) return;
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator() || player.isCreative() || !level.canSeeSky(player.blockPosition())
                    || level.random.nextFloat() >= CHANCE) continue;
            if (!level.getEntitiesOfClass(FallenSamuraiEntity.class,
                    player.getBoundingBox().inflate(128)).isEmpty()) continue;

            double angle = level.random.nextDouble() * Math.PI * 2;
            BlockPos column = player.blockPosition().offset(
                    (int) (Math.cos(angle) * 20), 0, (int) (Math.sin(angle) * 20));
            if (!level.isLoaded(column)) continue;
            BlockPos pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column);
            if (!level.getFluidState(pos.below()).isEmpty()) continue;
            if (ModEntities.FALLEN_SAMURAI.spawn(level, pos, EntitySpawnReason.EVENT) != null) {
                player.displayClientMessage(Component.translatable("message.katana_combat.fallen_appears"), false);
            }
        }
    }

    private FallenSamuraiSpawner() {}
}
