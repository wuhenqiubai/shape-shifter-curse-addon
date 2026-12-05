package net.jackcooper.shapeShifterCurseAddon.util;

import net.minecraft.registry.RegistryWrapper;

/** 服务端启动时缓存的注册表视图：供没有 World 上下文的老式 NBT 写入使用。 */
public final class RegistryAccess {
    private static RegistryWrapper.WrapperLookup lookup;

    private RegistryAccess() {
    }

    public static void set(RegistryWrapper.WrapperLookup value) {
        lookup = value;
    }

    public static RegistryWrapper.WrapperLookup get() {
        if (lookup == null) throw new IllegalStateException("RegistryAccess used before server start");
        return lookup;
    }
}
