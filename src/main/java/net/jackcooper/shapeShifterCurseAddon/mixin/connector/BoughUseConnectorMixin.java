package net.jackcooper.shapeShifterCurseAddon.mixin.connector;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.jackcooper.shapeShifterCurseAddon.ability.*;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Hand;
import net.minecraft.util.UseAction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Connector/Mojmap 版：注解用 Mojmap 名称，方法体仍按 Yarn 写（Connector 会重映射类常量）。
@Pseudo
@SuppressWarnings({"MixinAnnotationTarget", "UnresolvedMixinReference", "InvalidInjectorMethodSignature"})
@Mixin(targets = "net.minecraft.world.entity.LivingEntity", remap = false)
abstract class BoughUseConnectorMixin {
    @Unique private int ssca$chargePhase;

    @Inject(method = "startUsingItem", at = @At("HEAD"), cancellable = true)
    private void ssca$begin(Hand hand, CallbackInfo ci) {
        if (!((Object)this instanceof PlayerEntity player) || player.isUsingItem()) return;
        ssca$chargePhase = 0;
        ItemStack stack = player.getStackInHand(hand);
        if ((stack.contains(DataComponentTypes.FOOD) || stack.getUseAction() == UseAction.EAT) && BoughWoodFood.appliesTo(player)
                && ((BoughEatingStack)(Object)stack).ssca$eatingTicks() == 0) ci.cancel();
    }

    @ModifyExpressionValue(method = "onSyncedDataUpdated", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;getItemInHand(Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack ssca$observerEating(ItemStack stack) {
        ssca$chargePhase = 0;
        if ((Object)this instanceof PlayerEntity player && !stack.isEmpty() && BoughWoodFood.appliesTo(player)
                && stack.getUseAction() == UseAction.NONE && BoughWoodFood.value(player.getWorld(), stack) > 0)
            ((BoughEatingStack)(Object)stack).ssca$setEatingTicks(stack.isIn(ItemTags.LOGS) ? 48 : 32);
        return stack;
    }

    @Inject(method = "updatingUsingItem", at = @At("HEAD"))
    private void ssca$refreshStack(CallbackInfo ci) {
        LivingEntity self = (LivingEntity)(Object)this;
        ItemStack active = self.getActiveItem();
        int ticks = ((BoughEatingStack)(Object)active).ssca$eatingTicks();
        if (ticks == 0 || !self.isUsingItem()) return;
        ItemStack current = self.getStackInHand(self.getActiveHand());
        if (current != active && ItemStack.areItemsEqual(current, active)) {
            ((BoughEatingStack)(Object)current).ssca$setEatingTicks(ticks);
            ((BoughEatingStack)(Object)active).ssca$setEatingTicks(0);
        }
    }

    // Remote players stop using items through tracked flags, bypassing clearActiveItem().
    @Inject(method = "onSyncedDataUpdated", at = @At(value = "FIELD",
            target = "Lnet/minecraft/world/item/ItemStack;EMPTY:Lnet/minecraft/world/item/ItemStack;"))
    private void ssca$observerStopped(CallbackInfo ci) {
        LivingEntity self = (LivingEntity)(Object)this;
        ((BoughEatingStack)(Object)self.getActiveItem()).ssca$setEatingTicks(0);
    }

    @Inject(method = "stopUsingItem", at = @At("HEAD"))
    private void ssca$clear(CallbackInfo ci) {
        LivingEntity self = (LivingEntity)(Object)this;
        ((BoughEatingStack)(Object)self.getActiveItem()).ssca$setEatingTicks(0);
    }

    @Inject(method = "updateUsingItem", at = @At("HEAD"), cancellable = true)
    private void ssca$charge(ItemStack stack, CallbackInfo ci) {
        // Five effective charge ticks for six real ticks. The same clock drives vanilla
        // release, Quick Charge, loading sounds and the client's pull animation.
        UseAction action = stack.getUseAction();
        if ((action == UseAction.BOW || action == UseAction.CROSSBOW || action == UseAction.SPEAR)
                && BoughWeapons.penalized((LivingEntity)(Object)this, stack)) {
            if (ssca$chargePhase++ % 6 == 0) ci.cancel();
        }
    }

    @ModifyVariable(method = "hurt", at = @At("HEAD"), argsOnly = true)
	private float ssca$shotDamage(float damage, DamageSource source, @Share("boughShot") LocalRef<BoughAttunement.Impact> impact) {
        if (source.isIn(DamageTypeTags.IS_FIRE) && (Object)this instanceof PlayerEntity player && BoughStance.isBough(player))
            damage *= 1.5f;
		if (!(source.getSource() instanceof BoughWeapons.Shot shot)) return damage;
		damage *= shot.ssca$weaponHandling().damageFactor;
		if (damage <= 0) return damage;
		var counter = BoughAttunement.projectile(source, (LivingEntity) (Object) this);
		if (counter == null) return damage;
		impact.set(counter);
		return damage + counter.bonus();
	}

	@ModifyReturnValue(method = "hurt", at = @At("RETURN"))
	private boolean ssca$confirmShot(boolean landed, @Share("boughShot") LocalRef<BoughAttunement.Impact> impact) {
		if (landed && impact.get() != null) impact.get().confirm((LivingEntity) (Object) this);
		return landed;
    }
}
