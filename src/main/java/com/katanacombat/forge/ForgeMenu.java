package com.katanacombat.forge;

import com.katanacombat.ModForges;
import com.katanacombat.ModItems;
import com.katanacombat.item.KatanaType;
import com.katanacombat.item.KatanaItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Меню без видимых слотов: материалы берутся из инвентаря, улучшается катана в основной руке.
 * Кнопки идут через стандартный ванильный пакет, всё проверяется на сервере.
 */
public class ForgeMenu extends AbstractContainerMenu {
    public static final int UPGRADE_BUTTON = 100;

    private final ContainerLevelAccess access;
    private final DataSlot tier = DataSlot.standalone();

    /** Клиентская сторона: тип кузницы придёт через DataSlot. */
    public ForgeMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, ForgeTier.BASIC, ContainerLevelAccess.NULL);
    }

    public ForgeMenu(int containerId, Inventory inventory, ForgeTier forge, ContainerLevelAccess access) {
        super(ModForges.MENU, containerId);
        this.access = access;
        this.tier.set(forge.ordinal());
        addDataSlot(this.tier);
        // слоты за пределами экрана: нужны только чтобы сервер синхронизировал инвентарь, пока меню открыто
        for (int i = 0; i <= Inventory.SLOT_OFFHAND; i++) {
            addSlot(new Slot(inventory, i, -10000, -10000));
        }
    }

    public ForgeTier tier() {
        return ForgeTier.values()[tier.get()];
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (!stillValid(player)) return false;
        if (id == UPGRADE_BUTTON) return upgrade(player);

        var recipes = ForgeRecipes.crafting(tier());
        if (id < 0 || id >= recipes.size()) return false;
        var recipe = recipes.get(id);
        if (!ForgeRecipes.canAfford(player, recipe.costs())) return false;
        ItemStack result = new ItemStack(recipe.result());
        // зачарования самурайской катаны переходят на новую
        if (recipe.costs().stream().anyMatch(c -> c.item() == ModItems.KATANAS.get(KatanaType.SAMURAI))) {
            ItemStack old = ForgeRecipes.sacrifice(player.getInventory());
            if (!old.isEmpty() && !player.getAbilities().instabuild) {
                result.set(DataComponents.ENCHANTMENTS, old.getEnchantments());
            }
        }
        ForgeRecipes.consume(player, recipe.costs());
        if (!player.getInventory().add(result)) player.drop(result, false);
        sound(player);
        return true;
    }

    private boolean upgrade(Player player) {
        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof KatanaItem katana) || !tier().canUpgrade(katana.type)) return false;
        int level = KatanaLevels.level(stack);
        if (level >= tier().maxLevel) return false;
        var costs = ForgeRecipes.upgrade(katana.type, level);
        if (!ForgeRecipes.canAfford(player, costs)) return false;
        ForgeRecipes.consume(player, costs);
        KatanaLevels.apply(stack, katana.type, level + 1);
        sound(player);
        return true;
    }

    private void sound(Player player) {
        access.execute((world, pos) ->
                world.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.8F, 1.1F));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return access.evaluate((world, pos) ->
                world.getBlockState(pos).getBlock() instanceof KatanaForgeBlock
                        && player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0, true);
    }
}
