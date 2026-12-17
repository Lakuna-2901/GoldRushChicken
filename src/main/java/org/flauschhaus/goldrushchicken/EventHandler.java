package org.flauschhaus.goldrushchicken;
import org.bukkit.entity.Chicken;
import org.bukkit.entity.WitherSkeleton;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
public class EventHandler implements Listener {
    @org.bukkit.event.EventHandler
    public void onOpenChickenChest(PlayerInteractEntityEvent event) {
        if (event.getHand() == EquipmentSlot.HAND) return;
        if (Plugin.isChicken(event.getRightClicked())) {
            event.setCancelled(true);
            event.getPlayer().openInventory(Plugin.bagFor(event.getRightClicked().getUniqueId()));
        }
    }
    @org.bukkit.event.EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        if (Plugin.isChicken(event.getEntity())) {
            org.bukkit.inventory.Inventory bag = Plugin.bags.remove(event.getEntity().getUniqueId());
            Plugin.diggaOf.remove(event.getEntity().getUniqueId());
            if (bag != null) for (ItemStack item : bag.getStorageContents())
                if (item != null) event.getDrops().add(item);
        }
        if (event.getEntity() instanceof WitherSkeleton && Plugin.isDigger(event.getEntity()))
            SkeletalDigger.forget(event.getEntity().getUniqueId());
    }
    @org.bukkit.event.EventHandler
    public void onPickupItems(EntityPickupItemEvent event) {
        if (event.getEntity() instanceof Chicken && Plugin.isChicken(event.getEntity())) {
            Plugin.logger.info("Picked up: " + event.getItem().getItemStack().getType()
                    + "(" + event.getItem().getItemStack().getAmount() + ")");
            Plugin.bagFor(event.getEntity().getUniqueId()).addItem(event.getItem().getItemStack());
            event.getItem().remove();
            event.setCancelled(true);
        }
    }
}
