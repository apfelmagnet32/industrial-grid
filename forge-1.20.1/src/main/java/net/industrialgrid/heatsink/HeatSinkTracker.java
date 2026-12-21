package net.industrialgrid.heatsink;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Tracks every placed Industrial Heat Sink per level. Used by ThermalBehaviourMixin to check,
 * for any PowerGrid device about to overheat, whether a heat sink is nearby - keyed by Level
 * (not dimension id) in a WeakHashMap so entries are naturally dropped when a level unloads,
 * without needing to listen for world-unload events ourselves.
 */
public class HeatSinkTracker {
    private static final Map<Level, Set<BlockPos>> HEAT_SINKS = new WeakHashMap<>();

    public static void register(Level level, BlockPos pos) {
        HEAT_SINKS.computeIfAbsent(level, l -> new HashSet<>()).add(pos.immutable());
    }

    public static void unregister(Level level, BlockPos pos) {
        var set = HEAT_SINKS.get(level);
        if (set != null) {
            set.remove(pos);
            if (set.isEmpty()) {
                HEAT_SINKS.remove(level);
            }
        }
    }

    public static boolean isNear(Level level, BlockPos pos, int radius) {
        var set = HEAT_SINKS.get(level);
        if (set == null || set.isEmpty()) {
            return false;
        }
        long radiusSq = (long) radius * radius;
        for (BlockPos sink : set) {
            if (sink.distSqr(pos) <= radiusSq) {
                return true;
            }
        }
        return false;
    }
}
