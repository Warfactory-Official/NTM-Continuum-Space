# Changelog

Each release has a `## <version>` section; the release workflow uploads only the section matching
`mod.version` in gradle.properties.

## 1.0.7

Requires Golem Core 1.0.10 and NTM - Continuum 1.0.10. If you use GemRender, install 0.2.2 or later.

### Added

- Minecraft 1.21.11 support on NeoForge and Fabric.
- Addons can register planets and moons with `CelestialBodies.register`, including their orbit, gravity, clock
  and default traits (GitHub issue 15).

### Changed

- Celestial rain and thunder pause when the weather cycle gamerule is disabled. Manual weather commands still
  work, and clearing weather without a duration uses the normal clear-weather interval (GitHub issue 14).
- Harness scenarios declare their loader and mod requirements and share setup through the harness helpers.

### Fixed

- On Minecraft 1.21.11, each celestial body's sky follows its own clock.
- On versions before 26.1, terrain stays visible at sunset on airless bodies.
- Cast and welded iridium plates both show the molten iridium tint.

## 1.0.6

Requires Golem Core 1.0.9 and NTM - Continuum 1.0.9. Use GemRender 0.2.1; older versions are refused, as
0.2.0 can crash at startup on 1.20.1 Forge next to other mods that change entity rendering.

Follows hbm-space's "nineeleven" release (1.7 X5911, was X5853).

### Added
- Anti-satellite platforms show on planets' skies as a red point, and while held as an orbit preview.
- LBSM's simple crafting makes nickel plates, stainless steel plates and zinc wire, as in hbm-space.

### Changed
- Nickel and stainless steel plates sit in 1.7's new order in the press and anvil lists.
- Anti-satellite platforms and missiles are listed after the laboratory modules in the missile tab.
- Private fields and methods of Space's extendable classes are protected, so other addons can subclass and override them.

### Fixed
- Welded stainless steel plates could not be made in the plasma forge: the recipe asked for an item that does not exist.
- Hoppers no longer reach into the rocket assembly machine and the station launcher, as in 1.7. They could pull out the
  drives shown there, which are copies.
- A modified client can no longer link a transporter to a pad that is not on the linker in its hand.

## 1.0.5

Requires Golem Core 1.0.8 and NTM - Continuum 1.0.8. Use GemRender 0.2.0; older versions are refused.

### Added
- Bedrock ore fragments Space adds craft nine to one into their dust or ingot, as in hbm-space (issue 12).
- Worlds from Reinhardt's NeoForge port convert on 1.21.1 NeoForge with NTM - Continuum 1.0.8's importer: its planets
  move to Space's, with their environments, Dyson swarms, invasions, stations and celestial ores. Install NTM: Space
  before opening such a world; without it the importer refuses worlds that have space content.
- The mod icon shows on newer NeoForge versions too.

### Changed
- Planets and orbit are 320 blocks tall (y 0 to 319, was 256), as in NTM - Next. Terrain is unchanged; existing
  worlds keep their chunks and can build above y 256 (issue 13).
- The planet view, sky thinning and reentry flames start higher in worlds taller than vanilla, such as Lithosphere's
  (issue 11).
