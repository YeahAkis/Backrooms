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
    @CommandCompletion("@players")
    public void onStart(CommandSender sender, String target, int backroomsYLevel) {
        Player targetPlayer = Bukkit.getPlayer(target);
        if (!BackroomsPlugin.getInstance().getBackroomsGenerator().isGenerating()) {
            BackroomsPlugin.getInstance().getBackroomsGenerator().startGenerating(targetPlayer, backroomsYLevel);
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
}