package net.jackcooper.shapeShifterCurseAddon.mixin.compat;

import net.jackcooper.shapeShifterCurseAddon.compat.ForgeSavedRegistryMigration;
import net.minecraft.nbt.NbtCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Forge reads these snapshots from level.dat before injecting them into the live registries. */
@Pseudo
// NeoForge 21.1：ForgeHooks 已并入 CommonHooks
@Mixin(targets = "net.neoforged.neoforge.common.CommonHooks", remap = false)
public abstract class ForgeSavedRegistryNamespaceMixin {
    @ModifyVariable(method = "readAdditionalLevelSaveData", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static NbtCompound ssc_addon$migrateSavedIds(NbtCompound root) {
        return ForgeSavedRegistryMigration.migrate(root);
    }
}
