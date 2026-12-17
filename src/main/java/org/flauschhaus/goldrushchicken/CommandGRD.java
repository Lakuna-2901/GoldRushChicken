package org.flauschhaus.goldrushchicken;
import org.bukkit.Location;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
public class CommandGRD implements CommandExecutor {
    @Override public boolean onCommand(CommandSender sender, org.bukkit.command.Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) { sender.sendMessage("Only players can use /grd"); return true; }
        Location location = player.getLocation().add(1.0, 0.0, 0.0);
        sender.sendMessage(SkeletalDigger.spawn(location, player.getWorld()) != null ? "Spawning skeletal digger..." : "Spawning skeletal digger failed :(");
        return true;
    }
}
