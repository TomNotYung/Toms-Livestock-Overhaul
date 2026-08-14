# Realistic Animal Genetics — WIP

NeoForge 1.21.1 mod. Punnett-square genetic trait system for Sheep, Chickens, Cows, Pigs, and Wolves.

## Status:

**Done:**
- `Species` / `Trait` / `TraitRegistry` — every trait you specified, per species, in dominance order
- `Genotype` — two-allele record with Punnett-square breeding (`Genotype.breed`) and phenotype resolution
- `RAGConfig` — every single trait gets its own configurable dominance-weight double (`config/rag-common.toml` after first run), so you can rebalance without touching code
- `RAGAttachments` — the NeoForge data attachment that stores each animal's `Genotype`
- `GeneticsEvents` — natural spawn groups share one random trait (like vanilla sheep wool colour), breeding draws one random allele from each parent
- All 73 of your texture files, copied into `src/main/resources/assets/rag/textures/entity/<species>/`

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
  assets/rag/textures/entity/<species>/*.png
  META-INF/neoforge.mods.toml
  pack.mcmeta
```
