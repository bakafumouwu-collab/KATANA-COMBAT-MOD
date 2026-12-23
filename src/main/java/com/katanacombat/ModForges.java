package com.katanacombat;

import com.katanacombat.forge.ForgeMenu;
import com.katanacombat.forge.ForgeTier;
import com.katanacombat.forge.KatanaForgeBlock;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class ModForges {
    public static final MenuType<ForgeMenu> MENU = Registry.register(BuiltInRegistries.MENU,
            KatanaCombat.id("forge"), new MenuType<>(ForgeMenu::new, FeatureFlags.VANILLA_SET));

    public static void register() {
        for (ForgeTier tier : ForgeTier.values()) {
            ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, KatanaCombat.id(tier.id));
            Block block = Registry.register(BuiltInRegistries.BLOCK, blockKey, new KatanaForgeBlock(tier,
                    BlockBehaviour.Properties.of().setId(blockKey).strength(4.0F, 6.0F)
                            .requiresCorrectToolForDrops().sound(SoundType.ANVIL).noOcclusion()));
            ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, KatanaCombat.id(tier.id));
            Item item = Registry.register(BuiltInRegistries.ITEM, itemKey,
                    new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()));
            ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
                    .register(entries -> entries.accept(item));
        }
    }

    private ModForges() {}
}
