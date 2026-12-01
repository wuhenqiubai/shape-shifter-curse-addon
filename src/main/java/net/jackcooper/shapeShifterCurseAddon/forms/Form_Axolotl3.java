package net.jackcooper.shapeShifterCurseAddon.forms;

import net.jackcooper.shapeShifterCurseAddon.compat.FormAnimationCompat;
import net.jackcooper.shapeShifterCurseAddon.util.FormIdMigration;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.Pair;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import net.onixary.shapeShifterCurseFabric.player_animation.AnimationHolder;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AbstractAnimStateController;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimStateControllerDP.OneAnimController;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimStateControllerDP.RushJumpAnimController;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimStateControllerDP.SwimAnimController;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimStateControllerDP.WithSneakAnimController;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimStateEnum;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimSystem;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimUtils;
import net.onixary.shapeShifterCurseFabric.player_form.NormalForm;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric.MOD_ID;

public class Form_Axolotl3 extends NormalForm {
    @Override
    public Pair<Identifier, Identifier> getFormLayer() {
        return FormIdMigration.originLayer(getFormID());
    }

	public static final AbstractAnimStateController SWIM_CONTROLLER = new SwimAnimController(new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_2_swimming_idle")), new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_2_swimming")));
	public static final AbstractAnimStateController IDLE_CONTROLLER = new WithSneakAnimController(new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_3_idle")), new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_3_crawling_idle")));
	public static final AbstractAnimStateController WALK_CONTROLLER = new WithSneakAnimController(new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_3_walk")), new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_3_crawling")));
	public static final AbstractAnimStateController SPRINT_CONTROLLER = new WithSneakAnimController(new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_3_run")), new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_3_crawling")));
	public static final AbstractAnimStateController JUMP_CONTROLLER = new RushJumpAnimController(new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_3_jump")), new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_2_crawling_jump")), new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_3_rush_jump"), 1.0f, 10), new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_2_crawling_jump")));
	public static final AbstractAnimStateController FALL_CONTROLLER = new WithSneakAnimController(new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_3_jump")), new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_3_crawling_idle")));
	public static final AbstractAnimStateController ATTACK_CONTROLLER = new WithSneakAnimController(null, new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_2_crawling_attack_once")));
	public static final AbstractAnimStateController MINING_CONTROLLER = new WithSneakAnimController(null, new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_2_crawling_tool_swing")));
	// 睡眠控制器：复用原版美西螈三阶段睡眠动画 axolotl_3_sleep（与原版 Form_Axolotl3 一致）
	public static final AbstractAnimStateController SLEEP_CONTROLLER = new OneAnimController(new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_3_sleep")));
	// 与 SSC 一致：创造飞行时潜行切换为趴卧姿态。
	public static final AbstractAnimStateController FLYING_CONTROLLER = new WithSneakAnimController(new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_3_creative_flight")), new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_3_crawling_idle")));
	public static final AbstractAnimStateController CRAWL_CONTROLLER = new OneAnimController(new AnimUtils.AnimationHolderData(ShapeShifterCurseFabric.identifier("axolotl_3_idle")));
	private static AnimationHolder anim_idle = new AnimationHolder();
	private static AnimationHolder anim_walking = AnimationHolder.EMPTY;
	private static AnimationHolder anim_running = AnimationHolder.EMPTY;
	private static AnimationHolder anim_jump = AnimationHolder.EMPTY;
	private static AnimationHolder anim_swimming = AnimationHolder.EMPTY;
	private static AnimationHolder anim_swimming_idle = AnimationHolder.EMPTY;
	private static AnimationHolder anim_crawling = AnimationHolder.EMPTY;
	private static AnimationHolder anim_crawling_idle = AnimationHolder.EMPTY;
	private static AnimationHolder anim_crawling_attack_once = AnimationHolder.EMPTY;
	private static AnimationHolder anim_crawling_tool_swing = AnimationHolder.EMPTY;
	private static AnimationHolder anim_crawling_jump = AnimationHolder.EMPTY;
	private static AnimationHolder anim_rush_jump = AnimationHolder.EMPTY;
	private static AnimationHolder anim_sleep = AnimationHolder.EMPTY;

	public Form_Axolotl3(Identifier formID) {
		super(formID);
	}

	// SSC 1.9.0 起 PlayerFormBase 已移除该 v2 API
	public void Anim_registerAnims() {
		anim_swimming = new AnimationHolder(Identifier.of(MOD_ID, "axolotl_2_swimming"), true);
		anim_swimming_idle = new AnimationHolder(Identifier.of(MOD_ID, "axolotl_2_swimming_idle"), true);
		anim_crawling = new AnimationHolder(Identifier.of(MOD_ID, "axolotl_3_crawling"), true);
		anim_crawling_idle = new AnimationHolder(Identifier.of(MOD_ID, "axolotl_3_crawling_idle"), true);
		anim_crawling_attack_once = new AnimationHolder(Identifier.of(MOD_ID, "axolotl_2_crawling_attack_once"), true);
		anim_crawling_tool_swing = new AnimationHolder(Identifier.of(MOD_ID, "axolotl_2_crawling_tool_swing"), true);
		anim_crawling_jump = new AnimationHolder(Identifier.of(MOD_ID, "axolotl_2_crawling_jump"), true);
		anim_walking = new AnimationHolder(Identifier.of(MOD_ID, "axolotl_3_walk"), true);
		anim_running = new AnimationHolder(Identifier.of(MOD_ID, "axolotl_3_run"), true);
		anim_jump = new AnimationHolder(Identifier.of(MOD_ID, "axolotl_3_jump"), true);
		anim_idle = new AnimationHolder(Identifier.of(MOD_ID, "axolotl_3_idle"), true);
		anim_rush_jump = new AnimationHolder(Identifier.of(MOD_ID, "axolotl_3_rush_jump"), true, 1, 10);
		anim_sleep = new AnimationHolder(Identifier.of(MOD_ID, "axolotl_3_idle"), true, 0f);
	}

	@Override
	public @Nullable AbstractAnimStateController getAnimStateController(PlayerEntity player, AnimSystem.AnimSystemData animSystemData, @NotNull Identifier animStateID) {
		@Nullable AnimStateEnum animStateEnum = AnimStateEnum.getStateEnum(animStateID);
		if (animStateEnum != null) {
			if (FormAnimationCompat.shouldUseAxolotlVanillaAnimation(player, animStateEnum)) {
				return FormAnimationCompat.VANILLA_CONTROLLER;
			}
			return switch (animStateEnum) {
				case ANIM_STATE_SWIM -> SWIM_CONTROLLER;
				case ANIM_STATE_IDLE -> IDLE_CONTROLLER;
				case ANIM_STATE_WALK -> WALK_CONTROLLER;
				case ANIM_STATE_SPRINT -> SPRINT_CONTROLLER;
				case ANIM_STATE_JUMP -> JUMP_CONTROLLER;
				case ANIM_STATE_FALL -> FALL_CONTROLLER;
				case ANIM_STATE_ATTACK -> ATTACK_CONTROLLER;
				case ANIM_STATE_MINING -> MINING_CONTROLLER;
				case ANIM_STATE_FLYING -> FLYING_CONTROLLER;
				case ANIM_STATE_SLEEP -> SLEEP_CONTROLLER;
				case ANIM_STATE_CRAWL -> CRAWL_CONTROLLER;
				case ANIM_STATE_USE_ITEM, ANIM_STATE_BLOCK_SHIELD -> FormAnimationCompat.VANILLA_CONTROLLER;
				default -> null;
			};
		}
		return super.getAnimStateController(player, animSystemData, animStateID);
	}
}
