package net.jackcooper.shapeShifterCurseAddon.client.model;

import net.jackcooper.shapeShifterCurseAddon.entity.SoulLanternEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

public final class SoulLanternModel extends GeoModel<SoulLanternEntity> {
    private static final Identifier MODEL = Identifier.of("ssc_addon", "geo/soul_lantern.geo.json");
    private static final Identifier TEXTURE = Identifier.of("ssc_addon", "textures/entity/soul_lantern.png");
    private static final Identifier ANIMATION = Identifier.of("ssc_addon", "animations/soul_lantern.animation.json");

    @Override public Identifier getModelResource(SoulLanternEntity lamp) { return MODEL; }
    @Override public Identifier getTextureResource(SoulLanternEntity lamp) { return TEXTURE; }
    @Override public Identifier getAnimationResource(SoulLanternEntity lamp) { return ANIMATION; }
}
