package net.jackcooper.shapeShifterCurseAddon.mixin.client;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.jackcooper.shapeShifterCurseAddon.client.FrozenAnimationState;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import software.bernie.geckolib.animatable.GeoAnimatable;
import org.spongepowered.asm.mixin.injection.Desc;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoRenderer;

@Mixin(value = GeoRenderer.class, remap = false)
public interface FrozenGeoMixin {
    // 冻结根骨/子骨走本模组的静态姿态绘制，其余保持 GeckoLib 原始递归调用。
    @WrapWithCondition(method = {"actuallyRender", "renderChildBones"}, at = @At(value = "INVOKE", remap = true,
        target = "Lsoftware/bernie/geckolib/renderer/GeoRenderer;renderRecursively(Lnet/minecraft/client/util/math/MatrixStack;Lsoftware/bernie/geckolib/animatable/GeoAnimatable;Lsoftware/bernie/geckolib/cache/object/GeoBone;Lnet/minecraft/client/render/RenderLayer;Lnet/minecraft/client/render/VertexConsumerProvider;Lnet/minecraft/client/render/VertexConsumer;ZFIII)V"), require = 0)
    private boolean ssca$drawLiveBone(GeoRenderer instance, MatrixStack matrices, GeoAnimatable animatable, GeoBone bone,
                                      RenderLayer layer, VertexConsumerProvider consumers, VertexConsumer buffer, boolean rerender,
                                      float delta, int light, int overlay, int colour) {
        if (!FrozenAnimationState.hasActivePose()) return true;
        FrozenAnimationState.renderBone(bone, matrices, () -> instance.renderRecursively(matrices, animatable, bone,
            layer, consumers, buffer, rerender, delta, light, overlay, colour));
        return false;
    }
}
