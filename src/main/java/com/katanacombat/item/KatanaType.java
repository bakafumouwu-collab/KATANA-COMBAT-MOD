package com.katanacombat.item;

import com.katanacombat.forge.ForgeTier;
import net.minecraft.world.item.Rarity;

/** Характеристики шести основных катан (уровень I). Черновой баланс. */
public enum KatanaType {
    SAMURAI("samurai_katana", ForgeTier.BASIC, Rarity.COMMON, 6.0, 1.8, 0xF5F8FF),
    DEMONIC("demonic_katana", ForgeTier.DEMONIC, Rarity.EPIC, 7.5, 1.7, 0xEB2832),
    FROST("frost_katana", ForgeTier.FROST, Rarity.EPIC, 7.0, 1.8, 0xAAE6FF),
    THUNDER("thunder_katana", ForgeTier.ADVANCED, Rarity.EPIC, 6.5, 2.1, 0xB478FF),
    DIVINE("divine_katana", ForgeTier.ADVANCED, Rarity.EPIC, 8.0, 1.7, 0xFFE896),
    CYBER("cyber_katana", ForgeTier.ADVANCED, Rarity.EPIC, 7.0, 2.0, 0x50E1FF),
    /** Только добыча с Падшего самурая, не куётся. */
    FALLEN("fallen_katana", ForgeTier.ADVANCED, Rarity.EPIC, 9.0, 1.8, 0xFF3C3C);

    public final String id;
    /** Кузница, где катану создают. */
    public final ForgeTier forge;
    public final Rarity rarity;
    public final double damage;
    public final double speed;
    public final int color;

    KatanaType(String id, ForgeTier forge, Rarity rarity, double damage, double speed, int color) {
        this.id = id;
        this.forge = forge;
        this.rarity = rarity;
        this.damage = damage;
        this.speed = speed;
        this.color = color;
    }
}
