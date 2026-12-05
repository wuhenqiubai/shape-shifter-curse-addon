package net.jackcooper.shapeShifterCurseAddon.mixin;

import net.jackcooper.shapeShifterCurseAddon.spell.MerchantSpellTrades;
import net.minecraft.entity.passive.MerchantEntity;
import net.minecraft.nbt.NbtCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 1.21 起 TradeOfferList 走 CODEC，滚动标记改由商人实体 NBT 持久化。 */
@Mixin(MerchantEntity.class)
public abstract class MerchantEntityOffersNbtMixin {
	@Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
	private void sscAddon$writeLibrarianRoll(NbtCompound nbt, CallbackInfo ci) {
		MerchantEntity self = (MerchantEntity) (Object) this;
		if (self.getOffers() instanceof MerchantSpellTrades.LibrarianOffers offers
				&& offers.sscAddon$librarianScrollsRolled()) {
			nbt.putBoolean("ssc_addon:LibrarianScrollsRolled", true);
		}
	}

	@Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
	private void sscAddon$readLibrarianRoll(NbtCompound nbt, CallbackInfo ci) {
		MerchantEntity self = (MerchantEntity) (Object) this;
		if (self.getOffers() instanceof MerchantSpellTrades.LibrarianOffers offers) {
			offers.sscAddon$setLibrarianScrollsRolled(nbt.getBoolean("ssc_addon:LibrarianScrollsRolled"));
		}
	}
}
