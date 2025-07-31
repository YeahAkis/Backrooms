package org.notionsmp.backroomsPlugin.listeners;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.notionsmp.backroomsPlugin.BackroomsPlugin;

public class EntityDamageListener implements Listener {

    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        if (!BackroomsPlugin.getInstance().getBackroomsGenerator().isGenerating()) return;

        if (event.getEntity() instanceof Player player) {
            if (event.getCause() == EntityDamageEvent.DamageCause.SUFFOCATION) {
                event.setCancelled(true);
                BackroomsPlugin.getInstance().getBackroomsGenerator().teleportPlayerToBackrooms(player);
            }
        }
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        if (!BackroomsPlugin.getInstance().getBackroomsGenerator().isGenerating()) return;

        Player player = event.getEntity();
        if (!player.getWorld().getName().equals("backrooms_world")) return;
        event.setCancelled(true);
        player.setHealth(player.getMaxHealth());
        player.setFoodLevel(20);
        BackroomsPlugin.getInstance().getBackroomsGenerator().teleportPlayerToBackrooms(player);
    }
}