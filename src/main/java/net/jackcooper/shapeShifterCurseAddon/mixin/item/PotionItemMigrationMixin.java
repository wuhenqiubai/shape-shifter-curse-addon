package net.jackcooper.shapeShifterCurseAddon.mixin.item;

import net.jackcooper.shapeShifterCurseAddon.item.PotionItemMigration;
import net.jackcooper.shapeShifterCurseAddon.util.NamespaceMigration;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import net.minecraft.nbt.NbtElement;

/** 物品栏、容器和掉落实体读取旧物品时，迁移药水与 Apoli 装备能力。 */
@Mixin(ItemStack.class)
public abstract class PotionItemMigrationMixin {
    @ModifyVariable(method = "fromNbt(Lnet/minecraft/registry/RegistryWrapper$WrapperLookup;Lnet/minecraft/nbt/NbtElement;)Ljava/util/Optional;",
            at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static NbtElement ssc_addon$migrateSavedItem(NbtElement source) {
        if (!(source instanceof NbtCompound nbt)) return source;
        return NamespaceMigration.stackPowers(PotionItemMigration.rewrite(nbt));
    }
}