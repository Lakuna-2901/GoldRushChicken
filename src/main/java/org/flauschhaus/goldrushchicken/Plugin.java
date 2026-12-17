package org.flauschhaus.goldrushchicken;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Chicken;
import org.bukkit.entity.Entity;
import org.bukkit.entity.WitherSkeleton;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
/**
 * Paper 1.21.1 revival port. The 1.12 original registered custom NMS
 * entities (EntityChicken/EntitySkeletonWither subclasses with custom
 * PathfinderGoals). Modern Paper has no supported custom-entity
 * registration, so Goldie/Digga are now vanilla Chicken/WitherSkeleton
 * marked in their PersistentDataContainer, driven by scheduler tasks
 * using the Paper Pathfinder API. Behaviour (bag, seeds summon a digger,
 * digger mines toward ores, chicken follows) is preserved.
 */
public class Plugin extends JavaPlugin {
    static Logger logger;
    static Plugin plugin;
    static final Map<UUID, Inventory> bags = new HashMap<>();
    static final Map<UUID, UUID> diggaOf = new HashMap<>();
    public static NamespacedKey chickenKey, diggerKey;

    static boolean isChicken(Entity e) {
        return e instanceof Chicken && e.getPersistentDataContainer().has(chickenKey, PersistentDataType.BYTE);
    }
    static boolean isDigger(Entity e) {
        return e instanceof WitherSkeleton && e.getPersistentDataContainer().has(diggerKey, PersistentDataType.BYTE);
    }
    static Inventory bagFor(UUID uuid) {
        return bags.computeIfAbsent(uuid, id -> Bukkit.createInventory(new BagHolder(id), 9, "Chicken bag"));
    }
    static class BagHolder implements InventoryHolder {
        final UUID owner; BagHolder(UUID owner) { this.owner = owner; }
        @Override public Inventory getInventory() { return bags.get(owner); }
    }
    @Override public void onEnable() {
        logger = getLogger(); plugin = this;
        chickenKey = new NamespacedKey(this, "gold_rush_chicken");
        diggerKey = new NamespacedKey(this, "skeletal_digger");
        Storage.init(this);
        getCommand("grc").setExecutor(new CommandGRC());
        getCommand("grd").setExecutor(new CommandGRD());
        Storage.reset();
        while (Storage.readAndSpawn(this)) { }
        Storage.finish(this);
        getServer().getPluginManager().registerEvents(new EventHandler(), this);
        Bukkit.getScheduler().runTaskTimer(this, GoldRushChicken::tickAll, 20L, 20L);
        Bukkit.getScheduler().runTaskTimer(this, SkeletalDigger::tickAll, 10L, 10L);
    }
    @Override public void onDisable() {
        Storage.reset();
        for (UUID uuid : new java.util.ArrayList<>(bags.keySet())) {
            Entity e = Bukkit.getEntity(uuid);
            if (e instanceof Chicken chicken) {
                logger.info("Saving chicken " + uuid);
                ItemStack[] contents = bagFor(uuid).getStorageContents();
                Storage.add(chicken.getLocation(), contents, chicken.getWorld(), this);
                chicken.remove();
            }
        }
        bags.clear(); diggaOf.clear();
        Storage.finish(this);
    }
}
