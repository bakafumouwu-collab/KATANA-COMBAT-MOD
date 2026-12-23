package com.katanacombat.client;

import com.katanacombat.forge.ForgeMenu;
import com.katanacombat.forge.ForgeRecipes;
import com.katanacombat.forge.ForgeTier;
import com.katanacombat.forge.KatanaLevels;
import com.katanacombat.item.KatanaItem;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** Три вкладки: создание, улучшение, характеристики. Рисуется без собственных текстур. */
public class ForgeScreen extends AbstractContainerScreen<ForgeMenu> {
    private static final String[] TABS = {"craft", "upgrade", "stats"};
    private int tab;
    private int selected;
    private Button action;
    private ForgeTier shownTier;

    public ForgeScreen(ForgeMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 230;
        this.imageHeight = 200;
    }

    @Override
    protected void init() {
        super.init();
        shownTier = menu.tier();
        for (int i = 0; i < TABS.length; i++) {
            int index = i;
            Button button = Button.builder(Component.translatable("gui.katana_combat.tab." + TABS[i]),
                    b -> { tab = index; rebuildWidgets(); })
                    .bounds(leftPos + 8 + i * 72, topPos + 20, 70, 18).build();
            button.active = tab != i;
            addRenderableWidget(button);
        }
        if (tab == 0) {
            var recipes = ForgeRecipes.crafting(menu.tier());
            for (int i = 0; i < recipes.size(); i++) {
                int index = i;
                addRenderableWidget(Button.builder(new ItemStack(recipes.get(i).result()).getHoverName(),
                        b -> { selected = index; })
                        .bounds(leftPos + 8, topPos + 46 + i * 22, 100, 18).build());
            }
        }
        action = null;
        if (tab != 2) {
            action = Button.builder(Component.translatable("gui.katana_combat." + TABS[tab] + ".button"), b -> {
                int id = tab == 0 ? selected : ForgeMenu.UPGRADE_BUTTON;
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
            }).bounds(leftPos + 65, topPos + 174, 100, 20).build();
            action.active = false;
            addRenderableWidget(action);
        }
    }

    @Override
    protected void containerTick() {
        // тип кузницы приходит с сервера чуть позже открытия экрана
        if (shownTier != menu.tier()) rebuildWidgets();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        switch (tab) {
            case 0 -> renderCraft(graphics);
            case 1 -> renderUpgrade(graphics);
            default -> renderStats(graphics);
        }
    }

    private void renderCraft(GuiGraphics g) {
        var recipes = ForgeRecipes.crafting(menu.tier());
        boolean valid = selected < recipes.size();
        if (action != null) {
            action.active = valid && ForgeRecipes.canAfford(minecraft.player, recipes.get(selected).costs());
        }
        if (!valid) {
            text(g, Component.translatable("gui.katana_combat.later"), 8, 50);
            return;
        }
        var recipe = recipes.get(selected);
        ItemStack result = new ItemStack(recipe.result());
        g.renderItem(result, leftPos + 118, topPos + 46);
        text(g, result.getHoverName(), 138, 50);
        int y = costs(g, recipe.costs(), 118, 68);
        if (recipe.result() instanceof KatanaItem katana) {
            text(g, stat("damage", number(katana.type.damage)), 118, y + 2);
            text(g, stat("speed", number(katana.type.speed)), 118, y + 13);
        }
    }

    private void renderUpgrade(GuiGraphics g) {
        ItemStack stack = minecraft.player.getMainHandItem();
        if (action != null) action.active = false;
        if (!(stack.getItem() instanceof KatanaItem katana) || !menu.tier().canUpgrade(katana.type)) {
            text(g, Component.translatable("gui.katana_combat.hold"), 8, 50);
            return;
        }
        int level = KatanaLevels.level(stack);
        g.renderItem(stack, leftPos + 8, topPos + 46);
        text(g, stack.getHoverName(), 30, 50);
        if (level >= menu.tier().maxLevel) {
            text(g, Component.translatable("gui.katana_combat.max"), 8, 72);
            return;
        }
        text(g, stat("level", level + " -> " + (level + 1)), 8, 70);
        text(g, stat("damage", number(KatanaLevels.damage(katana.type, level)) + " -> " + number(KatanaLevels.damage(katana.type, level + 1))), 8, 82);
        text(g, stat("durability", KatanaLevels.durability(level) + " -> " + KatanaLevels.durability(level + 1)), 8, 94);
        var costs = ForgeRecipes.upgrade(katana.type, level);
        costs(g, costs, 8, 110);
        if (action != null) action.active = ForgeRecipes.canAfford(minecraft.player, costs);
    }

    private void renderStats(GuiGraphics g) {
        ItemStack stack = minecraft.player.getMainHandItem();
        if (!(stack.getItem() instanceof KatanaItem katana)) {
            text(g, Component.translatable("gui.katana_combat.hold"), 8, 50);
            return;
        }
        int level = KatanaLevels.level(stack);
        g.renderItem(stack, leftPos + 8, topPos + 46);
        text(g, stack.getHoverName(), 30, 50);
        text(g, stat("level", String.valueOf(level)), 8, 70);
        text(g, stat("damage", number(KatanaLevels.damage(katana.type, level))), 8, 82);
        text(g, stat("speed", number(katana.type.speed)), 8, 94);
        text(g, stat("durability", (KatanaLevels.durability(level) - stack.getDamageValue())
                + " / " + KatanaLevels.durability(level)), 8, 106);
        text(g, stat("special", number(KatanaLevels.specialDamage(level))), 8, 118);
        text(g, stat("cooldown", number(KatanaLevels.cooldown(level) / 20.0)), 8, 130);
    }

    /** Список материалов: есть / нужно. Возвращает Y под списком. */
    private int costs(GuiGraphics g, List<ForgeRecipes.Cost> costs, int x, int y) {
        for (var cost : costs) {
            int have = ForgeRecipes.count(minecraft.player.getInventory(), cost.item());
            g.renderItem(new ItemStack(cost.item()), leftPos + x, topPos + y - 4);
            g.drawString(font, have + " / " + cost.count(), leftPos + x + 20, topPos + y,
                    have >= cost.count() ? 0xFF7CDB6A : 0xFFE0655A);
            y += 18;
        }
        return y;
    }

    private Component stat(String key, String value) {
        return Component.translatable("gui.katana_combat.stat." + key, value);
    }

    private static String number(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }

    private void text(GuiGraphics g, Component component, int x, int y) {
        g.drawString(font, component, leftPos + x, topPos + y, 0xFFE8E8E8);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.fill(leftPos - 1, topPos - 1, leftPos + imageWidth + 1, topPos + imageHeight + 1, 0xFF8A2A30);
        g.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xF0181619);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, 8, 7, 0xFFFFFFFF);
    }
}
