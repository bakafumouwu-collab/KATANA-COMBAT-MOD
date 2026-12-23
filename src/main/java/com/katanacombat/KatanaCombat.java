package com.katanacombat;

import com.katanacombat.network.KatanaActions;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class KatanaCombat implements ModInitializer {
    public static final String MOD_ID = "katana_combat";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ModComponents.register();
        ModItems.register();
        ModForges.register();
        ModEntities.register();
        ModAttachments.register();
        SheathTracker.register();
        KatanaActions.register();
        LOGGER.info("Katana Combat initialized.");
    }
}
