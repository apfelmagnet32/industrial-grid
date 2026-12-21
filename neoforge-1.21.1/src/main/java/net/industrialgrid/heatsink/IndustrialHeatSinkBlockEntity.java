package net.industrialgrid.heatsink;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * No electrical behaviour of its own - just registers/unregisters its position in the
 * HeatSinkTracker for ThermalBehaviourMixin to query. onLoad()/setRemoved() cover both normal
 * placement/breaking and a server restart with the block already in a loaded chunk.
 */
public class IndustrialHeatSinkBlockEntity extends BlockEntity {
    public IndustrialHeatSinkBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null) {
            HeatSinkTracker.register(level, getBlockPos());
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level != null) {
            HeatSinkTracker.unregister(level, getBlockPos());
        }
    }
}
