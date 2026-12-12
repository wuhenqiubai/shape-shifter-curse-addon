package net.jackcooper.shapeShifterCurseAddon.util;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** 1.21 起药水是 POTION_CONTENTS 组件，读写统一走这里。 */
public final class PotionStacks {
    private PotionStacks() {
    }

    public static PotionContentsComponent contents(ItemStack stack) {
        return stack.getOrDefault(DataComponentTypes.POTION_CONTENTS, PotionContentsComponent.DEFAULT);
    }

    public static Optional<RegistryEntry<Potion>> potion(ItemStack stack) {
        return contents(stack).potion();
    }

    @Nullable
    public static RegistryEntry<Potion> potionOrNull(ItemStack stack) {
        return potion(stack).orElse(null);
    }

    /** 药水类型自带效果 + 自定义效果的合并视图（等价旧版 PotionUtil.getPotionEffects）。 */
    public static List<StatusEffectInstance> allEffects(ItemStack stack) {
        List<StatusEffectInstance> list = new ArrayList<>();
        for (StatusEffectInstance effect : contents(stack).getEffects()) list.add(effect);
        return list;
    }

    public static List<StatusEffectInstance> effects(ItemStack stack) {
        return contents(stack).customEffects();
    }

    public static int color(ItemStack stack) {
        return contents(stack).getColor();
    }

    /** 兼容仍持有 Potion 对象的旧调用点。 */
    /** 1.21 的 POTION_CONTENTS 存 RegistryEntry；与 Potion 常量比较必须比 value()，不能直接 ==（编译通过但永远 false）。 */
    public static boolean isPotion(ItemStack stack, Potion potion) {
        RegistryEntry<Potion> entry = potionOrNull(stack);
        return entry != null && entry.value() == potion;
    }

    public static ItemStack setPotion(ItemStack stack, Potion potion) {
        return setPotion(stack, Registries.POTION.getEntry(potion));
    }

    public static ItemStack setPotion(ItemStack stack, RegistryEntry<Potion> potion) {
        stack.set(DataComponentTypes.POTION_CONTENTS, contents(stack).with(potion));
        return stack;
    }

    public static ItemStack setEffects(ItemStack stack, List<StatusEffectInstance> effects) {
        if (effects.isEmpty()) {
            stack.remove(DataComponentTypes.POTION_CONTENTS);
        } else {
            stack.set(DataComponentTypes.POTION_CONTENTS, new PotionContentsComponent(Optional.empty(), Optional.empty(), effects));
        }
        return stack;
    }
}
