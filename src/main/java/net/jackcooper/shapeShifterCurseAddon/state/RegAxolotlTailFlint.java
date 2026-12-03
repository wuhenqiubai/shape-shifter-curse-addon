package net.jackcooper.shapeShifterCurseAddon.state;

import org.ladysnake.cca.api.v3.entity.EntityComponentFactoryRegistry;
import org.ladysnake.cca.api.v3.entity.EntityComponentInitializer;
import org.ladysnake.cca.api.v3.entity.RespawnCopyStrategy;
import net.jackcooper.shapeShifterCurseAddon.ability.AxolotlTailFlint;

public final class RegAxolotlTailFlint implements EntityComponentInitializer {
    @Override
    public void registerEntityComponentFactories(EntityComponentFactoryRegistry registry) {
        registry.registerForPlayers(AxolotlTailFlint.STATE, player -> new AxolotlTailFlint(),
                RespawnCopyStrategy.INVENTORY);
    }
}
