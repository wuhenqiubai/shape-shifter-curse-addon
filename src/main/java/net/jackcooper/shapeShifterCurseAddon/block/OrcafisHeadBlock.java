package net.jackcooper.shapeShifterCurseAddon.block;

import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.SkullBlock;
import net.minecraft.block.WallSkullBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.entity.ai.pathing.NavigationType;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.loot.LootTable;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.state.StateManager;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/** Reuse the dragon head's placement rules without picking up its vanilla skull model. */
public class OrcafisHeadBlock extends BlockWithEntity {
    private final Block dragonHead;

    OrcafisHeadBlock() {
        this(Blocks.DRAGON_HEAD);
    }

    private OrcafisHeadBlock(Block dragonHead) {
        this(dragonHead, FabricBlockSettings.copyOf(dragonHead)
                .drops(RegistryKey.of(RegistryKeys.LOOT_TABLE, Identifier.of("ssc_addon", "blocks/orcafis_head")))
                .nonOpaque().pistonBehavior(PistonBehavior.DESTROY));
    }

    private OrcafisHeadBlock(Settings settings) {
        this(Blocks.DRAGON_HEAD, settings);
    }

    private OrcafisHeadBlock(Block dragonHead, Settings settings) {
        super(settings);
        this.dragonHead = dragonHead;
        setDefaultState(getStateWithProperties(dragonHead.getDefaultState()));
    }

    @Override protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(SkullBlock.ROTATION);
    }

    @Override protected MapCodec<? extends BlockWithEntity> getCodec() {
        return createCodec(OrcafisHeadBlock::new);
    }

    static final class Wall extends OrcafisHeadBlock {
        Wall() {
            super(Blocks.DRAGON_WALL_HEAD);
        }

        @Override protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(WallSkullBlock.FACING);
        }
    }

    @Override public String getTranslationKey() {
        return "item.ssc_addon.orcafis_head";
    }

    @Nullable @Override public BlockState getPlacementState(ItemPlacementContext context) {
        BlockState placement = dragonHead.getPlacementState(context);
        return placement == null ? null : getStateWithProperties(placement);
    }

    @Override public BlockState rotate(BlockState state, BlockRotation rotation) {
        return getStateWithProperties(dragonHead.getStateWithProperties(state).rotate(rotation));
    }

    @Override public BlockState mirror(BlockState state, BlockMirror mirror) {
        return getStateWithProperties(dragonHead.getStateWithProperties(state).mirror(mirror));
    }

    @Override public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return dragonHead.getStateWithProperties(state).getOutlineShape(world, pos, context);
    }

    @Override protected boolean canPathfindThrough(BlockState state, NavigationType type) {
        return false;
    }

    @Override public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new OrcafisHeadBlockEntity(pos, state);
    }

    @Nullable @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            World world, BlockState state, BlockEntityType<T> type) {
        return world.isClient ? validateTicker(type, RegAddonBlockEntities.ORCAFIS_HEAD, OrcafisHeadBlockEntity::tick) : null;
    }
}
