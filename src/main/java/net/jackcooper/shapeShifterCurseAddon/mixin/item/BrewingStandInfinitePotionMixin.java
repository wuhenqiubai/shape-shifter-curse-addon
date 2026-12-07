package net.jackcooper.shapeShifterCurseAddon.mixin.item;

import net.jackcooper.shapeShifterCurseAddon.item.EnergyAndWitherBrewing;
import net.jackcooper.shapeShifterCurseAddon.item.MoonDustBrewing;
import net.minecraft.block.entity.BrewingStandBlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.collection.DefaultedList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BrewingStandBlockEntity.class)
public abstract class BrewingStandInfinitePotionMixin {
    @Shadow
    private DefaultedList<ItemStack> inventory;

    @Inject(method = "isValid", at = @At("HEAD"), cancellable = true)
    private void ssca$allowAddonBottle(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (slot < 0 || slot >= 3) return;
        if (MoonDustBrewing.isBottle(stack)) {
            cir.setReturnValue(inventory.get(slot).isEmpty());
        } else if (EnergyAndWitherBrewing.isBottle(stack) && inventory.get(slot).isEmpty()) {
            cir.setReturnValue(true);
        }
    }
}
