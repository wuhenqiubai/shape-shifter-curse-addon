package net.jackcooper.shapeShifterCurseAddon.mixin.client;

import net.jackcooper.shapeShifterCurseAddon.client.BoughAnimation;
import net.jackcooper.shapeShifterCurseAddon.client.OrcafisBabyAnimation;
import net.jackcooper.shapeShifterCurseAddon.client.model.BoughGeometry;
import net.jackcooper.shapeShifterCurseAddon.client.renderer.SandBody;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.onixary.shapeShifterCurseFabric.render.form_render.FormRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoObjectRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;

/**
 * 1.21 的 GeckoLib {@link GeoRenderer} 是接口，Mixin 不支持在接口上注入，
 * 改为在实现类 {@link GeoObjectRenderer} 的递归入口记录当前骨骼/层，
 * 由 {@code FormCubeMixin} 在实际绘制方块时跳过树妖空贴图占位层。
 */
@Mixin(value = GeoObjectRenderer.class, remap = false)
public abstract class BoughEmptyLayerMixin {
    @Inject(method = "renderRecursively", at = @At("HEAD"))
    private void ssca$selectBone(MatrixStack poseStack, GeoAnimatable animatable, GeoBone bone,
                                 RenderLayer layer, VertexConsumerProvider bufferSource, VertexConsumer buffer,
                                 boolean isReRender, float partialTick, int packedLight, int packedOverlay,
                                 int colour, CallbackInfo ci) {
        GeoRenderer<?> renderer = (GeoRenderer<?>) (Object) this;
        SandBody.selectBone(renderer, bone);
        // SSC 用这个亮度做全亮通道，此时树妖的空贴图占位层不需要提交方块。
        SandBody.hideCubes(packedLight == Integer.MAX_VALUE - 1
                && renderer instanceof FormRenderer form
                && (form.realModel.AnimationSystem instanceof BoughAnimation
                    || form.realModel.AnimationSystem instanceof OrcafisBabyAnimation)
                && BoughGeometry.INSTANCE.isEmptyLayer(layer));
    }
}
