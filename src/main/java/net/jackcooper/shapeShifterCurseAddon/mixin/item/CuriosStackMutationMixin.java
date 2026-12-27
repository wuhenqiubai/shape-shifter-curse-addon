package net.jackcooper.shapeShifterCurseAddon.mixin.item;

import net.jackcooper.shapeShifterCurseAddon.compat.OptionalAccessoryBridges;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Only observed functional Curios handlers have an owner; other Forge inventories are ignored. */
@Pseudo
// NeoForge 21.1：包名 net.minecraftforge -> net.neoforged.neoforge
@Mixin(targets = "net.neoforged.neoforge.items.ItemStackHandler", remap = false)
public class CuriosStackMutationMixin {
    @Inject(method = "onContentsChanged", at = @At("RETURN"), require = 0)
    private void ssca$contentsChanged(int slot, CallbackInfo ci) {
        OptionalAccessoryBridges.inventoryChanged(this);
    }

    @Inject(method = "onLoad", at = @At("RETURN"), require = 0)
    private void ssca$loaded(CallbackInfo ci) {
        OptionalAccessoryBridges.inventoryChanged(this);
    }

    @Inject(method = "setSize", at = @At("RETURN"), require = 0)
    private void ssca$resized(int size, CallbackInfo ci) {
        OptionalAccessoryBridges.inventoryChanged(this);
    }
}
