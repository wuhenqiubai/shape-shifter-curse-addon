package net.jackcooper.shapeShifterCurseAddon.util;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.LivingEntity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.MathHelper;

/** 1.21 起 ProtectionEnchantment 的静态助手消失，这里按原版公式复刻。 */
public final class ProtectionMath {
    private ProtectionMath() {
    }

    /** 火焰保护：每级缩短 15% 着火时长。 */
    public static int fireDuration(LivingEntity entity, int ticks) {
        if (ticks <= 0) {
            return ticks;
        }
        int level = level(entity, Enchantments.FIRE_PROTECTION);
        return level > 0 ? MathHelper.floor(ticks * (1.0 - level * 0.15)) : ticks;
    }

    /** 爆炸保护：每级减少 15% 爆炸击退。 */
    public static double blastKnockback(LivingEntity entity, double intensity) {
        int level = level(entity, Enchantments.BLAST_PROTECTION);
        return level > 0 ? intensity * MathHelper.clamp(1.0 - level * 0.15, 0.0, 1.0) : intensity;
    }

    private static int level(LivingEntity entity, RegistryKey<Enchantment> key) {
        RegistryWrapper<Enchantment> wrapper =
                entity.getWorld().getRegistryManager().getWrapperOrThrow(RegistryKeys.ENCHANTMENT);
        RegistryEntry<Enchantment> entry = wrapper.getOrThrow(key);
        return EnchantmentHelper.getEquipmentLevel(entry, entity);
    }
}
