package net.industrialgrid.heatsink;

import net.industrialgrid.IndustrialGrid;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Plain block, no PowerGrid electrical machinery - placing one makes every PowerGrid device
 * with a ThermalBehaviour (ours and PowerGrid's own) within a 3-block radius immune to
 * overheating/exploding, via ThermalBehaviourMixin checking HeatSinkTracker.
 */
public class IndustrialHeatSinkBlock extends Block implements EntityBlock {
    public IndustrialHeatSinkBlock(Properties properties) {
        super(properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new IndustrialHeatSinkBlockEntity(IndustrialGrid.INDUSTRIAL_HEAT_SINK_BE.get(), pos, state);
    }
}
