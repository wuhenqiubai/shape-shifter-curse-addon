package net.jackcooper.shapeShifterCurseAddon.mixin.item;

import com.llamalad7.mixinextras.sugar.Local;
import net.jackcooper.shapeShifterCurseAddon.item.BoughTailBladeItem;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.stream.Stream;

@Mixin(EnchantmentHelper.class)
abstract class TailBladeEnchantingMixin {
    // 1.21.1 的附魔台候选由 getPossibleEntries 的附魔条目流决定；尾部刀剑直接从流里剔除横扫之刃。
    @ModifyVariable(method = "getPossibleEntries", at = @At("HEAD"), argsOnly = true)
    private static Stream<RegistryEntry<Enchantment>> ssca$tailWeaponOffer(Stream<RegistryEntry<Enchantment>> entries,
                                                                           @Local(argsOnly = true) ItemStack stack) {
        if (!(stack.getItem() instanceof BoughTailBladeItem)) return entries;
        return entries.filter(entry -> !BoughTailBladeItem.rejects(stack.getItem(), entry));
    }

    // 直接带 NBT 的旧堆叠也不能在命中时吃到被禁的等级。
    @Inject(method = "getLevel", at = @At("HEAD"), cancellable = true)
    private static void ssca$tailSpearLevel(RegistryEntry<Enchantment> enchantment, ItemStack stack,
                                            CallbackInfoReturnable<Integer> cir) {
        if (BoughTailBladeItem.rejects(stack.getItem(), enchantment)) cir.setReturnValue(0);
    }
}
