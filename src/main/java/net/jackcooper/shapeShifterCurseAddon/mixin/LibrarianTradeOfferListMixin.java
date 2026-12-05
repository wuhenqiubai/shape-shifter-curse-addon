package net.jackcooper.shapeShifterCurseAddon.mixin;

import net.jackcooper.shapeShifterCurseAddon.spell.MerchantSpellTrades;
import net.minecraft.util.math.random.Random;
import net.minecraft.village.TradeOfferList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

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

}
