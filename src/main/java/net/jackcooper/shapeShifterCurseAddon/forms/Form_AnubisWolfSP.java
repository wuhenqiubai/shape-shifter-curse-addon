package net.jackcooper.shapeShifterCurseAddon.forms;

import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AbstractAnimStateController;
import net.onixary.shapeShifterCurseFabric.player_form.forms.Form_SnowFox3;

/** 冥裁者与金沙岚复用潜行、下落和骑乘动画，各自保留形态 ID 与动画实例。 */
public class Form_AnubisWolfSP extends AbstractFeralForm {
	public Form_AnubisWolfSP(Identifier formID) {
		super(formID);
	}

	@Override
	protected AbstractAnimStateController createRideController() {
		return Form_SnowFox3.RIDE_CONTROLLER;
	}
}
