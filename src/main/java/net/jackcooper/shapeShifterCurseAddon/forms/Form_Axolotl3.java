package net.jackcooper.shapeShifterCurseAddon.forms;
import net.jackcooper.shapeShifterCurseAddon.util.FormIdMigration;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.Pair;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AbstractAnimStateController;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimStateEnum;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimSystem;
import net.onixary.shapeShifterCurseFabric.player_form.NormalForm;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class Form_Axolotl3 extends NormalForm {
    @Override
    public Pair<Identifier, Identifier> getFormLayer() {
        return FormIdMigration.originLayer(getFormID());
    }

	private static final AxolotlAnimations ANIMATIONS = new AxolotlAnimations();
	public static final AbstractAnimStateController SWIM_CONTROLLER = ANIMATIONS.swim;
	public static final AbstractAnimStateController IDLE_CONTROLLER = ANIMATIONS.idle;
	public static final AbstractAnimStateController WALK_CONTROLLER = ANIMATIONS.walk;
	public static final AbstractAnimStateController SPRINT_CONTROLLER = ANIMATIONS.sprint;
	public static final AbstractAnimStateController JUMP_CONTROLLER = ANIMATIONS.jump;
	public static final AbstractAnimStateController FALL_CONTROLLER = ANIMATIONS.fall;
	public static final AbstractAnimStateController ATTACK_CONTROLLER = ANIMATIONS.attack;
	public static final AbstractAnimStateController MINING_CONTROLLER = ANIMATIONS.mining;
	public static final AbstractAnimStateController SLEEP_CONTROLLER = ANIMATIONS.sleep;
	public static final AbstractAnimStateController FLYING_CONTROLLER = ANIMATIONS.flying;
	public static final AbstractAnimStateController CRAWL_CONTROLLER = ANIMATIONS.crawl;

	public Form_Axolotl3(Identifier formID) {
		super(formID);
	}

	public void Anim_registerAnims() {
		ANIMATIONS.registerLegacyAnimations();
	}

	@Override
	public @Nullable AbstractAnimStateController getAnimStateController(PlayerEntity player, AnimSystem.AnimSystemData animSystemData, @NotNull Identifier animStateID) {
		AnimStateEnum state = AnimStateEnum.getStateEnum(animStateID);
		return state == null ? super.getAnimStateController(player, animSystemData, animStateID)
				: ANIMATIONS.controller(player, state);
	}
}
