package org.flauschhaus.goldrushchicken;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.WitherSkeleton;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
public class SkeletalDigger {
    private static final Set<Material> ORES = Set.of(
        Material.DIAMOND_ORE, Material.DEEPSLATE_DIAMOND_ORE, Material.GOLD_ORE, Material.DEEPSLATE_GOLD_ORE,
        Material.LAPIS_ORE, Material.DEEPSLATE_LAPIS_ORE, Material.IRON_ORE, Material.DEEPSLATE_IRON_ORE,
        Material.COAL_ORE, Material.DEEPSLATE_COAL_ORE);
    private static final Map<UUID, Block> targets = new HashMap<>();
    private static final Map<UUID, Integer> stepCount = new HashMap<>();
    private static final Random RANDOM = new Random();
    private static final int SCAN_RADIUS = 16;

    static WitherSkeleton spawn(Location location, World world) {
        if (world == null || location == null) return null;
        location.setWorld(world);
        WitherSkeleton digger = world.spawn(location, WitherSkeleton.class, s -> {
            s.setCustomName("Digga"); s.setCustomNameVisible(true);
            s.setRemoveWhenFarAway(false);
            s.getEquipment().setItemInMainHand(new ItemStack(Material.DIAMOND_PICKAXE));
            s.getEquipment().setHelmet(new ItemStack(Material.CARVED_PUMPKIN));
            s.getEquipment().setItemInMainHandDropChance(0f);
            s.getEquipment().setHelmetDropChance(0f);
            s.getPersistentDataContainer().set(Plugin.diggerKey, PersistentDataType.BYTE, (byte) 1);
        });
        Plugin.logger.info("Spawning skeletal digger at location: " + location.getX() + ", " + location.getY() + ", " + location.getZ());
        world.spawnParticle(Particle.HEART, digger.getLocation().add(0, 1, 0), 7, 0.3, 0.5, 0.3, 0.02);
        return digger;
    }
    static void forget(UUID id) { targets.remove(id); stepCount.remove(id); }
    /** Every half second each digger takes one digging step toward the nearest ore. */
    static void tickAll() {
        for (World world : Bukkit.getWorlds()) for (WitherSkeleton digger : world.getEntitiesByClass(WitherSkeleton.class)) {
            if (!Plugin.isDigger(digger) || digger.isDead()) continue;
            digStep(digger);
        }
    }
    private static void digStep(WitherSkeleton digger) {
        Location loc = digger.getLocation();
        int steps = stepCount.merge(digger.getUniqueId(), 1, Integer::sum);
        Block target = targets.get(digger.getUniqueId());
        if (target != null && !ORES.contains(target.getType())) { targets.remove(digger.getUniqueId()); target = null; }
        if (target == null && steps % 4 == 0) {
            target = findNearestOre(loc);
            if (target != null) targets.put(digger.getUniqueId(), target);
        }
        int dx = 0, dy = 0, dz = 0;
        if (target != null) {
            dx = Integer.signum(target.getX() - loc.getBlockX());
            dy = Integer.signum(target.getY() - loc.getBlockY());
            dz = Integer.signum(target.getZ() - loc.getBlockZ());
            // Alternate horizontal and vertical progress like the original goal.
            if (steps % 2 == 0 && (dx != 0 || dz != 0)) dy = 0;
            else if (dy != 0) { dx = 0; dz = 0; }
            if (dx != 0) dz = 0;
        } else {
            // No ore in range: tunnel down/horizontally in a persistent direction.
            if (steps % 2 == 0) dy = -1;
            else { int dir = (steps / 32) % 4; dx = dir == 0 ? 1 : dir == 2 ? -1 : 0; dz = dir == 1 ? 1 : dir == 3 ? -1 : 0; }
        }
        int nx = loc.getBlockX() + dx, ny = loc.getBlockY() + dy, nz = loc.getBlockZ() + dz;
        if (ny <= loc.getWorld().getMinHeight() + 4) return;
        // Do not dig into lava.
        for (int y = ny; y <= ny + 2; y++)
            if (loc.getWorld().getBlockAt(nx, y, nz).getType() == Material.LAVA) return;
        ItemStack pickaxe = new ItemStack(Material.DIAMOND_PICKAXE);
        for (int y = ny + 2; y >= ny; y--) {
            Block block = loc.getWorld().getBlockAt(nx, y, nz);
            if (block.getType() != Material.AIR && block.getType() != Material.BEDROCK)
                block.breakNaturally(pickaxe);
        }
        // Torch for light, as the original addLight did.
        Block above = loc.getWorld().getBlockAt(nx, ny + 3, nz);
        Block feet = loc.getWorld().getBlockAt(nx, ny, nz);
        if (feet.getLightLevel() < 8 && above.getType() != Material.AIR
                && loc.getWorld().getBlockAt(nx, ny + 2, nz).getType() == Material.AIR)
            loc.getWorld().getBlockAt(nx, ny + 2, nz).setType(Material.TORCH);
        digger.getPathfinder().moveTo(new Location(loc.getWorld(), nx + 0.5, ny, nz + 0.5), 1.7);
    }
    private static Block findNearestOre(Location loc) {
        Block best = null; double bestDist = Double.MAX_VALUE;
        int cx = loc.getBlockX(), cy = loc.getBlockY(), cz = loc.getBlockZ();
        for (int x = cx - SCAN_RADIUS; x <= cx + SCAN_RADIUS; x++)
            for (int y = Math.max(loc.getWorld().getMinHeight(), cy - SCAN_RADIUS); y <= cy + SCAN_RADIUS; y++)
                for (int z = cz - SCAN_RADIUS; z <= cz + SCAN_RADIUS; z++) {
                    Block b = loc.getWorld().getBlockAt(x, y, z);
                    if (ORES.contains(b.getType())) {
                        double dist = b.getLocation().distanceSquared(loc);
                        if (dist < bestDist) { bestDist = dist; best = b; }
                    }
                }
        return best;
    }
}
