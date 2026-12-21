package net.industrialgrid.compat.cc;

import dan200.computercraft.api.peripheral.PeripheralCapability;
import net.industrialgrid.IndustrialGrid;
import net.industrialgrid.compat.cc.gauges.CurrentGaugePeripheral;
import net.industrialgrid.compat.cc.gauges.PowerGaugePeripheral;
import net.industrialgrid.compat.cc.gauges.VoltageGaugePeripheral;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Sibling of PowerGrid's own CCBridge - registers our gauges as CC: Tweaked peripherals the same
 * way PowerGrid registers its own (confirmed against PowerGrid's source).
 */
public class CCBridge {
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                PeripheralCapability.get(),
                IndustrialGrid.HIGH_VOLTAGE_GAUGE_BE.get(),
                (be, direction) -> VoltageGaugePeripheral.of(be)
        );
        event.registerBlockEntity(
                PeripheralCapability.get(),
                IndustrialGrid.HIGH_CURRENT_GAUGE_BE.get(),
                (be, direction) -> CurrentGaugePeripheral.of(be)
        );
        event.registerBlockEntity(
                PeripheralCapability.get(),
                IndustrialGrid.HIGH_POWER_GAUGE_BE.get(),
                (be, direction) -> PowerGaugePeripheral.of(be)
        );
    }
}
