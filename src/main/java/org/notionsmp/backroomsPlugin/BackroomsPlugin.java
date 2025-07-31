package org.notionsmp.backroomsPlugin;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.notionsmp.backroomsPlugin.commands.BackroomsCommand;
import org.notionsmp.backroomsPlugin.listeners.EntityDamageListener;
import org.notionsmp.backroomsPlugin.util.BackroomsGenerator;

import co.aikar.commands.PaperCommandManager;
@Getter
public class BackroomsPlugin extends JavaPlugin {
    @Getter
    private static BackroomsPlugin instance;
    private BackroomsGenerator backroomsGenerator;
    private boolean nexoLoaded;

    @Override
    public void onEnable() {
        instance = this;

        this.nexoLoaded = Bukkit.getPluginManager().getPlugin("Nexo") != null && Bukkit.getPluginManager().getPlugin("Nexo").isEnabled();

        saveDefaultConfig();
        reloadConfig();

        this.backroomsGenerator = new BackroomsGenerator();

        PaperCommandManager manager = new PaperCommandManager(this);
        manager.registerCommand(new BackroomsCommand());

        getServer().getPluginManager().registerEvents(new EntityDamageListener(), this);
    }

    @Override
    public void onDisable() {
        backroomsGenerator.stopGenerating();
    }
}