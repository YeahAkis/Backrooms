package org.notionsmp.backroomsPlugin.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.notionsmp.backroomsPlugin.BackroomsPlugin;

@CommandAlias("backrooms")
@CommandPermission("backroomsplugin.command.backrooms")
public class BackroomsCommand extends BaseCommand {

    MiniMessage MM = MiniMessage.miniMessage();

    @Subcommand("start")
    public void onStart(CommandSender sender) {
        if (!BackroomsPlugin.getInstance().getBackroomsGenerator().isGenerating()) {
            BackroomsPlugin.getInstance().getBackroomsGenerator().startGenerating();
            sender.sendMessage("Backrooms generation started!");
        } else {
            sender.sendMessage("Generation is already running!");
        }
    }

    @Subcommand("stop")
    public void onStop(CommandSender sender) {
        if (BackroomsPlugin.getInstance().getBackroomsGenerator().isGenerating()) {
            BackroomsPlugin.getInstance().getBackroomsGenerator().stopGenerating();
            sender.sendMessage("Generation stopped!");
        } else {
            sender.sendMessage(MM.deserialize("<red>Generation is not running!"));
        }
    }

    @Subcommand("reload")
    public void onReload(CommandSender sender) {
        BackroomsPlugin.getInstance().getBackroomsGenerator().stopGenerating();
        BackroomsPlugin.getInstance().getBackroomsGenerator().loadConfig();
        sender.sendMessage(MM.deserialize("<green>Backrooms config reloaded!"));
    }

    @Default
    @HelpCommand
    public void onHelp(CommandSender sender) {
        sender.sendMessage(MM.deserialize("<yellow>/backrooms start <white>- Starts the backrooms generation"));
        sender.sendMessage(MM.deserialize("<yellow>/backrooms start <white>- Starts the backrooms generation"));
        sender.sendMessage(MM.deserialize("<yellow>/backrooms reload <white>- Reloads the backrooms config"));
    }
}