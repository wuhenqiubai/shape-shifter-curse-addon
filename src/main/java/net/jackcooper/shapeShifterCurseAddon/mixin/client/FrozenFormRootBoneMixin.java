package net.jackcooper.shapeShifterCurseAddon.mixin.client;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.jackcooper.shapeShifterCurseAddon.client.FrozenAnimationState;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.onixary.shapeShifterCurseFabric.render.form_render.FormAnimatable;
import net.onixary.shapeShifterCurseFabric.render.form_render.FormRenderFeature;
import net.onixary.shapeShifterCurseFabric.render.form_render.FormRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.cache.object.GeoBone;

/**
 * SSC draws its selected player-form roots directly, outside GeoRenderer.actuallyRender.
 */
@Mixin(value = FormRenderFeature.class, remap = false)
public abstract class FrozenFormRootBoneMixin {
    // Class literals follow both Loom and Connector remapping for SSC's overloaded method.
    @Desc(id = "rootBone", owner = FormRenderFeature.class, value = "renderGeoBone",
        args = {FormRenderer.class, GeoBone.class, MatrixStack.class, FormAnimatable.class,
            VertexConsumerProvider.class, RenderLayer.class, VertexConsumer.class,
            int.class, float.class, float.class, float.class, float.class})
    @WrapWithCondition(method = "@Desc(rootBone)", at = @At(value = "INVOKE",
        target = "Lnet/onixary/shapeShifterCurseFabric/render/form_render/FormRenderer;renderRecursively(Lnet/minecraft/client/util/math/MatrixStack;Lsoftware/bernie/geckolib/animatable/GeoAnimatable;Lsoftware/bernie/geckolib/cache/object/GeoBone;Lnet/minecraft/client/render/RenderLayer;Lnet/minecraft/client/render/VertexConsumerProvider;Lnet/minecraft/client/render/VertexConsumer;ZFIII)V"), require = 1)
    private static boolean ssca$drawLiveRoot(FormRenderer instance, MatrixStack matrixStack, GeoAnimatable geoAnimatable,
                                             GeoBone geoBone, RenderLayer renderLayer, VertexConsumerProvider vertexConsumerProvider,
                                             VertexConsumer vertexConsumer, boolean rerender, float delta, int light, int overlay, int color) {
        if (!FrozenAnimationState.hasActivePose()) return true;
        FrozenAnimationState.renderBone(geoBone, matrixStack, () -> instance.renderRecursively(matrixStack, (FormAnimatable) geoAnimatable,
            geoBone, renderLayer, vertexConsumerProvider, vertexConsumer, rerender, delta, light, overlay, color));
        return false;
    }
}
