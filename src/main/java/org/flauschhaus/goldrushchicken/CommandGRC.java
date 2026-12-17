package org.flauschhaus.goldrushchicken;
import org.bukkit.Location;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
public class CommandGRC implements CommandExecutor {
    @Override public boolean onCommand(CommandSender sender, org.bukkit.command.Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) { sender.sendMessage("Only players can use /grc"); return true; }
        Location location = player.getLocation().add(1.0, 0.0, 0.0);
        sender.sendMessage(GoldRushChicken.spawn(location, null, player.getWorld()) ? "Spawning gold rush chicken..." : "Spawning gold rush chicken failed :(");
        return true;
    }
}
