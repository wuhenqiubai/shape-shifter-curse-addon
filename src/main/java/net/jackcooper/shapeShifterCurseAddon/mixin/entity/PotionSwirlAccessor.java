package net.jackcooper.shapeShifterCurseAddon.mixin.entity;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.TrackedData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 1.21.1 的药水粒子改用 POTION_SWIRLS 粒子列表，这里只暴露环境判定字段。
 */
@Mixin(LivingEntity.class)
public interface PotionSwirlAccessor {
    @Accessor("POTION_SWIRLS_AMBIENT")
    static TrackedData<Boolean> ssca$ambientSwirls() {
        throw new AssertionError();
    }
}
