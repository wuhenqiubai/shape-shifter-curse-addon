package net.jackcooper.shapeShifterCurseAddon.effect;

import java.util.UUID;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.util.Identifier;

/**
 * 定身（ROOTED）效果：荧光幼灵法阵激光蓄力/释放期使用。
 *
 * <p>与 STUN 的区别：ROOTED <b>只锁移动</b>（-100% 移速 + 由 {@code StunnedKeyBindingMixin}
 * 屏蔽移动/跳跃键），<b>不锁视角</b>（不触发 STUN 的相机/鼠标锁）。法阵激光的朝向由激光实体单独更新。
 */
public class RootedEffect extends StatusEffect {
	/** 固定 UUID，供孤儿清理按 UUID 精确移除。 */
	public static final Identifier SPEED_MODIFIER_UUID = Identifier.of("ssc_addon", "3f2a6c11-9d74-4b8e-a1c3-77e5d2b0a9f1");

	public RootedEffect() {
		super(StatusEffectCategory.NEUTRAL, 0x33CCFF);
		this.addAttributeModifier(EntityAttributes.GENERIC_MOVEMENT_SPEED,
				Identifier.of(SPEED_MODIFIER_UUID.toString()), -1.0, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE);
	}

	@Override
	public boolean canApplyUpdateEffect(int duration, int amplifier) {
		return false;
	}
}