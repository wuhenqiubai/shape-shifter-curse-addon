package net.jackcooper.shapeShifterCurseAddon.mixin.render;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.jackcooper.shapeShifterCurseAddon.client.renderer.AllaySkinColor;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(AbstractClientPlayerEntity.class)
public abstract class AllaySkinColorMixin {
    @WrapMethod(method = "getSkinTextures")
    private SkinTextures ssca$colorExposedSkin(Operation<SkinTextures> original) {
        SkinTextures base = original.call();
        Identifier tinted = AllaySkinColor.texture((AbstractClientPlayerEntity) (Object) this, base.texture());
        if (tinted == base.texture()) return base;
        return new SkinTextures(tinted, base.textureUrl(), base.capeTexture(), base.elytraTexture(),
                base.model(), base.secure());
    }
}
