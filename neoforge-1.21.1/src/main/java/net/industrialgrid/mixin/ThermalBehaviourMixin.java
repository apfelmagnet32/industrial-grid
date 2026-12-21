package net.industrialgrid.mixin;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.industrialgrid.heatsink.HeatSinkTracker;
import org.patryk3211.powergrid.electricity.base.ThermalBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Makes every PowerGrid device with a ThermalBehaviour - ours and PowerGrid's own (resistors,
 * generators, batteries, wires, transformers, etc.) - immune to overheating while an Industrial
 * Heat Sink is within range. Clamps the temperature field below the overheat threshold at the
 * start of every tick, so isOverheated() never returns true and the explosion/destroy logic
 * further down in tick() never runs.
 */
@Mixin(value = ThermalBehaviour.class, remap = false)
public abstract class ThermalBehaviourMixin extends BlockEntityBehaviour {
    private static final float SAFETY_MARGIN = 20.0f;
    private static final int RADIUS = 3;

    @Shadow
    private float temperature;

    @Shadow
    private float overheatTemperature;

    public ThermalBehaviourMixin(SmartBlockEntity be) {
        super(be);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void industrialgrid$suppressOverheat(CallbackInfo ci) {
        float safeTemperature = overheatTemperature - SAFETY_MARGIN;
        if (temperature < safeTemperature) {
            return;
        }
        var world = getWorld();
        if (world == null) {
            return;
        }
        var pos = getPos();
        if (pos == null) {
            return;
        }
        if (HeatSinkTracker.isNear(world, pos, RADIUS)) {
            temperature = safeTemperature;
        }
    }
}
