# Changelog

## 0.1alpha-lakuna.1

- Ported GoldRushChicken 0.1alpha to Paper 1.21.1 (Java 21, api-version 1.21).
- Custom NMS entities/PathfinderGoals (1.12) reimplemented with vanilla Chicken/WitherSkeleton marked via PersistentDataContainer plus scheduler tasks and the Paper Pathfinder API; NMSUtils and the PathfinderGoal classes were removed. Seeds are WHEAT_SEEDS, pumpkin helmet is CARVED_PUMPKIN, ore scan radius is 16 (was 60) and includes deepslate ores. Console use of /grc and /grd now reports player-only instead of crashing. Chicken bag/storage config format kept.
- License text bundled into the jar.