- DE: Space world import follows DE: Space 0.1.0-beta.6-hotfix (with NTM - Continuum 1.0.8's DE beta.16 import). An
  HTR-F4 placed in a DE: Space world is refunded as its steel, and its item is kept aside.

## 1.0.4

Requires Golem Core 1.0.7 and NTM - Continuum 1.0.7. Use GemRender 0.1.22; older versions are refused. Fabric needs
Fabric Loader 0.20.1, and on 1.20.1 Fabric the client needs Indium (with Sodium).

Follows hbm-space X5853 (was X5778).

### Added
- The Ancient Root on Laythe, with its planks, liquefaction and ashpit uses.
- The Space Laboratory satellite (28 t, too heavy to launch by hand).
- Ammonia terraforms Duna sands.
- Gas released from tanks, drains and machines joins a body's atmosphere, as in hbm-space.
- Bread sent through a teleporter turns into slime, as in hbm-space.
- A mod logo in the mod list.

### Changed
- Every Space machine connects at hbm-space X5853's ports, cell for cell.
- The docking port takes hydrazine whenever it is in orbit, and the station launcher and launch pad take fuel for their
  set tanks without a rocket loaded.
- The complex capacitor is decorative, as in NTM - Continuum; placed ones lose their charge.
- The electrolyser has no extra side ports and the fluid barrel no longer ruptures or makes an antimatter blast.
- The relay satellite assembly recipe makes the radar relay, as hbm-space does.
- Schrabidic acid, mercury, alkyl bromide and CCl are no longer in `#minecraft:water`, which other mods read as real
  water; they still behave as water in the world (NTM - Continuum issue 237, through Golem Core 1.0.7).
- DE: Space world import follows DE: Space 0.1.0-beta.5 (with NTM - Continuum 1.0.7's DE beta.15 import).

### Removed
- The HTR-F4 thruster; placed ones disappear.

### Fixed
- On 1.20.1 Forge the orbital station port recipe showed "0x air" for its glass (issue 10; the fix is in NTM - Continuum,
  which now fills `c:glass_blocks/colorless`).
- Double-clicking items in the rocket assembly and station launcher could duplicate a drive from their drive slots.

## 1.0.3

Requires Golem Core 1.0.6 and NTM - Continuum 1.0.6. The 26.1 NeoForge jar accepts NeoForge 26.1.2.114 again.

### Added
- German, French, Italian, Japanese, Polish, Portuguese, Russian, Ukrainian and Chinese translations.
- Other mods' energy cables connect to Space machines, the Dyson launcher and complex capacitor included (NTM -
  Continuum 1.0.6).
- Bobmazon sells the Teto, Miku, Neru and FAT TETO plushies, as hbm-space does (NTM - Continuum issue 179).
- Space's death messages name the killer when there is one.

### Fixed
- The HTR-F NEO got no plasma from a torus it touched; its plasma end takes power and coolant again, and the station
  computer reads its plasma.
- Thrusters other than the xenon thruster lost their model or some blocks when placed onto a Sable ship (fixed in NTM -
  Continuum 1.0.6 and Golem Core 1.0.6).

## 1.0.2

Requires Golem Core 1.0.5 and NTM - Continuum 1.0.5.

### Added
- Generated item tags for Space items (the NTM - Continuum categories, plus `hbm:hazardous/neutron`).

### Changed
- With Particle Rain or Pretty Rain installed, the overworld's rain is left to them; other bodies keep Space's weather
  (NTM - Continuum issue 116).
- The Dyson TU converter gives heat only from its two top cells, as heat consumers now ask the machine where its heat is.

### Fixed
- The air vent and air scrubber crashed 1.21.1 Fabric and 1.20.1 with an `AbstractMethodError` (issues 4, 5; NTM -
  Continuum issue 164).
- The glitch hazard tooltip could crash the game when the creative search or JEI built tooltips off the main thread,
  for example with C2ME (issue 4).
- A boarded rocket launched at once without waiting for jump (issue 8).
- The pilot floated beside the capsule in third person during transfer (issue 8, fixed in Golem Core 1.0.5).
- Crops and Duna ores drew on black or blue squares on legacy Fabric, and tinted items were grey on 1.21.1 and 1.20.1
  (issue 8; NTM - Continuum issue 157).
- Neutron-activated items re-equipped in hand every tick (issue 6, fixed in NTM - Continuum 1.0.5).
- The ore slopper's recipe listed every bedrock ore in one row; it shows one row per body (issue 7). The patrol drone
  was listed twice in NTM - Continuum's machines tab, which crashed the NeoForge creative inventory and dropped the tab
  from JEI (issue 7).
- The Mun and Thatmo biome names were missing (NTM - Continuum issue 108).
- Space's sun, planets and skyboxes vanished under shader packs on 1.20.1 and 1.21.1 (fixed in Golem Core 1.0.5).

## 1.0.1

Requires Golem Core 1.0.4 and NTM - Continuum 1.0.4.

### Fixed
- Vacuum and toxic-atmosphere damage knocked players around in a random direction (GitHub issue 1).
- The skybox's planet crescents cost a large part of each frame; they draw in one pass, with the same pixels (GitHub
  issue 2).
- The condenser and Leviathan item icons were invisible below 26.1 (fixed in NTM - Continuum 1.0.4).

## 1.0.0

First release of **NTM: Space**, the space addon for NTM - Continuum.

Requires Golem Core 1.0.3 and NTM - Continuum 1.0.3.
