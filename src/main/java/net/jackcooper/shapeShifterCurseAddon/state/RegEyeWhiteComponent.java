package net.jackcooper.shapeShifterCurseAddon.state;

import org.ladysnake.cca.api.v3.entity.EntityComponentFactoryRegistry;
import org.ladysnake.cca.api.v3.entity.EntityComponentInitializer;
import org.ladysnake.cca.api.v3.entity.RespawnCopyStrategy;

public final class RegEyeWhiteComponent implements EntityComponentInitializer {
    @Override
    public void registerEntityComponentFactories(EntityComponentFactoryRegistry registry) {
        registry.registerForPlayers(EyeWhiteComponent.KEY, player -> new EyeWhiteComponent(), RespawnCopyStrategy.ALWAYS_COPY);
    }
}
