package net.jackcooper.shapeShifterCurseAddon.mixin.entity;

import net.jackcooper.shapeShifterCurseAddon.forms.OrcafisBabyForm;
import net.jackcooper.shapeShifterCurseAddon.util.FormUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityPassengersSetS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
abstract class PlayerMountMixin {
    // Vanilla sends passenger changes to trackers. A player does not track their own entity.
    @Inject(method = {"addPassenger", "removePassenger"}, at = @At("RETURN"))
    private void ssca$syncRider(Entity passenger, CallbackInfo ci) {
        if ((Object)this instanceof ServerPlayerEntity mount && passenger instanceof PlayerEntity
                && (OrcafisBabyForm.is(mount) || FormUtils.isAdultDeer(FormUtils.getCurrentFormId(mount)))) {
            mount.networkHandler.sendPacket(new EntityPassengersSetS2CPacket(mount));
        }
    }

    @Inject(method = "getPassengerAttachmentPos(Lnet/minecraft/entity/Entity;Lnet/minecraft/entity/EntityDimensions;F)Lnet/minecraft/util/math/Vec3d;",
            at = @At("HEAD"), cancellable = true)
    private void ssca$backSeat(Entity passenger, EntityDimensions dimensions, float scaleFactor,
                               CallbackInfoReturnable<Vec3d> cir) {
        if ((Object)this instanceof PlayerEntity mount && passenger instanceof PlayerEntity
                && OrcafisBabyForm.is(mount)) {
            cir.setReturnValue(new Vec3d(0.0, 1.13 * scaleFactor, 0.0));
        }
    }
}
