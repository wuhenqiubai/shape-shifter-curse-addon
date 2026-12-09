package net.jackcooper.shapeShifterCurseAddon.util;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.TrackedData;

/**
 * 1.21.1 的药水环境粒子字段在不同映射下名字不同（Mojmap/Yarn/intermediary），
 * Connector 不重写 @Accessor，因此改为按三种命名依次反射解析。
 */
public final class LivingEntitySwirls {
    private static final TrackedData<Boolean> AMBIENT = resolve();

    @SuppressWarnings("unchecked")
    private static TrackedData<Boolean> resolve() {
        for (String name : new String[]{"DATA_EFFECT_AMBIENCE_ID", "POTION_SWIRLS_AMBIENT", "field_6214"}) {
            try {
                var field = LivingEntity.class.getDeclaredField(name);
                field.setAccessible(true);
                return (TrackedData<Boolean>) field.get(null);
            } catch (ReflectiveOperationException ignored) {
            }
        }
        return null;
    }

    public static void setAmbient(LivingEntity entity, boolean ambient) {
        if (AMBIENT != null) entity.getDataTracker().set(AMBIENT, ambient);
    }

    private LivingEntitySwirls() {
    }
}
