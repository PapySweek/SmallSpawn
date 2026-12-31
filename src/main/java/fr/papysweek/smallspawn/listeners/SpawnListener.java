package fr.papysweek.smallspawn.listeners;

import fr.papysweek.smallspawn.SpawnStorage;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

public final class SpawnListener implements Listener {

    private final SpawnStorage storage;

    public SpawnListener(SpawnStorage storage) {
        this.storage = storage;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (event.getPlayer().hasPlayedBefore()) {
            return;
        }
        Location spawn = storage.getSpawn();
        if (spawn != null) {
            event.getPlayer().teleport(spawn);
        }
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        if (storage.useBed() && (event.isBedSpawn() || event.isAnchorSpawn())) {
            return;
        }
        Location spawn = storage.getSpawn();
        if (spawn != null) {
            event.setRespawnLocation(spawn);
        }
    }
}
