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
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoRenderer;

@Mixin(value = GeoRenderer.class, remap = false)
public interface FrozenGeoMixin {
    // Unfrozen root and child draws keep GeckoLib's original virtual call on this recursive hot path.
    @WrapWithCondition(method = {"actuallyRender", "renderChildBones"}, at = @At(value = "INVOKE",
        target = "Lsoftware/bernie/geckolib/renderer/GeoRenderer;renderRecursively"), require = 2)
    private boolean ssca$drawLiveBone(GeoRenderer instance, MatrixStack poseStack, GeoAnimatable animatable, GeoBone bone, RenderLayer renderType, VertexConsumerProvider bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, int colour) {
        if (!FrozenAnimationState.hasActivePose()) return true;
        FrozenAnimationState.renderBone(bone, matrices, () -> renderer.renderRecursively(matrices, animatable, bone,
            layer, consumers, buffer, rerender, delta, light, overlay, r, g, b, a));
        return false;
    }
}
