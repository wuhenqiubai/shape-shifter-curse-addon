package net.jackcooper.shapeShifterCurseAddon.mixin.entity;

import net.jackcooper.shapeShifterCurseAddon.ability.BoughEffectLayers;
import net.jackcooper.shapeShifterCurseAddon.network.AbilityEffectPacket;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.network.packet.s2c.play.EntityStatusEffectS2CPacket;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityStatusEffectS2CPacket.class)
abstract class AbilityEffectPacketMixin implements AbilityEffectPacket {
    // 1.21.1 用 bit0 环境、bit1 粒子、bit2 图标、bit3 keepFading，附属借未用的 bit4 标记能力层效果。
    @Unique
    private static final int SSCA_ABILITY = 16;
    @Shadow
    @Final
    @Mutable
    private byte flags;

    @Inject(method = "<init>(ILnet/minecraft/entity/effect/StatusEffectInstance;Z)V", at = @At("RETURN"))
    private void ssca$encodeAbility(int entityId, StatusEffectInstance effect, boolean keepFading, CallbackInfo ci) {
        if (BoughEffectLayers.isAbility(effect)) flags |= SSCA_ABILITY;
    }

    @Override
    public boolean ssca$isAbilityEffect() {
        return (flags & SSCA_ABILITY) != 0;
    }
}
