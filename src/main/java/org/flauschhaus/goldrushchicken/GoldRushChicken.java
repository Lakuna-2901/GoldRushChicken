package org.flauschhaus.goldrushchicken;
import java.util.Random;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Chicken;
import org.bukkit.entity.Entity;
import org.bukkit.entity.WitherSkeleton;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
public class GoldRushChicken {
    private static final Random RANDOM = new Random();
    static boolean spawn(Location location, ItemStack[] itemStacks, World world) {
        if (world == null || location == null) return false;
        location.setWorld(world);
        Chicken chicken = world.spawn(location, Chicken.class, c -> {
            c.setCustomName("Goldie"); c.setCustomNameVisible(true);
            c.setRemoveWhenFarAway(false); c.setCanPickupItems(true);
            c.getPersistentDataContainer().set(Plugin.chickenKey, PersistentDataType.BYTE, (byte) 1);
        });
        Plugin.logger.info("Spawning chicken at location: " + location.getX() + ", " + location.getY() + ", " + location.getZ());
        Inventory bag = Plugin.bagFor(chicken.getUniqueId());
        if (itemStacks != null) bag.setStorageContents(itemStacks);
        world.spawnParticle(Particle.HEART, chicken.getLocation().add(0, 0.5, 0), 7, 0.3, 0.3, 0.3, 0.02);
        return true;
    }
    /** Every second: summon a digger when seeds are in the bag, else follow it. */
    static void tickAll() {
        for (World world : Bukkit.getWorlds()) for (Chicken chicken : world.getEntitiesByClass(Chicken.class)) {
            if (!Plugin.isChicken(chicken) || chicken.isDead()) continue;
            java.util.UUID diggaId = Plugin.diggaOf.get(chicken.getUniqueId());
            Entity digga = diggaId == null ? null : Bukkit.getEntity(diggaId);
            if (digga == null || digga.isDead()) {
                Plugin.diggaOf.remove(chicken.getUniqueId());
                Inventory bag = Plugin.bagFor(chicken.getUniqueId());
                if (bag.contains(Material.WHEAT_SEEDS)) {
                    bag.removeItem(new ItemStack(Material.WHEAT_SEEDS, 1));
                    Location loc = chicken.getLocation().clone();
                    int dir = RANDOM.nextInt(4);
                    loc.add(dir == 0 ? 1 : dir == 1 ? -1 : 0, 0, dir == 2 ? 1 : dir == 3 ? -1 : 0);
                    WitherSkeleton spawned = SkeletalDigger.spawn(loc, world);
                    if (spawned != null) Plugin.diggaOf.put(chicken.getUniqueId(), spawned.getUniqueId());
                }
            } else if (digga.getLocation().getBlock().getType() != Material.LAVA) {
                chicken.getPathfinder().moveTo(digga.getLocation(), 2.0);
            }
        }
    }
}
