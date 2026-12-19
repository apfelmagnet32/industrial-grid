package net.industrialgrid.transformer;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import net.industrialgrid.IndustrialGrid;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.patryk3211.powergrid.electricity.base.IDecoratedTerminal;
import org.patryk3211.powergrid.electricity.base.ITerminalPlacement;
import org.patryk3211.powergrid.electricity.base.TerminalBoundingBox;
import org.patryk3211.powergrid.electricity.transformer.TransformerBlock;
import org.patryk3211.powergrid.electricity.transformer.TransformerBlockEntity;

import java.util.Optional;
import java.util.function.BiConsumer;

/**
 * Sibling of PowerGrid's TransformerMediumBlock (2x2 multiblock transformer), same four-part
 * layout and terminal placement, but with a far higher turns limit and thermal headroom - see
 * IndustrialTransformerBlockEntity for the single-block version's rationale. Assembled from four
 * IndustrialTransformerCoreBlocks via wrench, same as PowerGrid's own transformer_core -> ...
 * conversion (see IndustrialTransformerCoreBlock.locate2x2).
 */
public class IndustrialTransformerLargeBlock extends TransformerBlock implements IBE<IndustrialTransformerLargeBlockEntity> {
    public static final EnumProperty<Direction.Axis> HORIZONTAL_AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    public static final IntegerProperty PART = IntegerProperty.create("part", 0, 3);

    public static final TerminalBoundingBox TERMINAL_Z_1 = new TerminalBoundingBox(IDecoratedTerminal.CONNECTOR, 1, 14, 6, 5, 16, 10);
    public static final TerminalBoundingBox TERMINAL_Z_2 = new TerminalBoundingBox(IDecoratedTerminal.CONNECTOR, 11, 14, 6, 15, 16, 10);

    public static final TerminalBoundingBox TERMINAL_X_1 = TERMINAL_Z_1.rotateAroundY(Rotation.CLOCKWISE_90);
    public static final TerminalBoundingBox TERMINAL_X_2 = TERMINAL_Z_2.rotateAroundY(Rotation.CLOCKWISE_90);

    public static final VoxelShape SHAPE_Z_BOTTOM = box(2, 0, 0, 14, 16, 16);
    public static final VoxelShape SHAPE_X_BOTTOM = box(0, 0, 2, 16, 16, 14);

    public static final VoxelShape SHAPE_Z_TOP = Shapes.or(
            box(2, 0, 0, 14, 12, 16),
            TERMINAL_Z_1.getShape(),
            TERMINAL_Z_2.getShape()
    );
    public static final VoxelShape SHAPE_X_TOP = Shapes.or(
            box(0, 0, 2, 16, 12, 14),
            TERMINAL_X_1.getShape(),
            TERMINAL_X_2.getShape()
    );

