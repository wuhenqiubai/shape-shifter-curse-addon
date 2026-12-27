package net.jackcooper.shapeShifterCurseAddon.spell.spells;

import net.jackcooper.shapeShifterCurseAddon.anomaly.AnomalyEffects;
import net.jackcooper.shapeShifterCurseAddon.spell.Spell;
import net.jackcooper.shapeShifterCurseAddon.spell.SpellRarity;
import net.jackcooper.shapeShifterCurseAddon.spell.pocket.PocketSpaceManager;
import net.jackcooper.shapeShifterCurseAddon.spell.pocket.PocketSpaceStorage;
import net.jackcooper.shapeShifterCurseAddon.util.ItemNbt;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class PocketSpaceSpell extends Spell {
	public PocketSpaceSpell() {
		super(Identifier.of("ssc_addon", "pocket_space"), SpellRarity.WHITE);
	}

	@Override
	public boolean canCast(ServerPlayerEntity caster) {
		return PocketSpaceManager.canEnter(caster);
	}

	@Override
    public Text getCastFailureMessage(ServerPlayerEntity caster) {
        if (AnomalyEffects.teleportBlocked(caster))
            return Text.translatable("message.ssc_addon.anomaly.teleport_blocked");
        return Text.translatable("message.ssc_addon.pocket_space.unavailable");
	}

	@Override
	public boolean prepareScroll(ServerPlayerEntity caster, ItemStack scroll) {
		if (!canCast(caster) || PocketSpaceStorage.bind(caster.getServer(), scroll) == null) {
			PocketSpaceManager.message(caster, "unavailable");
			return false;
		}
		// readyToRelease 在通道建立的同一 tick 首次调用，未能起手的卷轴无需占用建房票。
		return true;
	}

	@Override
	public void cast(ServerPlayerEntity caster, float power, boolean solo) {}

	@Override
	public boolean readyToRelease(ServerPlayerEntity caster, ItemStack scroll) {
		return PocketSpaceManager.prepareRoom(caster, ItemNbt.get(scroll).getUuid(PocketSpaceStorage.SCROLL_ID));
	}

	@Override
	public boolean canContinueCasting(ServerPlayerEntity caster, ItemStack scroll) {
		return canCast(caster) && PocketSpaceStorage.findRoom(caster.getServer(),
				ItemNbt.get(scroll).getUuid(PocketSpaceStorage.SCROLL_ID)) != null;
	}

	@Override
	public void cast(ServerPlayerEntity caster, float power, boolean solo, int level, ItemStack scroll) {
		PocketSpaceManager.enterNow(caster, ItemNbt.get(scroll).getUuid(PocketSpaceStorage.SCROLL_ID));
	}

	@Override
	public void onChannelEnded(ServerPlayerEntity caster, boolean interrupted) {
		// 正常释放先结束通道再执行 cast，传送完成后才可撤掉传送台票。
		if (interrupted) PocketSpaceManager.endPreparation(caster);
	}

}
