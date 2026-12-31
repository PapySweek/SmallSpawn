package fr.papysweek.smallspawn.commands;

import fr.papysweek.smallspawn.SmallSpawn;
import fr.papysweek.smallspawn.SpawnStorage;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/** The smallspawn.setspawn permission is enforced by the server through plugin.yml. */
public final class SetSpawnCommand implements CommandExecutor {

    private final SpawnStorage storage;

    public SetSpawnCommand(SpawnStorage storage) {
        this.storage = storage;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(SmallSpawn.PREFIX + "§cOnly players can do this.");
            return true;
        }
        if (storage.setSpawn(((Player) sender).getLocation())) {
            storage.sendDefined(sender);
        } else {
            sender.sendMessage(SmallSpawn.PREFIX + "§cThe spawn could not be saved, check the console.");
        }
        return true;
    }
}
