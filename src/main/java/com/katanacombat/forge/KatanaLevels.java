package com.katanacombat.forge;

import com.katanacombat.ModComponents;
import com.katanacombat.item.KatanaType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/** Прибавки уровней I–IV поверх характеристик катаны из KatanaType. */
public final class KatanaLevels {
    public static final int MAX = 4;
    private static final double[] BONUS = {0.0, 1.0, 2.0, 3.5};
    private static final int[] DURABILITY = {250, 400, 600, 900};
    private static final float[] SPECIAL = {8.0F, 8.0F, 10.0F, 12.0F};
    private static final int[] COOLDOWN = {100, 100, 100, 80};

    public static int level(ItemStack stack) {
        return Math.max(1, Math.min(MAX, stack.getOrDefault(ModComponents.LEVEL, 1)));
    }

    public static double damage(KatanaType type, int level) { return type.damage + BONUS[level - 1]; }
    public static int durability(int level) { return DURABILITY[level - 1]; }
    public static float specialDamage(int level) { return SPECIAL[level - 1]; }
    public static int cooldown(int level) { return COOLDOWN[level - 1]; }

    /** Меняет тот же самый предмет: зачарования, имя и износ сохраняются. */
    public static void apply(ItemStack stack, KatanaType type, int level) {
        stack.set(ModComponents.LEVEL, level);
        stack.set(DataComponents.MAX_DAMAGE, durability(level));
        // у игрока базовый урон 1 и скорость 4, модификаторы прибавляются к ним
        stack.set(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID,
                        damage(type, level) - 1.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID,
                        type.speed - 4.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build());
    }

    private KatanaLevels() {}
}
