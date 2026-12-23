package com.katanacombat.client;

import com.katanacombat.KatanaCombat;
import com.katanacombat.item.KatanaItem;
import com.katanacombat.item.KatanaType;
import software.bernie.geckolib.model.DefaultedItemGeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;

/** Модель, текстура и анимации берутся по имени катаны из стандартных папок GeckoLib. */
public class KatanaRenderer extends GeoItemRenderer<KatanaItem> {
    public KatanaRenderer(KatanaType type) {
        super(new DefaultedItemGeoModel<>(KatanaCombat.id(type.id)));
    }
}
