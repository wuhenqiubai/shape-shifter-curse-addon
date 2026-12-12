package net.jackcooper.shapeShifterCurseAddon.mixin.connector;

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
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.cache.object.GeoBone;

// Connector 版：SSC 类被 Connector 重映射成 Mojmap，@Desc 不参与 patch 导致找不到目标；
// 这里用 Mojmap 描述符字符串，只在 Connector 运行期由插件动态加载。
@SuppressWarnings({"MixinAnnotationTarget", "UnresolvedMixinReference"})
@Mixin(value = FormRenderFeature.class, remap = false)
public abstract class FrozenFormRootBoneConnectorMixin {
    @WrapWithCondition(method = "renderGeoBone(Lnet/onixary/shapeShifterCurseFabric/render/form_render/FormRenderer;Lsoftware/bernie/geckolib/cache/object/GeoBone;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/onixary/shapeShifterCurseFabric/render/form_render/FormAnimatable;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/renderer/RenderType;Lcom/mojang/blaze3d/vertex/VertexConsumer;IFFFF)V",
        at = @At(value = "INVOKE",
            target = "Lnet/onixary/shapeShifterCurseFabric/render/form_render/FormRenderer;renderRecursively(Lcom/mojang/blaze3d/vertex/PoseStack;Lsoftware/bernie/geckolib/animatable/GeoAnimatable;Lsoftware/bernie/geckolib/cache/object/GeoBone;Lnet/minecraft/client/renderer/RenderType;Lnet/minecraft/client/renderer/MultiBufferSource;Lcom/mojang/blaze3d/vertex/VertexConsumer;ZFIII)V"))
    private static boolean ssca$drawLiveRoot(FormRenderer instance, MatrixStack matrixStack, GeoAnimatable geoAnimatable,
                                             GeoBone geoBone, RenderLayer renderLayer, VertexConsumerProvider vertexConsumerProvider,
                                             VertexConsumer vertexConsumer, boolean rerender, float delta, int light, int overlay, int color) {
        if (!FrozenAnimationState.hasActivePose()) return true;
        FrozenAnimationState.renderBone(geoBone, matrixStack, () -> instance.renderRecursively(matrixStack, (FormAnimatable) geoAnimatable,
            geoBone, renderLayer, vertexConsumerProvider, vertexConsumer, rerender, delta, light, overlay, color));
        return false;
    }
}
