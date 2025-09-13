package pyke.pyhopperlimiter.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import pyke.pyhopperlimiter.PyHopperLimiter;

public class HopperLimiterCommand implements CommandExecutor {

    private final PyHopperLimiter plugin;

    public HopperLimiterCommand(PyHopperLimiter plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        // if no arguments -> show plugin info
        if (args.length == 0) {
            sender.sendMessage("§a--- " + plugin.getDescription().getName() + " ---");
            sender.sendMessage("§7Version: §f" + plugin.getDescription().getVersion());
            sender.sendMessage("§7Author: §f" + String.join(", ", plugin.getDescription().getAuthors()));
            sender.sendMessage("§7Use: /" + label + " reload §7to reload the config.");
            return true;
        }

        // subcommand: reload
        if (args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("pyhopperlimiter.reload")) {
                sender.sendMessage(plugin.getConfigManager().getNoPermissionMessage().replace("&", "§"));
                return true;
            }

            plugin.getConfigManager().reload();
            plugin.updateHopperCounts();
            sender.sendMessage(plugin.getConfigManager().getReloadSuccessMessage().replace("&", "§"));
            return true;
        }

        // unknown subcommand
        sender.sendMessage("§cUnknown command. Try /" + label + " or /" + label + " reload");
        return true;
    }
}
