package fr.papysweek.smallspawn;

import fr.papysweek.smallspawn.commands.SetSpawnCommand;
import fr.papysweek.smallspawn.commands.SpawnCommand;
import fr.papysweek.smallspawn.listeners.SpawnListener;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public final class SmallSpawn extends JavaPlugin {

    public static final String PREFIX = "§8[§6SmallSpawn§8] ";

    @Override
    public void onEnable() {
        SpawnStorage storage = new SpawnStorage(new File(getDataFolder(), "spawn.yml"), getLogger());
        storage.createIfMissing();

        getCommand("spawn").setExecutor(new SpawnCommand(storage));
        getCommand("setspawn").setExecutor(new SetSpawnCommand(storage));
        getServer().getPluginManager().registerEvents(new SpawnListener(storage), this);
    }
}
