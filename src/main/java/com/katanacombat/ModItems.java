package com.katanacombat;

import com.katanacombat.item.KatanaItem;
import com.katanacombat.item.KatanaType;
import java.util.EnumMap;
import java.util.Map;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

public final class ModItems {
    public static final Map<KatanaType, KatanaItem> KATANAS = new EnumMap<>(KatanaType.class);

    static {
        for (KatanaType type : KatanaType.values()) KATANAS.put(type, registerKatana(type));
    }

    public static final Item TEMPERED_STEEL = registerMaterial("tempered_steel");

    private static Item registerMaterial(String name) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, KatanaCombat.id(name));
        return Registry.register(BuiltInRegistries.ITEM, key, new Item(new Item.Properties().setId(key)));
    }

    private static KatanaItem registerKatana(KatanaType type) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, KatanaCombat.id(type.id));
        Item.Properties properties = new Item.Properties()
                .setId(key)
                .sword(ToolMaterial.IRON, (float) (type.damage - 3.0), (float) (type.speed - 4.0))
                .durability(250)
                .rarity(type.rarity);
        return Registry.register(BuiltInRegistries.ITEM, key, new KatanaItem(type, properties));
    }

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT)
                .register(entries -> KATANAS.values().forEach(entries::accept));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS)
                .register(entries -> entries.accept(TEMPERED_STEEL));
    }

    private ModItems() {}
}
