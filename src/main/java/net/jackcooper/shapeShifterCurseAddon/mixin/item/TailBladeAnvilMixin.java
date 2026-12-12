package net.jackcooper.shapeShifterCurseAddon.mixin.item;

import net.jackcooper.shapeShifterCurseAddon.item.BoughTailWeaponItem;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * 尾部刀剑借用铁剑的 supported_items 判定，从而获得剑类附魔。
 */
@Mixin(Enchantment.class)
abstract class TailBladeAnvilMixin {
    @ModifyVariable(method = "isAcceptableItem", at = @At("HEAD"), argsOnly = true)
    private ItemStack ssca$tailBladeSwordEnchantments(ItemStack stack) {
        return BoughTailWeaponItem.enchantmentTarget(stack);
    }
}
