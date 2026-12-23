package com.katanacombat;

import com.katanacombat.entity.FallenSamuraiEntity;
import com.katanacombat.entity.FallenSamuraiSpawner;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

public final class ModEntities {
    private static final ResourceKey<EntityType<?>> FALLEN_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, KatanaCombat.id("fallen_samurai"));

    public static final EntityType<FallenSamuraiEntity> FALLEN_SAMURAI = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, FALLEN_KEY,
            EntityType.Builder.of(FallenSamuraiEntity::new, MobCategory.MONSTER)
                    .sized(0.7F, 2.3F)
                    .clientTrackingRange(10)
                    .build(FALLEN_KEY));

    public static void register() {
        FabricDefaultAttributeRegistry.register(FALLEN_SAMURAI, FallenSamuraiEntity.createAttributes());

        ResourceKey<Item> eggKey = ResourceKey.create(Registries.ITEM, KatanaCombat.id("fallen_samurai_spawn_egg"));
        Item egg = Registry.register(BuiltInRegistries.ITEM, eggKey,
                new SpawnEggItem(new Item.Properties().setId(eggKey).spawnEgg(FALLEN_SAMURAI)));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.SPAWN_EGGS).register(entries -> entries.accept(egg));

        FallenSamuraiSpawner.register();
    }

    private ModEntities() {}
}
