package net.jackcooper.shapeShifterCurseAddon.enchantment;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

/**
 * 附属附魔（jackcooper）。1.21 起附魔是数据驱动注册表，定义在
 * {@code data/ssc_addon/enchantment/spell_resistance.json}，代码只保留 key 与数值常量。
 *
 * <p>法术抗性：最高 5 级，每级 −13% 法术伤害；减伤结算在
 * {@code SscAddonLivingEntityMixin#ssca$spellResistanceReduce}。</p>
 */
public final class RegAddonEnchantments {

	public static final int MAX_LEVEL = 5;
	public static final float REDUCTION_PER_LEVEL = 0.13F;

	public static final RegistryKey<Enchantment> SPELL_RESISTANCE =
			RegistryKey.of(RegistryKeys.ENCHANTMENT, Identifier.of("ssc_addon", "spell_resistance"));

	private RegAddonEnchantments() {
	}

	/** 数据驱动注册，无需代码注册；保留入口以便 onInitialize 处的调用链不变。 */
	public static void init() {
	}

	public static RegistryEntry<Enchantment> entry(World world) {
		RegistryWrapper<Enchantment> wrapper = world.getRegistryManager().getWrapperOrThrow(RegistryKeys.ENCHANTMENT);
		return wrapper.getOrThrow(SPELL_RESISTANCE);
	}
}
