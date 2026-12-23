package com.katanacombat.item;

import com.katanacombat.client.KatanaRenderer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.world.item.Item;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animatable.manager.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.util.GeckoLibUtil;

public class KatanaItem extends Item implements GeoItem {
    public static final String CONTROLLER = "main";
    /** Задаётся клиентом: бежит ли локальный игрок. На сервере всегда false. */
    public static BooleanSupplier localSprinting = () -> false;

    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.katana.idle");
    private static final RawAnimation RUN = RawAnimation.begin().thenLoop("animation.katana.run");
    private static final RawAnimation DRAW = RawAnimation.begin().thenPlay("animation.katana.draw");
    private static final RawAnimation SHEATHE = RawAnimation.begin().thenPlayAndHold("animation.katana.sheathe");
    private static final RawAnimation SLASH = RawAnimation.begin().thenPlay("animation.katana.slash");

    public final KatanaType type;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public KatanaItem(KatanaType type, Properties properties) {
        super(properties);
        this.type = type;
        SingletonGeoAnimatable.registerSyncedAnimatable(this);
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoRenderProvider() {
            private KatanaRenderer renderer;

            @Override
            public GeoItemRenderer<?> getGeoItemRenderer() {
                if (renderer == null) renderer = new KatanaRenderer(type);
                return renderer;
            }
        });
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<KatanaItem>(CONTROLLER, 2,
                test -> test.setAndContinue(localSprinting.getAsBoolean() ? RUN : IDLE))
                .triggerableAnim("draw", DRAW)
                .triggerableAnim("sheathe", SHEATHE)
                .triggerableAnim("slash", SLASH));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