    public IndustrialTransformerLargeBlock(Properties settings) {
        super(settings, 500);
        registerDefaultState(defaultBlockState().setValue(COILS, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(HORIZONTAL_AXIS, PART, COILS);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(HORIZONTAL_AXIS)) {
            case Z -> switch (state.getValue(PART)) {
                case 0, 1 -> SHAPE_Z_BOTTOM;
                case 2, 3 -> SHAPE_Z_TOP;
                default -> throw new IllegalStateException();
            };
            case X -> switch (state.getValue(PART)) {
                case 0, 1 -> SHAPE_X_BOTTOM;
                case 2, 3 -> SHAPE_X_TOP;
                default -> throw new IllegalStateException();
            };
            default -> throw new IllegalStateException();
        };
    }

    @Override
    public void destroy(LevelAccessor world, BlockPos pos, BlockState state) {
        super.destroy(world, pos, state);
        var axis = state.getValue(HORIZONTAL_AXIS);
        int x = 0;
        int y = 0;
        switch (state.getValue(PART)) {
            case 0 -> { x = 1; y = 1; }
            case 1 -> { x = -1; y = 1; }
            case 2 -> { x = 1; y = -1; }
            case 3 -> { x = -1; y = -1; }
        }
        world.destroyBlock(pos.relative(axis, x), true);
        world.destroyBlock(pos.relative(Direction.Axis.Y, y), true);
        world.destroyBlock(pos.relative(axis, x).relative(Direction.Axis.Y, y), true);
    }

    @Override
    public int terminalCount() {
        return 2;
    }

    @Override
    public ITerminalPlacement terminal(BlockState state, int index) {
        var part = state.getValue(PART);
        if (part == 0 || part == 1) {
            return null;
        }
        return switch (state.getValue(HORIZONTAL_AXIS)) {
            case Z -> switch (index) {
                case 0, 2 -> TERMINAL_Z_1;
                case 1, 3 -> TERMINAL_Z_2;
                default -> null;
            };
            case X -> switch (index) {
                case 0, 2 -> TERMINAL_X_1;
                case 1, 3 -> TERMINAL_X_2;
                default -> null;
            };
            default -> null;
        };
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
        var world = context.getLevel();
        var pos = context.getClickedPos();
        var player = context.getPlayer();
        if (world instanceof ServerLevel serverLevel) {
            var axis = state.getValue(HORIZONTAL_AXIS);
            int x = 0;
            int y = 0;
            switch (state.getValue(PART)) {
                case 0 -> { x = 1; y = 1; }
                case 1 -> { x = -1; y = 1; }
                case 2 -> { x = 1; y = -1; }
                case 3 -> { x = -1; y = -1; }
            }
            BiConsumer<Integer, Integer> processOffset = (offsetX, offsetY) -> {
                var offsetPos = pos.relative(axis, offsetX).relative(Direction.Axis.Y, offsetY);
                var offsetState = world.getBlockState(offsetPos);
                if (player != null && !player.isCreative()) {
                    Block.getDrops(offsetState, serverLevel, offsetPos, world.getBlockEntity(offsetPos), player, context.getItemInHand())
                            .forEach(itemStack -> player.getInventory().placeItemBackInInventory(itemStack));
                }
                offsetState.spawnAfterBreak(serverLevel, offsetPos, ItemStack.EMPTY, true);
                world.destroyBlock(offsetPos, false);
            };
            processOffset.accept(0, 0);
            processOffset.accept(x, 0);
            processOffset.accept(0, y);
            processOffset.accept(x, y);

            IWrenchable.playRemoveSound(world, pos);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public int terminalIndexAt(BlockState state, Vec3 pos) {
        var index = super.terminalIndexAt(state, pos);
        if (index >= 0 && state.getValue(PART) == 3) {
            return index + 2;
        }
        return index;
    }

    @Override
    public Optional<TransformerBlockEntity> getBlockEntity(Level world, BlockPos pos, BlockState state) {
        var axis = state.getValue(HORIZONTAL_AXIS);
        var bePos = switch (state.getValue(PART)) {
            case 0 -> pos;
            case 1 -> pos.relative(axis, -1);
            case 2 -> pos.relative(Direction.Axis.Y, -1);
            case 3 -> pos.relative(axis, -1).relative(Direction.Axis.Y, -1);
            default -> throw new IllegalStateException();
        };
        return Optional.ofNullable(getBlockEntity(world, bePos));
    }

    @Override
    protected boolean isInitiator(BlockPos pos, BlockState state, BlockPos initiator) {
        int y, x;
        switch (state.getValue(PART)) {
            case 0 -> { x = 1; y = 1; }
            case 1 -> { x = -1; y = 1; }
            case 2 -> { x = 1; y = 0; }
            case 3 -> { x = -1; y = 0; }
            default -> throw new IllegalStateException();
        }
        var p1 = pos.relative(Direction.Axis.Y, y);
        var p2 = p1.relative(state.getValue(HORIZONTAL_AXIS), x);
        return initiator.equals(p1) || initiator.equals(p2);
    }

    public static boolean updateShapeVerifyPart(int offsetX, int offsetY, BlockPos pos, BlockPos neighborPos, BlockState state, LevelAccessor level) {
        var axis = state.getValue(HORIZONTAL_AXIS);
        var offsetPos = pos.relative(axis, offsetX).relative(Direction.Axis.Y, offsetY);
        if (!neighborPos.equals(offsetPos))
            return true;
        var offsetState = level.getBlockState(offsetPos);
        if (!offsetState.is(state.getBlock()))
            return false;
        int part = state.getValue(PART);
        int expectPart = part;
        if (offsetX > 0)
            expectPart |= 1;
        else if (offsetX < 0)
            expectPart &= ~1;
        if (offsetY > 0)
            expectPart |= 2;
        else if (offsetY < 0)
            expectPart &= ~2;
        return offsetState.getValue(HORIZONTAL_AXIS) == axis && offsetState.getValue(PART) == expectPart;
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        int x = 0;
        int y = 0;
        switch (state.getValue(PART)) {
            case 0 -> { x = 1; y = 1; }
            case 1 -> { x = -1; y = 1; }
            case 2 -> { x = 1; y = -1; }
            case 3 -> { x = -1; y = -1; }
        }
        if (updateShapeVerifyPart(x, 0, pos, neighborPos, state, level)
                && updateShapeVerifyPart(0, y, pos, neighborPos, state, level))
            return state;
        return Blocks.AIR.defaultBlockState();
    }

    @Override
    public Class<IndustrialTransformerLargeBlockEntity> getBlockEntityClass() {
        return IndustrialTransformerLargeBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends IndustrialTransformerLargeBlockEntity> getBlockEntityType() {
        return IndustrialGrid.INDUSTRIAL_TRANSFORMER_LARGE_BE.get();
    }

    @Override
    public boolean accepts(ItemStack wireStack) {
        return true;
    }
}
