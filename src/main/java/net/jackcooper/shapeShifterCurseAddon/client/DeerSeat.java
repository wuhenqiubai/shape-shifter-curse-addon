package net.jackcooper.shapeShifterCurseAddon.client;

import com.zigythebird.playeranim.animation.PlayerAnimationData;
import com.zigythebird.playeranim.api.PlayerAnimationAccess;
import com.zigythebird.playeranimcore.bones.PlayerAnimBone;
import com.zigythebird.playeranimcore.math.Vec3f;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;
import virtuoel.pehkui.util.ScaleUtils;

/** Follow the permanent sika deer's animated back, independent of which player renders first. */
public final class DeerSeat {
    private DeerSeat() {}

    public static Vec3d riderOffset(PlayerEntity rider, AbstractClientPlayerEntity deer, float delta) {
        RiderPose pose = RiderPose.forRider(rider);
        // Distance behind the shoulders in torso pixels. Leave space for the deer's antlers.
        float back = switch (pose) {
            case BOUGH -> 8.4f;
            case BAT, PAWS, OCELOT, AXOLOTL -> 10.5f;
            case WOLF, SPIDER -> 11.5f;
            case DEER, SHEEP, COCOON -> 12.5f;
            default -> 9f;
        };
        // A narrow, nearly level back supports the hips rather than the lower legs.
        float height = switch (pose) {
            case BIPED, BOUGH -> .65f;
            case BAT -> .04f;
            case COCOON -> .11f;
            case AXOLOTL -> .43f;
            case ALLAY -> .48f;
            case OCELOT -> .21f;
            default -> pose.height;
        };
        Vector3f point = backPoint(deer, delta, back);
        // The seated Bough torso is 0.52 blocks behind its render origin. Center it between the leg roots.
        float forward = pose == RiderPose.BOUGH ? -.52f : pose.forward;
        point.z -= forward * ScaleUtils.getModelWidthScale(rider, delta);
        point.y -= height * ScaleUtils.getModelHeightScale(rider, delta);
        float yaw = MathHelper.lerpAngleDegrees(delta, deer.prevBodyYaw, deer.bodyYaw);
        point.rotateY(-yaw * MathHelper.RADIANS_PER_DEGREE);
        return deer.getLerpedPos(delta).subtract(rider.getLerpedPos(delta)).add(point.x, point.y, point.z);
    }

    private static Vector3f backPoint(AbstractClientPlayerEntity deer, float delta, float back) {
        // PAL 2 的渲染变换集中由 PlayerAnimManager 提供，按当前帧状态采样一次即可。
        var manager = PlayerAnimationAccess.getPlayerAnimManager(deer);
        manager.setupAnim(new PlayerAnimationData(deer, 0f, delta));
        PlayerAnimBone body = manager.get3DTransform(new PlayerAnimBone("body"));
        PlayerAnimBone torsoBone = manager.get3DTransform(new PlayerAnimBone("torso"));
        Vec3f root = body.getPositionVector();
        Vec3f rotation = body.getRotationVector();
        Vec3f pivot = torsoBone.getPositionVector();
        Vec3f torso = torsoBone.getRotationVector();
        // All four deer cancel vanilla player scaling. SSC maps torso to bipedBody, with the back at Z=-3.
        float pixel = 1f / 16;
        float width = ScaleUtils.getModelWidthScale(deer, delta);
        // PlayerAnimator rotates the whole player around Y=0.7 after the model-space torso transform.
        return new Vector3f(0, -back, -3)
                .rotateX(torso.x()).rotateY(torso.y()).rotateZ(torso.z())
                .add(pivot.x(), -pivot.y(), -pivot.z()).mul(-pixel, pixel, -pixel)
                .add(0, 1.501f - .7f, 0)
                .rotateX(rotation.x()).rotateY(rotation.y()).rotateZ(rotation.z())
                .add(root.x(), root.y() + .7f, root.z())
                .mul(-width, ScaleUtils.getModelHeightScale(deer, delta), -width);
    }
}
