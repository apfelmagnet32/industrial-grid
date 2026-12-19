package net.industrialgrid.transformer;

import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.patryk3211.powergrid.electricity.base.ITerminalPlacement;
import org.patryk3211.powergrid.electricity.base.ThermalBehaviour;
import org.patryk3211.powergrid.electricity.transformer.TransformerBlock;
import org.patryk3211.powergrid.electricity.transformer.TransformerBlockEntity;

import java.util.List;
import java.util.Optional;

/**
 * Sibling of PowerGrid's TransformerMediumBlockEntity - see IndustrialTransformerLargeBlock for
 * the multiblock layout and IndustrialTransformerBlockEntity for why the ratings are so much
 * higher than PowerGrid's own transformers.
 */
public class IndustrialTransformerLargeBlockEntity extends TransformerBlockEntity {
    public IndustrialTransformerLargeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public boolean isMain() {
        return getBlockState().getValue(IndustrialTransformerLargeBlock.PART) == 0;
    }

    public Optional<IndustrialTransformerLargeBlockEntity> getMain() {
        if (isMain())
            return Optional.of(this);
        return ((IndustrialTransformerLargeBlock) getBlockState().getBlock()).getBlockEntity(level, worldPosition, getBlockState())
                .map(be -> (IndustrialTransformerLargeBlockEntity) be);
    }

    @Override
    public double coreAl() {
        return 10.0;
    }

    @Override
    public double couplingFactor() {
        return 0.99999;
    }

    @Override
    public @Nullable ThermalBehaviour specifyThermalBehaviour() {
        var b = super.specifyThermalBehaviour();
        if (b != null) {
            if (isMain()) {
                b.overheatCallback(() -> {
                    var axis = getBlockState().getValue(IndustrialTransformerLargeBlock.HORIZONTAL_AXIS);
                    assert level != null;
                    level.destroyBlock(worldPosition, false);
                    level.destroyBlock(worldPosition.relative(axis, 1), false);
                    level.destroyBlock(worldPosition.above(), false);
                    level.destroyBlock(worldPosition.relative(axis, 1).above(), false);
                });
            } else {
                b.behaviourFlags(ThermalBehaviour.OVERHEAT_PARTICLES);
            }
        }
        return b;
    }

    private void updateState(BlockPos pos, int coils) {
        var state = level.getBlockState(pos);
        level.setBlockAndUpdate(pos, state.setValue(TransformerBlock.COILS, coils));
    }

    @Override
    public void updateCoilBlockState() {
        int coilCount = secondaryCoil.isDefined() ? 2 : primaryCoil.isDefined() ? 1 : 0;

        var axis = getBlockState().getValue(IndustrialTransformerLargeBlock.HORIZONTAL_AXIS);
        updateState(worldPosition, coilCount);
        updateState(worldPosition.relative(axis, 1), coilCount);
        updateState(worldPosition.relative(Direction.Axis.Y, 1), coilCount);
        updateState(worldPosition.relative(axis, 1).relative(Direction.Axis.Y, 1), coilCount);
    }

    @Override
    public void tick() {
        if (isMain()) {
            super.tick();
        } else if (thermalBehaviour != null) {
            getMain().ifPresent(be -> thermalBehaviour.track(be.thermalBehaviour));
            thermalBehaviour.tick();
        }
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        if (isMain()) {
            super.addBehaviours(behaviours);
        } else {
            thermalBehaviour = specifyThermalBehaviour();
            if (thermalBehaviour != null) {
                behaviours.add(thermalBehaviour);
            }
        }
    }

    @Override
    public ITerminalPlacement connectedTerminal(BlockState state, int index) {
        if (isMain())
            return super.connectedTerminal(state, index);
        return getMain().map(be -> be.connectedTerminal(state, index)).orElse(null);
    }

    @Override
    protected int connectedTerminalIndex(int index) {
        if (isMain())
            return super.connectedTerminalIndex(index);
        return getMain().map(be -> be.connectedTerminalIndex(index)).orElse(-1);
    }

    @Override
    public @NotNull BlockPos connectedTerminalPosition(BlockPos pos, BlockState state, int index) {
        int part = state.getValue(IndustrialTransformerLargeBlock.PART);
        var axis = state.getValue(IndustrialTransformerLargeBlock.HORIZONTAL_AXIS);
        int offset = switch (connectedTerminalIndex(index)) {
            case 0, 1 -> part == 2 ? 0 : -1;
            case 2, 3 -> part == 3 ? 0 : 1;
            default -> 0;
        };
        return pos.relative(axis, offset);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        if (isMain())
            return super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return getMain().map(be -> be.addToGoggleTooltip(tooltip, isPlayerSneaking)).orElse(false);
    }
}
