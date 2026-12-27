package net.jackcooper.shapeShifterCurseAddon.effect;

import net.jackcooper.shapeShifterCurseAddon.util.ParticleUtils;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.AttributeContainer;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;

/** 霜降与潮汐减速各自拥有修饰符，刷新或移除一种不会改动另一种。 */
public final class MovementSlowEffect extends StatusEffect {
    private final EntityAttributeModifier base;
    private final double perLevel;
    private final int interval;
    private final ParticleEffect particle;
    private final int count;
    private final double speed;

    public static MovementSlowEffect frostFall() {
        var modifier = new EntityAttributeModifier(Identifier.of("ssc_addon", "frost_fall_slow"),
                -0.30, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        return new MovementSlowEffect(0xADD8E6, modifier, 0, 5, ParticleTypes.SNOWFLAKE, 2, 0.02);
    }

    public static MovementSlowEffect tidalSlow() {
        var modifier = new EntityAttributeModifier(Identifier.of("ssc_addon", "tidal_slow"),
                -0.15, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        return new MovementSlowEffect(0x33CCFF, modifier, 0.10, 10, ParticleTypes.DRIPPING_WATER, 1, 0);
    }

    private MovementSlowEffect(int color, EntityAttributeModifier base, double perLevel, int interval,
                               ParticleEffect particle, int count, double speed) {
        super(StatusEffectCategory.HARMFUL, color);
        this.base = base;
        this.perLevel = perLevel;
        this.interval = interval;
        this.particle = particle;
        this.count = count;
        this.speed = speed;
    }

    @Override
    public void onApplied(LivingEntity entity, int amplifier) {
        super.onApplied(entity, amplifier);
        var movement = entity.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        if (movement == null) return;
        movement.removeModifier(base.id());
        var modifier = perLevel == 0 || amplifier == 0 ? base : new EntityAttributeModifier(
                base.id(), base.value() - amplifier * perLevel, base.operation());
        movement.addTemporaryModifier(modifier);
    }

    @Override
    public void onRemoved(AttributeContainer attributes) {
        super.onRemoved(attributes);
        var movement = attributes.getCustomInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        if (movement != null) movement.removeModifier(base.id());
    }

    @Override
    public boolean canApplyUpdateEffect(int duration, int amplifier) {
        return duration % interval == 0;
    }

    @Override
    public boolean applyUpdateEffect(LivingEntity entity, int amplifier) {
        if (entity.getWorld() instanceof ServerWorld world) {
            ParticleUtils.spawnParticles(world, particle, entity.getX(), entity.getY() + entity.getHeight() / 2.0,
                    entity.getZ(), count, entity.getWidth() / 2.0, entity.getHeight() / 4.0,
                    entity.getWidth() / 2.0, speed);
        }
        return true;
    }
}
