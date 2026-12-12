package net.jackcooper.shapeShifterCurseAddon.mixin.connector;

import net.minecraft.client.sound.SoundSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

// Connector 版的 SoundManager 是 Mojmap 名（字段 soundEngine），refmap 里的 intermediary 名查不到。
@Pseudo
@Mixin(targets = "net.minecraft.client.sounds.SoundManager", remap = false)
public interface FigurineAudioManagerAccessorConnectorMixin {
    @Accessor(value = "soundEngine", remap = false)
    SoundSystem ssca$getSoundSystem();
}
