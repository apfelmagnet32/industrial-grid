package net.industrialgrid.compat.cc;

import dan200.computercraft.api.ForgeComputerCraftAPI;
import net.industrialgrid.IndustrialGrid;
import net.industrialgrid.compat.cc.gauges.CurrentGaugePeripheral;
import net.industrialgrid.compat.cc.gauges.PowerGaugePeripheral;
import net.industrialgrid.compat.cc.gauges.VoltageGaugePeripheral;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.util.LazyOptional;

/**
 * Sibling of PowerGrid's own CCBridge - registers our gauges as CC: Tweaked peripherals the same
 * way PowerGrid registers its own (confirmed against PowerGrid's source).
 */
public class CCBridge {
    public static void register() {
        ForgeComputerCraftAPI.registerPeripheralProvider((level, pos, side) -> {
            BlockEntity be = level.getBlockEntity(pos);
            if (be == null) return LazyOptional.empty();

            var type = be.getType();
            if (type == IndustrialGrid.HIGH_VOLTAGE_GAUGE_BE.get()) {
                return LazyOptional.of(() -> VoltageGaugePeripheral.of(be));
            } else if (type == IndustrialGrid.HIGH_CURRENT_GAUGE_BE.get()) {
                return LazyOptional.of(() -> CurrentGaugePeripheral.of(be));
            } else if (type == IndustrialGrid.HIGH_POWER_GAUGE_BE.get()) {
                return LazyOptional.of(() -> PowerGaugePeripheral.of(be));
            }
            return LazyOptional.empty();
        });
    }
}
