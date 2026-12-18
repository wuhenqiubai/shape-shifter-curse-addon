package net.jackcooper.shapeShifterCurseAddon.sound;

import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

import java.util.Locale;

public enum SalticidaeSound {
    SPRING(.46f), PLUNGE(.48f), BOUNCE(.76f), STRIKE(.98f), SLAM(1.1f), DART(.32f);

    final SoundEvent event;
    private final float volume;

    SalticidaeSound(float volume) {
        this.volume = volume;
        event = SoundEvent.of(Identifier.of("ssc_addon", "salticidae." + name().toLowerCase(Locale.ROOT)));
    }

    public void play(ServerWorld world, Vec3d position) {
        AddonSoundRange.play(world, null, position.x, position.y, position.z, event,
            SoundCategory.PLAYERS, volume, .96f + world.random.nextFloat() * .08f);
    }
}
