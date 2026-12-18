package net.jackcooper.shapeShifterCurseAddon.mixin.connector;

import net.minecraft.entity.effect.StatusEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

// Connector/Mojmap 版：字段名保持源码名，方法名用 Mojmap 的 setDetailsFrom。
@Pseudo
@Mixin(targets = "net.minecraft.world.effect.MobEffectInstance", remap = false)
public interface BoughEffectInstanceAccessorConnectorMixin {
    @Accessor(value = "duration", remap = false)
    void ssca$setDuration(int duration);

    @Accessor(value = "hiddenEffect", remap = false)
    StatusEffectInstance ssca$hiddenEffect();

    @Accessor(value = "hiddenEffect", remap = false)
    void ssca$setHiddenEffect(StatusEffectInstance effect);

    @Invoker(value = "setDetailsFrom", remap = false)
    void ssca$copyFrom(StatusEffectInstance effect);
}
