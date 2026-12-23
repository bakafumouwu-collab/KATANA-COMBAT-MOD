package com.katanacombat.forge;

import com.katanacombat.item.KatanaType;

public enum ForgeTier {
    BASIC("basic_forge", 2),
    DEMONIC("demonic_forge", 4),
    FROST("frost_forge", 4),
    ADVANCED("advanced_forge", 4);

    public final String id;
    /** До какого уровня кузница улучшает катаны. */
    public final int maxLevel;

    ForgeTier(String id, int maxLevel) {
        this.id = id;
        this.maxLevel = maxLevel;
    }

    /** Технологическая улучшает любую катану, остальные — только те, что создают сами. */
    public boolean canUpgrade(KatanaType type) {
        return this == ADVANCED || type.forge == this;
    }
}
