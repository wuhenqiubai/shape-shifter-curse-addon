package net.jackcooper.shapeShifterCurseAddon.mixin.player;

import net.jackcooper.shapeShifterCurseAddon.ability.fruit.GrudgeVines;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.jackcooper.shapeShifterCurseAddon.SscAddon;
import net.jackcooper.shapeShifterCurseAddon.ability.MancianimaAggroTracker;
import net.jackcooper.shapeShifterCurseAddon.ability.NpcCombatEnhancements;
import net.jackcooper.shapeShifterCurseAddon.compat.MoistureTickSnapshot;
import net.jackcooper.shapeShifterCurseAddon.story.MoonScarStoryManager;
import net.jackcooper.shapeShifterCurseAddon.story.TideSpiritStoryManager;
import net.jackcooper.shapeShifterCurseAddon.util.FormIdentifiers;
import net.jackcooper.shapeShifterCurseAddon.util.FormUtils;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.raid.RaiderEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.UUID;
import net.jackcooper.shapeShifterCurseAddon.event.StorySleepTimeGuardHandler;

@Mixin(PlayerEntity.class)
public abstract class SscPlayerMixin implements MoistureTickSnapshot {
    @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
    private void ssca$vineAttack(Entity victim, CallbackInfo ci) {
        if (GrudgeVines.bound((PlayerEntity) (Object) this)) ci.cancel();
    }


    @Unique private long ssca$moistureEpoch = Long.MIN_VALUE;
    @Unique private int ssca$moistureBefore = Integer.MIN_VALUE;

    @Override public int ssca$moistureBefore(long epoch) {
        return ssca$moistureEpoch == epoch ? ssca$moistureBefore : Integer.MIN_VALUE;
    }

    @Override public void ssca$moistureBefore(long epoch, int air) {
        ssca$moistureEpoch = epoch;
        ssca$moistureBefore = air;
    }

	/** 只拦截 SSC 对玩家的无参强制唤醒。玩家主动起床和剧情结束走带参数的入口。 */
	@Inject(method = "wakeUp()V", at = @At("HEAD"), cancellable = true)
	private void ssc_addon$keepStorySleeping(CallbackInfo ci) {
		if ((Object) this instanceof ServerPlayerEntity player
				&& StorySleepTimeGuardHandler.isStorySleeping(player.getUuid())) ci.cancel();
	}

	@ModifyVariable(method = "attack", at = @At(value = "STORE", ordinal = 0), ordinal = 2)
	private boolean forceCrit(boolean isCritical) {
		if (((PlayerEntity) (Object) this).hasStatusEffect(SscAddon.entry(SscAddon.GUARANTEED_CRIT))) {
			return true;
		}
		return isCritical;
	}

	/**
	 * 契灵基础攻击设定（用 @WrapOperation 兼容 SSC 主包同位置的 @Redirect）：
	 * - 无法攻击劫掠阵营生物
	 * - 空手：固定 1 颗心（2.0F），无视护甲（indirectMagic 伤害源）
	 * - 持武器：总伤害 -20%（暴击通过 base*0.8*1.5 = base*1.2 自动 -20%）
	 * - 主动攻击 mob → 激怒该 mob（之后 mob 才能将契灵设为目标）
	 */
	@WrapOperation(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;damage(Lnet/minecraft/entity/damage/DamageSource;F)Z"))
	private boolean ssc_addon$mancianimaAttackScale(Entity target, DamageSource source, float amount, Operation<Boolean> original) {
		PlayerEntity self = (PlayerEntity) (Object) this;
		if (!FormUtils.isForm(self, FormIdentifiers.FAMILIAR_FOX_MANCIANIMA)) {
			return original.call(target, source, amount);
		}
		// 无法攻击劫掠阵营生物
		if (target instanceof RaiderEntity) {
			if (!self.getWorld().isClient()) {
				self.playSound(SoundEvents.BLOCK_FIRE_EXTINGUISH, 0.5f, 0.8f);
			}
			return false;
		}
		boolean bareHand = self.getMainHandStack().isEmpty();
		boolean result;
		if (bareHand) {
			DamageSource bypassSrc = self.getDamageSources().indirectMagic(self, self);
            result = original.call(target, bypassSrc, NpcCombatEnhancements.fixedDamage(self, target, 2.0F));
		} else {
			result = original.call(target, source, amount * 0.8F);
		}
		// 激怒被攻击的 mob（仅在伤害命中时记录；坚守者/铁傀儡 本就主动攻击，仍记录无副作用）
		if (result && target instanceof MobEntity mob && !self.getWorld().isClient()) {
			MancianimaAggroTracker.provoke(mob.getUuid(), self.getUuid());
		}
		return result;
	}

	@Inject(method = "dropInventory", at = @At("HEAD"))
	private void ssc_addon$dropPotionBagItems(CallbackInfo ci) {
		PlayerEntity player = (PlayerEntity) (Object) this;

		// Check if keepInventory is enabled
		boolean keepInventory = player.getWorld().getGameRules().getBoolean(GameRules.KEEP_INVENTORY);

		// If keepInventory is enabled, don't drop anything
		if (keepInventory) {
			return;
		}

		// Find potion bag in inventory
		ItemStack potionBag = ItemStack.EMPTY;
		for (int i = 0; i < player.getInventory().size(); i++) {
			ItemStack stack = player.getInventory().getStack(i);
			if (stack.isOf(SscAddon.POTION_BAG)) {
				potionBag = stack;
				break;
			}
		}

		// Drop all items from the potion bag
		if (!potionBag.isEmpty() && potionBag.contains(DataComponentTypes.CUSTOM_DATA)) {
			NbtComponent nbt = potionBag.get(DataComponentTypes.CUSTOM_DATA);
			if (nbt != null && nbt.getNbt().contains("Items", 9)) {
				NbtList list = nbt.getNbt().getList("Items", 10);
				for (int i = 0; i < list.size(); ++i) {
					NbtCompound itemTag = list.getCompound(i);
					ItemStack stack = ItemStack.fromNbtOrEmpty(player.getWorld().getRegistryManager(), itemTag);
					if (!stack.isEmpty()) {
						player.dropItem(stack, true, false);
					}
				}
				// Clear the potion bag's items
				NbtComponent.set(DataComponentTypes.CUSTOM_DATA, potionBag, n -> n.remove("Items"));
			}
		}
	}
}