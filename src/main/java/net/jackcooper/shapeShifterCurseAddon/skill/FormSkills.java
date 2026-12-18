package net.jackcooper.shapeShifterCurseAddon.skill;

import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.jackcooper.shapeShifterCurseAddon.ability.FamiliarMemorySkills;
import net.jackcooper.shapeShifterCurseAddon.network.ChannelPackets;
import net.jackcooper.shapeShifterCurseAddon.util.FormIdMigration;
import net.jackcooper.shapeShifterCurseAddon.util.FormUtils;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.entity.EntityComponentFactoryRegistry;
import org.ladysnake.cca.api.v3.entity.EntityComponentInitializer;
import org.ladysnake.cca.api.v3.entity.RespawnCopyStrategy;

public final class FormSkills implements EntityComponentInitializer {
    public static final Identifier ID = Identifier.of("ssc_addon", "form_skills");
    public static final ComponentKey<FormSkillLoadout> LOADOUT = ComponentRegistry.getOrCreate(ID, FormSkillLoadout.class);
    public static final ComponentKey<FamiliarMemorySkills> FLAMES = ComponentRegistry.getOrCreate(
            Identifier.of("ssc_addon", "guardian_foxfire"), FamiliarMemorySkills.class);

    public record Opening(Identifier form, boolean ring) {
        public static final PacketCodec<RegistryByteBuf, Opening> CODEC = PacketCodec.tuple(
            Identifier.PACKET_CODEC, Opening::form,
            PacketCodecs.BOOL, Opening::ring, Opening::new);
    }

    public static final ExtendedScreenHandlerType<FormSkillsHandler, Opening> SCREEN = new ExtendedScreenHandlerType<>(
        (syncId, inventory, data) -> new FormSkillsHandler(syncId, inventory.player, data.form(),
            data.ring() ? Hand.MAIN_HAND : null), Opening.CODEC);

    @Override
    public void registerEntityComponentFactories(EntityComponentFactoryRegistry registry) {
        registry.registerForPlayers(FLAMES, FamiliarMemorySkills::new, RespawnCopyStrategy.ALWAYS_COPY);
        registry.registerForPlayers(LOADOUT, FormSkillLoadout::new, RespawnCopyStrategy.ALWAYS_COPY);
    }

    public static void register() {
        Registry.register(Registries.SCREEN_HANDLER, ID, SCREEN);
        ChannelPackets.registerGlobalReceiver(ID, (server, player, handler, buf, sender) -> {
            if (buf.isReadable()) return;
            server.execute(() -> open(player, null));
        });
        FamiliarMemorySkills.register();
    }

    public static void open(ServerPlayerEntity player, @Nullable Hand memoryHand) {
        if (!player.isAlive() || player.currentScreenHandler != player.playerScreenHandler) return;
        Identifier form = FormIdMigration.canonical(FormUtils.getCurrentFormId(player));
        player.openHandledScreen(new ExtendedScreenHandlerFactory<Opening>() {
            @Override public Text getDisplayName() {
                return Text.translatable("gui.ssc_addon.form_skills." + (memoryHand == null ? "title" : "learning"));
            }
            @Override public FormSkillsHandler createMenu(int syncId, PlayerInventory inv, PlayerEntity actor) {
                return new FormSkillsHandler(syncId, actor, form, memoryHand);
            }

            @Override
            public Opening getScreenOpeningData(ServerPlayerEntity actor) {
                return new Opening(form, memoryHand != null);
            }
        });
    }
}
