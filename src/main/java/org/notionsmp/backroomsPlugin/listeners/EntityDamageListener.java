package org.notionsmp.backroomsPlugin.listeners;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.notionsmp.backroomsPlugin.BackroomsPlugin;

public class EntityDamageListener implements Listener {

    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        if (!BackroomsPlugin.getInstance().getBackroomsGenerator().isGenerating()) return;

        if (event.getEntity() instanceof Player player) {
            if (event.getCause() == EntityDamageEvent.DamageCause.SUFFOCATION) {
                Location safeLocation = BackroomsPlugin.getInstance().getBackroomsGenerator().findSafeBackroomsLocation(player.getLocation());
                if (safeLocation != null) {
                    BackroomsPlugin.getInstance().getLogger().info("Safe location found: " + safeLocation);
                    player.teleport(safeLocation);
                    player.setGameMode(GameMode.ADVENTURE);
                    player.playSound(player.getLocation(), "notion:music.level_0.enter", SoundCategory.MASTER, 1000000, 1);
                    player.getInventory().clear();
                    BackroomsPlugin.getInstance().getLogger().info("Player teleported to a safe location.");
                } else {
                    BackroomsPlugin.getInstance().getLogger().warning("No safe location found for teleportation!");
                }
            }
        }
    }
}