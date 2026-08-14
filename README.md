# Realistic Animal Genetics — WIP

NeoForge 1.21.1 mod. Punnett-square genetic trait system for Sheep, Chickens, Cows, Pigs, and Wolves.

## Status: Stage 1 of 3 complete

**Done:**
- Full Gradle/NeoForge MDK project scaffold (`build.gradle`, `settings.gradle`, `gradle.properties`, `neoforge.mods.toml`)
- `Species` / `Trait` / `TraitRegistry` — every trait you specified, per species, in dominance order
- `Genotype` — two-allele record with Punnett-square breeding (`Genotype.breed`) and phenotype resolution
- `RAGConfig` — every single trait gets its own configurable dominance-weight double (`config/rag-common.toml` after first run), so you can rebalance without touching code
- `RAGAttachments` — the NeoForge data attachment that stores each animal's `Genotype`
- `GeneticsEvents` — natural spawn groups share one random trait (like vanilla sheep wool colour), breeding draws one random allele from each parent
- All 73 of your texture files, copied into `src/main/resources/assets/rag/textures/entity/<species>/`

**Not done yet (Stage 2):**
- Hooking the entity renderers so the phenotype trait actually changes what texture displays in-game (custom `EntityRenderer`/layer per species, sheep sheared-variant handling, wolf angry/tame/wild state handling)
- Data generation / lang file / any in-game way to inspect an animal's genotype (e.g. right-click info, or a debug command)

**Stage 3:**
- Testing pass, and packaging.

## Important caveat before you build

I wrote `GeneticsEvents.java` using NeoForge's `MobSpawnEvent.FinalizeSpawn` and `BabyEntitySpawnEvent` from my
knowledge of NeoForge's event-bus conventions. This sandbox has no network access to
`maven.neoforged.net`, so I could not compile against the real NeoForge 1.21.1 jar to confirm those exact
class/method names and signatures still exist unchanged. **The first thing to do is run a build** (or open
the project in an IDE with the NeoForge dependency resolved) and fix any compile errors in
`GeneticsEvents.java` — the logic is right, only exact API names might need a small correction.

## Building

```
./gradlew build       # compile
./gradlew runClient   # launch a dev client with the mod loaded
```

## Project layout

```
src/main/java/com/rag/
  RAGMod.java                    - mod entry point
  genetics/
    Species.java                 - the 5 supported mob types
    Trait.java                   - one skin trait
    TraitRegistry.java           - all traits per species, dominance order
    Genotype.java                - two-allele record, breeding + phenotype logic
    RAGGroupData.java            - shared trait for a natural spawn group
    GeneticsEvents.java          - spawn + breeding event hooks
  config/
    RAGConfig.java                - per-trait dominance weight config
  registry/
    RAGAttachments.java           - Genotype data attachment
src/main/resources/
  assets/rag/textures/entity/<species>/*.png   - your provided textures
  META-INF/neoforge.mods.toml
  pack.mcmeta
```
