package net.jackcooper.shapeShifterCurseAddon.skill;

import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.jackcooper.shapeShifterCurseAddon.network.ChannelPackets;
import net.jackcooper.shapeShifterCurseAddon.util.FormIdMigration;
import net.jackcooper.shapeShifterCurseAddon.util.FormUtils;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.entity.EntityComponentFactoryRegistry;
import org.ladysnake.cca.api.v3.entity.EntityComponentInitializer;
import org.ladysnake.cca.api.v3.entity.RespawnCopyStrategy;

public final class FormSkills implements EntityComponentInitializer {
    public static final Identifier ID = Identifier.of("ssc_addon", "form_skills");
    public static final ComponentKey<FormSkillLoadout> LOADOUT = ComponentRegistry.getOrCreate(ID, FormSkillLoadout.class);
    public static final ExtendedScreenHandlerType<FormSkillsHandler, Identifier> SCREEN = new ExtendedScreenHandlerType<>(
        (syncId, inventory, form) -> new FormSkillsHandler(syncId, inventory.player, form), Identifier.PACKET_CODEC);

    @Override
    public void registerEntityComponentFactories(EntityComponentFactoryRegistry registry) {
        registry.registerForPlayers(LOADOUT, FormSkillLoadout::new, RespawnCopyStrategy.ALWAYS_COPY);
    }

    public static void register() {
        Registry.register(Registries.SCREEN_HANDLER, ID, SCREEN);
        ChannelPackets.registerGlobalReceiver(ID, (server, player, handler, buf, sender) -> {
            if (buf.isReadable()) return;
            server.execute(() -> {
                if (!player.isAlive() || player.currentScreenHandler != player.playerScreenHandler) return;
                Identifier form = FormIdMigration.canonical(FormUtils.getCurrentFormId(player));
                player.openHandledScreen(new ExtendedScreenHandlerFactory<Identifier>() {
                    @Override public Text getDisplayName() { return Text.translatable("gui.ssc_addon.form_skills.title"); }
                    @Override public FormSkillsHandler createMenu(int syncId, PlayerInventory inv, PlayerEntity actor) {
                        return new FormSkillsHandler(syncId, actor, form);
                    }

                    @Override
                    public Identifier getScreenOpeningData(ServerPlayerEntity actor) {
                        return form;
                    }
                });
            });
        });
    }
}
