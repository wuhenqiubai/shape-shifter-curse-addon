package net.jackcooper.shapeShifterCurseAddon.mixin;

import net.jackcooper.shapeShifterCurseAddon.spell.MerchantSpellTrades;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.random.Random;
import net.minecraft.village.TradeOfferList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TradeOfferList.class)
public abstract class LibrarianTradeOfferListMixin implements MerchantSpellTrades.LibrarianOffers {
	@Unique private static final String SSC_ADDON_ROLLED = "ssc_addon:LibrarianScrollsRolled";
	@Unique private boolean sscAddon$librarianScrollsRolled;

	@Override
	public void sscAddon$rollLibrarianScrolls(Random random) {
		if (sscAddon$librarianScrollsRolled) return;
		sscAddon$librarianScrollsRolled = true;
		MerchantSpellTrades.addLibrarianOffers((TradeOfferList) (Object) this, random);
	}

	@Override
	public boolean sscAddon$librarianScrollsRolled() {
		return sscAddon$librarianScrollsRolled;
	}

	@Override
	public void sscAddon$setLibrarianScrollsRolled(boolean rolled) {
		sscAddon$librarianScrollsRolled = rolled;
	}

	// 1.21 起 TradeOfferList 用 CODEC 序列化、不再有 toNbt；持久化改由 MerchantEntityOffersNbtMixin 负责。
	@Inject(method = "<init>(Lnet/minecraft/nbt/NbtCompound;)V", at = @At("RETURN"))
	private void sscAddon$readLibrarianRoll(NbtCompound nbt, CallbackInfo ci) {
		sscAddon$librarianScrollsRolled = nbt.getBoolean(SSC_ADDON_ROLLED);
	}
}
