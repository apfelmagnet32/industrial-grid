package net.industrialgrid.transformer;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import net.industrialgrid.IndustrialGrid;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Sibling of PowerGrid's TransformerCoreBlock. Placed as an inert block; right-clicking it with a
 * wrench (Create's IWrenchable dispatch) assembles it in place into the real
 * IndustrialTransformerBlock, exactly like PowerGrid's own transformer_core -> transformer_small
 * conversion. If four cores form a 2x2 square, they assemble into the IndustrialTransformerLarge
 * multiblock instead, same as PowerGrid's transformer_core -> transformer_medium conversion.
 */
public class IndustrialTransformerCoreBlock extends Block implements IWrenchable {
    public IndustrialTransformerCoreBlock(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        BlockPos pos = context.getClickedPos();
        Level world = context.getLevel();
        if (!locate2x2(world, pos, Direction.SOUTH) && !locate2x2(world, pos, Direction.EAST)) {
            if (!world.isClientSide) {
                BlockState transformerState = IndustrialGrid.INDUSTRIAL_TRANSFORMER.get().defaultBlockState()
                        .setValue(IndustrialTransformerBlock.HORIZONTAL_AXIS, context.getHorizontalDirection().getClockWise().getAxis());
                world.setBlockAndUpdate(pos, transformerState);
            }
        }
        IWrenchable.playRotateSound(world, pos);
        return InteractionResult.SUCCESS;
    }

    private boolean locate2x2(Level level, BlockPos pos, Direction dir) {
        int[] blockMask = new int[3 * 3];

        for (int x = -1; x <= 1; ++x) {
            for (int y = -1; y <= 1; ++y) {
                var i = x + 1;
                var j = y + 1;
                var oPos = pos.relative(dir, x).relative(Direction.UP, y);
                if (level.getBlockState(oPos).is(this)) {
                    blockMask[i + j * 3] = 1;
                }
            }
        }

        for (int x = -1; x < 1; ++x) {
            for (int y = -1; y < 1; ++y) {
                var i = x + 1;
                var j = y + 1;
                if (blockMask[i + j * 3] != 0
                        && blockMask[i + 1 + j * 3] != 0
                        && blockMask[i + (j + 1) * 3] != 0
                        && blockMask[i + 1 + (j + 1) * 3] != 0) {
                    if (!level.isClientSide) {
                        var largeState = IndustrialGrid.INDUSTRIAL_TRANSFORMER_LARGE.get().defaultBlockState()
                                .setValue(IndustrialTransformerLargeBlock.HORIZONTAL_AXIS, dir.getAxis());
                        level.setBlockAndUpdate(pos.relative(dir, x).relative(Direction.UP, y),
                                largeState.setValue(IndustrialTransformerLargeBlock.PART, 0));
                        level.setBlockAndUpdate(pos.relative(dir, x + 1).relative(Direction.UP, y),
                                largeState.setValue(IndustrialTransformerLargeBlock.PART, 1));
                        level.setBlockAndUpdate(pos.relative(dir, x).relative(Direction.UP, y + 1),
                                largeState.setValue(IndustrialTransformerLargeBlock.PART, 2));
                        level.setBlockAndUpdate(pos.relative(dir, x + 1).relative(Direction.UP, y + 1),
                                largeState.setValue(IndustrialTransformerLargeBlock.PART, 3));
                    }
                    return true;
                }
            }
        }

        return false;
    }
}
