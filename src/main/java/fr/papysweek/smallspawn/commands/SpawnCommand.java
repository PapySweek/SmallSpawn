package fr.papysweek.smallspawn.commands;

import fr.papysweek.smallspawn.SmallSpawn;
import fr.papysweek.smallspawn.SpawnStorage;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class SpawnCommand implements CommandExecutor {

    private final SpawnStorage storage;

    public SpawnCommand(SpawnStorage storage) {
        this.storage = storage;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(SmallSpawn.PREFIX + "§cOnly players can do this.");
            return true;
        }
        Location spawn = storage.getSpawn();
        if (spawn == null) {
            sender.sendMessage(SmallSpawn.PREFIX + "§cThe spawn is not available.");
            return true;
        }
        // teleport() returns false when another plugin cancels it.
        if (((Player) sender).teleport(spawn)) {
            storage.sendTeleported(sender);
        }
        return true;
    }
}
