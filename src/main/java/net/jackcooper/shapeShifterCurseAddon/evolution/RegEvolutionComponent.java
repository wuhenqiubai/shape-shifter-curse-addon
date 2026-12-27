package net.jackcooper.shapeShifterCurseAddon.evolution;

import net.jackcooper.shapeShifterCurseAddon.ability.OrcafisBabySkills;
import net.jackcooper.shapeShifterCurseAddon.ability.OrcafisIncubation;
import net.minecraft.util.Identifier;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.entity.EntityComponentFactoryRegistry;
import org.ladysnake.cca.api.v3.entity.EntityComponentInitializer;
import org.ladysnake.cca.api.v3.entity.RespawnCopyStrategy;

/**
 * SSCA 进化加点系统 - 进化数据组件的 CCA 注册入口。
 * 通过 fabric.mod.json 的 "cardinal-components-entity" entrypoint 加载。
 */
public class RegEvolutionComponent implements EntityComponentInitializer {
    public static final ComponentKey<EvolutionComponent> EVOLUTION =
            ComponentRegistry.getOrCreate(Identifier.of("ssc_addon", "evolution"), EvolutionComponent.class);

    @Override
    public void registerEntityComponentFactories(EntityComponentFactoryRegistry registry) {
        // 为玩家注册组件，重生时复制数据（与原版 RegPlayerFormComponent 一致）
        registry.registerForPlayers(OrcafisBabySkills.STATE, OrcafisBabySkills::new, RespawnCopyStrategy.NEVER_COPY);
        registry.registerForPlayers(OrcafisIncubation.KEY, OrcafisIncubation::new, RespawnCopyStrategy.LOSSLESS_ONLY);
        registry.registerForPlayers(
                EVOLUTION,
                player -> new EvolutionComponent(),
                RespawnCopyStrategy.ALWAYS_COPY
        );
    }
}
