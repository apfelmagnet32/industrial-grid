# Industrial Grid v1.0.2

## Added

- **Industrial Heat Sink** — a new block that makes every PowerGrid device
  with a temperature (ours and Power Grid's own: resistors, generators,
  batteries, wires, transformers, etc.) immune to overheating and
  exploding within a 3-block radius. Implemented with a small Mixin into
  Power Grid's own `ThermalBehaviour` class, since this needed to affect
  devices this mod doesn't own, not just our own siblings. Crafted from
  5x Netherite Scrap and 4x Weathered Copper Block in a 3x3 pattern
  (scrap in the corners/center, copper on the edges).

- **CC: Tweaked peripheral support for the gauges**: the High-Voltage,
  High-Current and High-Power Gauges can now be used as CC: Tweaked
  peripherals (`industrialgrid_voltage_gauge`, `industrialgrid_current_gauge`,
  `industrialgrid_power_gauge`), exactly like Power Grid's own gauges.
  Exposes `getValue()`, `maxRange()`, `rangePercentage()` plus a
  type-specific `voltage()`/`current()`/`power()` function. Only active
  when CC: Tweaked is installed; no hard dependency.

- **Industrial Transformer** — a sibling of Power Grid's own Transformer
  block, built for players pushing extreme voltages. Power Grid's stock
  transformer is capped at 60 turns per coil and only 1,000 W / 4.0 kg of
  thermal headroom, so it overheats and explodes long before it can step up
  to voltages anywhere near 1,000,000 V. The Industrial Transformer uses the
  same coil-winding mechanic (right-click with a wire to set turns, same
  turns-ratio physics) but allows up to 250 turns per coil, a near-ideal
  coupling factor to minimize heat loss, and vastly more thermal headroom,
  so it survives producing extreme voltages.
- The Industrial Transformer is now obtained the same way Power Grid's own
  transformers are: crafting it gives an **Industrial Transformer Core**,
  which you place like a normal block and then right-click with a
  **wrench** to assemble it in place into the real Industrial Transformer.
  Breaking an assembled Industrial Transformer drops the core again.
- **Industrial Transformer (Large)** — a 2x2 multiblock sibling of Power
  Grid's own Transformer Medium, for even bigger setups. Place four
  Industrial Transformer Cores in a 2x2 square and wrench any one of them
  to assemble the whole structure at once, exactly like Power Grid's own
  transformer_core -> transformer_medium conversion. It allows up to
  500 turns per coil and far more thermal headroom than the single-block
  Industrial Transformer. Sneak-wrench to disassemble it back into four
  cores.

## Fixed

- **Game freezing when opening the coil-winding screen** on an Industrial
  Transformer: the coupling factor (0.999999) was so close to ideal that
  the resulting stray inductance was near-zero, which made Power Grid's
  circuit solver numerically unstable and extremely slow to converge.
  Lowered the coupling factor to 0.9999 (still far better than Power
  Grid's stock transformers).
- **Coil-winding screen rendering off-screen / far too large**: Power
  Grid's winding UI (`ValueSettingsScreen`) sizes its tick bar directly
  from the block's maximum turns count — `valueBarWidth` grows by
  roughly 1 pixel per turn once the max exceeds 128 — so any limit in the
  thousands or millions blew the window far past the screen bounds, even
  at GUI Scale 1. Reduced the turns limit to 250 (single-block) / 500
  (Large) — still noticeably more than Power Grid's own 60 / 240 — which
  keeps the winding screen a normal, on-screen size.
- **Industrial Transformer (Large) reading 0 V even with a properly wired
  secondary circuit**: its `coreAl` value (an inductance-per-turn²
  constant) was set to 1e-4, roughly five orders of magnitude smaller
  than Power Grid's own default for its medium transformer (10.0) and
  small transformer (1.5). That made the transformer's effective
  inductance negligible, breaking the step-up physics instead of just
  minimizing loss. Set `coreAl` to match Power Grid's own real defaults
  (1.5 for the single-block Industrial Transformer, 10.0 for Large), and
  the coupling factor to Power Grid's real 0.99999 for the Large
  transformer (0.9999 stays on the single-block one).
- **Industrial Transformer (Large) showing warped/garbled geometry**: the
  blockstate referenced the wrong model for 3 of its 4 positions (all
  four parts were using near-identical model/rotation combinations) and
  applied the coil overlays to the wrong parts entirely. Rebuilt the
  blockstate to exactly match Power Grid's own
  `transformerMedium()` data generator (verified against its source):
  each of the 4 parts now uses its correct `medium_bottom` /
  `medium_bottom_1` / `medium_top` / `medium_top_1` model with the right
  rotation per axis, and the coil overlays (`medium_coil1` on the bottom
  parts, `medium_coil2` on the top parts) are applied to the correct
  parts with the correct 180°-flip for the mirrored half.
- **Dedicated servers crashing on load** (`Attempted to load class .../
  SoundInstance for invalid dist DEDICATED_SERVER`) as soon as an
  Industrial HV Switch block entity was created: its `makeSparkSound()`
  method references client-only sound classes but was missing the
  `@OnlyIn(Dist.CLIENT)` annotation that Power Grid's own identical
  method has, so NeoForge's/Forge's dist cleaner couldn't strip it on
  the server. Added the missing annotation.

---

# Industrial Grid v1.0.1

## Fixed

- **Invalid modId on NeoForge**: the mod failed to load with
  `InvalidModFileException: Invalid modId found : industrial-grid` because
  NeoForge does not allow hyphens in a mod id. Renamed the mod id/namespace
  from `industrial-grid` to `industrialgrid` everywhere (resource
  namespace, item/block ids, translation keys, `MOD_ID` constant). No
  gameplay changes.

---

# Industrial Grid v1.0.0

Addon for Create: Power Grid. Available for NeoForge 1.21.1 and Forge 1.20.1
(Power Grid 0.6.1).

## Added

- **Industrial Cable** — an armored wire that practically never overloads or
  burns out under any realistic current. Connects directly to every Power
  Grid device terminal, including ones normally restricted to "light wires"
  (Spark Gap, Creative Voltage Source).
- **High-Voltage Gauge** — measures up to 2,000,000 V, four switchable
  ranges (2 kV / 20 kV / 200 kV / 2000 kV).
- **High-Current Gauge** — measures up to 200,000,000 A, seven switchable
  ranges.
- **High-Power Gauge** — measures up to 200,000,000 W, five switchable
  ranges.
- **Industrial Breaker** — a kinetic (shaft-powered) circuit breaker with
  five fixed trip-current settings: 1,000 / 5,000 / 10,000 / 100,000 /
  1,000,000 A. Trips open instantly if the current through it exceeds the
  selected setting.
- **Industrial HV Switch** — a full two-part kinetic switch (charge via
  shaft, toggle via redstone pulse, arcs if opened under load), rated for
  1,000,000,000 A before it overheats and fails.

## Notes

- No source code from Power Grid is included; this mod only compiles
  against its public API and data-driven `wire_types` format.
- Power Grid and Create must be installed separately — neither is bundled.
- Licensed under the Use-Restriction-License (URL); see `LICENSE`.
