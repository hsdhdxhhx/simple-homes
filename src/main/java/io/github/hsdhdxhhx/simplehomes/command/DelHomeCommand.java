package io.github.hsdhdxhhx.simplehomes.command;

import io.github.hsdhdxhhx.simplehomes.SimpleHomesPlugin;
import io.github.hsdhdxhhx.simplehomes.manager.HomeManager;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class DelHomeCommand implements CommandExecutor, TabCompleter {

    private final SimpleHomesPlugin plugin;
    private final HomeManager homeManager;

    public DelHomeCommand(SimpleHomesPlugin plugin, HomeManager homeManager) {
        this.plugin = plugin;
        this.homeManager = homeManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            plugin.sendMessage(sender, "player-only");
            return true;
        }

        if (!player.hasPermission("simplehomes.delhome")) {
            plugin.sendMessage(player, "no-permission");
            return true;
        }

        if (args.length < 1) {
            plugin.sendMessage(player, "usage-delhome");
            return true;
        }

        String rawName = args[0];
        if (!homeManager.isValidName(rawName)) {
            plugin.sendMessage(player, "invalid-name");
            return true;
        }

        String name = homeManager.normalizeName(rawName);
        boolean deleted = homeManager.deleteHome(player.getUniqueId(), name);
        if (!deleted) {
            plugin.sendMessage(
                    player,
                    "home-not-found",
                    Placeholder.unparsed("name", name)
            );
            return true;
        }

        plugin.sendMessage(
                player,
                "home-deleted",
                Placeholder.unparsed("name", name)
        );
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!(sender instanceof Player player) || args.length != 1 || !player.hasPermission("simplehomes.delhome")) {
            return Collections.emptyList();
        }
        String prefix = args[0].toLowerCase(Locale.ROOT);
        return homeManager.getHomeNames(player.getUniqueId()).stream()
                .filter(name -> name.startsWith(prefix))
                .toList();
    }
}
