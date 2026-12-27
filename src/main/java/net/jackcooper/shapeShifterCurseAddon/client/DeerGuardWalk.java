package net.jackcooper.shapeShifterCurseAddon.client;

import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranim.animation.PlayerAnimResources;
import com.zigythebird.playeranim.api.PlayerAnimationFactory;
import com.zigythebird.playeranimcore.animation.Animation;
import com.zigythebird.playeranimcore.animation.AnimationData;
import com.zigythebird.playeranimcore.animation.RawAnimation;
import com.zigythebird.playeranimcore.animation.layered.IAnimation;
import com.zigythebird.playeranimcore.bones.PlayerAnimBone;
import com.zigythebird.playeranimcore.enums.PlayState;
import net.jackcooper.shapeShifterCurseAddon.util.FormIdentifiers;
import net.jackcooper.shapeShifterCurseAddon.util.FormUtils;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.IPlayerAnimController;

/** Blend SSC's own walk into the planted limbs of its antler guard. */
final class DeerGuardWalk implements IAnimation {
    private static final Identifier BLOCK = Identifier.of("shape-shifter-curse", "antler_block");
    private static final Identifier WALK = Identifier.of("shape-shifter-curse", "sika_deer_3_walk");
    private final AbstractClientPlayerEntity player;
    private final PlayerAnimationController walk;
    private float weight;
    private float heightOffset;
    private boolean eligible;

    private DeerGuardWalk(AbstractClientPlayerEntity player) {
        this.player = player;
        this.walk = new PlayerAnimationController(player, (controller, state, setter) -> {
            if (!eligible) return PlayState.STOP;
            Animation clip = PlayerAnimResources.getAnimation(WALK);
            return clip == null ? PlayState.STOP
                    : setter.setAnimation(RawAnimation.begin().thenLoop(clip));
        });
        this.walk.registerBones();
    }

    static void register() {
        // SSC's form layer is priority 1. Leave higher-priority actions free to override the walk.
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(null, 2, DeerGuardWalk::new);
    }

    @Override
    public boolean isActive() {
        return weight > 0;
    }

    private void updateEligibility(float delta) {
        weight = 0;
        eligible = false;
        if (!(player instanceof IPlayerAnimController controller)
                || !BLOCK.equals(controller.shape_shifter_curse$getPowerAnimationID())
                || !player.isAlive() || !player.isOnGround() || player.hasVehicle()
                || player.isSleeping() || player.isSwimming()) return;
        var form = FormUtils.getCurrentFormId(player);
        if (!FormIdentifiers.SIKA_DEER.equals(form) && !FormIdentifiers.UPGRADE_SIKA_DEER.equals(form)
                && !FormIdentifiers.CROWNWOOD.equals(form)) return;
        float speed = player.limbAnimator.getSpeed(delta);
        if (speed <= .01f || PlayerAnimResources.getAnimation(WALK) == null) return;
        eligible = true;
        weight = MathHelper.clamp((speed - .01f) * 3.2f, 0f, .68f);
    }

    @Override
    public void tick(AnimationData state) {
        updateEligibility(state.getPartialTick());
        if (eligible) walk.tick(state);
        else walk.stop();
    }

    @Override
    public void setupAnim(AnimationData state) {
        if (eligible) walk.setupAnim(state);
    }

    @Override
    public PlayerAnimBone get3DTransform(PlayerAnimBone base) {
        if (weight <= 0) return base;
        String part = base.getName();
        if (part.equals("body")) {
            // The body track is in blocks. Limb pivots are in pixels below that root.
            PlayerAnimBone sample = walk.get3DTransform(new PlayerAnimBone(part));
            heightOffset = (base.positionY - sample.positionY) * 16;
            return base;
        }
        boolean upper;
        switch (part) {
            case "leftLeg", "rightLeg", "leftArm", "rightArm" -> upper = true;
            case "LeftForeArm", "RightForeArm", "LeftCalf", "RightCalf", "LeftArch", "RightArch" -> upper = false;
            default -> { return base; }
        }
        PlayerAnimBone sample = walk.get3DTransform(new PlayerAnimBone(part));
        base.rotX = MathHelper.lerp(weight, base.rotX, sample.rotX);
        if (upper) {
            base.positionY = MathHelper.lerp(weight, base.positionY, sample.positionY + heightOffset);
            base.positionZ = MathHelper.lerp(weight, base.positionZ, sample.positionZ);
        }
        return base;
    }
}
