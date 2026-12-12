package net.jackcooper.shapeShifterCurseAddon.util;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtOps;
import net.minecraft.registry.RegistryWrapper;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/** 1.21 起 ItemStack 的裸 NBT 由 CUSTOM_DATA 组件承载，读写统一走这里。 */
public final class ItemNbt {
    private ItemNbt() {
    }

    /**
     * 用 1.21 的 CODEC 反序列化（等价于 1.20 的 ItemStack.fromNbt）。
     */
    public static ItemStack decode(NbtElement nbt, RegistryWrapper.WrapperLookup registries) {
        if (nbt == null) return ItemStack.EMPTY;
        return ItemStack.CODEC.parse(registries.getOps(NbtOps.INSTANCE), nbt)
            .result().orElse(ItemStack.EMPTY);
    }

    public static boolean has(ItemStack stack) {
        return stack.get(DataComponentTypes.CUSTOM_DATA) != null;
    }

    @Nullable
    public static NbtCompound get(ItemStack stack) {
        NbtComponent component = stack.get(DataComponentTypes.CUSTOM_DATA);
        return component == null ? null : component.copyNbt();
    }

    public static NbtCompound getOrNew(ItemStack stack) {
        NbtCompound nbt = get(stack);
        return nbt != null ? nbt : new NbtCompound();
    }

    public static void set(ItemStack stack, @Nullable NbtCompound nbt) {
        if (nbt == null || nbt.isEmpty()) {
            stack.remove(DataComponentTypes.CUSTOM_DATA);
        } else {
            stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));
        }
    }

    /** 1.21 物品栈序列化：需要注册表视图，统一走 RegistryAccess。 */
    public static NbtElement encode(ItemStack stack) {
        // 1.21 的 ItemStack.encode 对空栈直接抛 IllegalStateException，会让整块存盘失败
        if (stack.isEmpty()) return new NbtCompound();
        return stack.encode(RegistryAccess.get());
    }

    /** 把物品栈 NBT 平铺写入给定 compound（老 writeNbt(tag) 语义）。 */
    public static void writeInto(ItemStack stack, NbtCompound target) {
        if (stack.isEmpty()) return;
        target.copyFrom((NbtCompound) encode(stack));
    }

    public static void edit(ItemStack stack, Consumer<NbtCompound> editor) {
        stack.apply(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT, component -> {
            NbtCompound nbt = component.copyNbt();
            editor.accept(nbt);
            return NbtComponent.of(nbt);
        });
    }
}
