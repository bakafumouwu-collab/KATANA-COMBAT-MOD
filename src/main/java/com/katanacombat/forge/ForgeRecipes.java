package com.katanacombat.forge;

import com.katanacombat.ModItems;
import com.katanacombat.item.KatanaType;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Все рецепты кузницы в одном месте — здесь меняется баланс. */
public final class ForgeRecipes {
    public record Cost(Item item, int count) {}
    public record Recipe(Item result, List<Cost> costs) {}

    /** Создание. Индекс в списке = номер кнопки в меню. */
    public static List<Recipe> crafting(ForgeTier tier) {
        return switch (tier) {
            case BASIC -> List.of(
                    katana(KatanaType.SAMURAI, cost(Items.IRON_INGOT, 2), cost(Items.BAMBOO, 2),
                            cost(Items.LEATHER, 1), cost(Items.STICK, 1)),
                    // временный источник, пока нет кузнецов и структур
                    new Recipe(ModItems.TEMPERED_STEEL, List.of(cost(Items.IRON_INGOT, 2), cost(Items.COAL, 1))));
            case DEMONIC -> List.of(katana(KatanaType.DEMONIC, cost(Items.NETHERITE_INGOT, 2),
                    cost(Items.BLAZE_POWDER, 3), cost(Items.ECHO_SHARD, 1), samurai()));
            case FROST -> List.of(katana(KatanaType.FROST, cost(Items.DIAMOND, 2),
                    cost(Items.BLUE_ICE, 3), cost(Items.SNOWBALL, 2), samurai()));
            case ADVANCED -> List.of(
                    katana(KatanaType.THUNDER, cost(Items.DIAMOND, 2), cost(Items.COPPER_INGOT, 2),
                            cost(vanilla("lightning_rod"), 1), cost(Items.AMETHYST_SHARD, 1)),
                    katana(KatanaType.DIVINE, cost(Items.NETHERITE_INGOT, 3), cost(Items.GOLD_BLOCK, 2),
                            cost(Items.NETHER_STAR, 1), cost(Items.DIAMOND_BLOCK, 1)),
                    katana(KatanaType.CYBER, cost(Items.NETHERITE_INGOT, 2), cost(Items.REDSTONE, 3),
                            cost(Items.AMETHYST_SHARD, 2), cost(Items.COMPARATOR, 1), cost(Items.IRON_BLOCK, 1)));
        };
    }

    /** Стоимость перехода с уровня level на следующий: сталь плюс материал темы катаны. */
    public static List<Cost> upgrade(KatanaType type, int level) {
        if (level < 1 || level >= KatanaLevels.MAX) return List.of();
        Cost steel = cost(ModItems.TEMPERED_STEEL, 2 * level);
        if (type == KatanaType.SAMURAI) {
            return switch (level) {
                case 1 -> List.of(steel);
                case 2 -> List.of(steel, cost(Items.DIAMOND, 1));
                default -> List.of(steel, cost(Items.NETHERITE_INGOT, 1));
            };
        }
        Item theme = switch (type) {
            case DEMONIC -> Items.BLAZE_POWDER;
            case FROST -> Items.BLUE_ICE;
            case THUNDER -> Items.COPPER_INGOT;
            case DIVINE -> Items.GOLD_INGOT;
            case CYBER -> Items.REDSTONE;
            case FALLEN -> Items.NETHERITE_SCRAP;
            case SAMURAI -> throw new IllegalStateException();
        };
        return List.of(steel, cost(theme, 1 << level));
    }

    /**
     * Какую самурайскую катану пустить на переплавку: самую низкоуровневую и без зачарований,
     * чтобы не уничтожить прокачанную. Возвращает пустой стек, если катаны нет.
     */
    public static ItemStack sacrifice(Inventory inventory) {
        ItemStack best = ItemStack.EMPTY;
        int bestScore = Integer.MAX_VALUE;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.is(ModItems.KATANAS.get(KatanaType.SAMURAI))) continue;
            int score = KatanaLevels.level(stack) * 2 + (stack.isEnchanted() ? 1 : 0);
            if (score < bestScore) {
                best = stack;
                bestScore = score;
            }
        }
        return best;
    }

    private static Cost cost(Item item, int count) {
        return new Cost(item, count);
    }

    private static Cost samurai() {
        return cost(ModItems.KATANAS.get(KatanaType.SAMURAI), 1);
    }

    private static Recipe katana(KatanaType type, Cost... costs) {
        return new Recipe(ModItems.KATANAS.get(type), List.of(costs));
    }

    private static Item vanilla(String name) {
        return BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace(name));
    }

    public static int count(Inventory inventory, Item item) {
        int total = 0;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.is(item)) total += stack.getCount();
        }
        return total;
    }

    public static boolean canAfford(Player player, List<Cost> costs) {
        return player.getAbilities().instabuild
                || costs.stream().allMatch(c -> count(player.getInventory(), c.item()) >= c.count());
    }

    /** Вызывать только после canAfford и только на сервере. */
    public static void consume(Player player, List<Cost> costs) {
        if (player.getAbilities().instabuild) return;
        Inventory inventory = player.getInventory();
        for (Cost cost : costs) {
            if (cost.item() == ModItems.KATANAS.get(KatanaType.SAMURAI)) {
                sacrifice(inventory).shrink(1);
                continue;
            }
            int left = cost.count();
            for (int i = 0; i < inventory.getContainerSize() && left > 0; i++) {
                ItemStack stack = inventory.getItem(i);
                if (!stack.is(cost.item())) continue;
                int taken = Math.min(left, stack.getCount());
                stack.shrink(taken);
                left -= taken;
            }
        }
        inventory.setChanged();
    }

    private ForgeRecipes() {}
}
