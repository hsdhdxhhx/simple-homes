package io.github.hsdhdxhhx.simplehomes.command;

import io.github.hsdhdxhhx.simplehomes.SimpleHomesPlugin;
import io.github.hsdhdxhhx.simplehomes.manager.HomeManager;
import io.github.hsdhdxhhx.simplehomes.manager.TeleportManager;
import io.github.hsdhdxhhx.simplehomes.model.HomeLocation;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class HomeCommand implements CommandExecutor, TabCompleter {

    private static final String DEFAULT_HOME_NAME = "home";

    private final SimpleHomesPlugin plugin;
    private final HomeManager homeManager;
    private final TeleportManager teleportManager;

    public HomeCommand(SimpleHomesPlugin plugin, HomeManager homeManager, TeleportManager teleportManager) {
        this.plugin = plugin;
        this.homeManager = homeManager;
        this.teleportManager = teleportManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            plugin.sendMessage(sender, "player-only");
            return true;
        }

        if (!player.hasPermission("simplehomes.home")) {
            plugin.sendMessage(player, "no-permission");
            return true;
        }

        String rawName = args.length > 0 ? args[0] : DEFAULT_HOME_NAME;
        if (!homeManager.isValidName(rawName)) {
            plugin.sendMessage(player, "invalid-name");
            return true;
        }

        String name = homeManager.normalizeName(rawName);
        HomeLocation destination = homeManager.getHome(player.getUniqueId(), name);
        if (destination == null) {
            plugin.sendMessage(
                    player,
                    "home-not-found",
                    Placeholder.unparsed("name", name)
            );
            return true;
        }

        teleportManager.initiateTeleport(player, name, destination);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!(sender instanceof Player player) || args.length != 1 || !player.hasPermission("simplehomes.home")) {
            return Collections.emptyList();
        }
        String prefix = args[0].toLowerCase(Locale.ROOT);
        return homeManager.getHomeNames(player.getUniqueId()).stream()
                .filter(name -> name.startsWith(prefix))
                .toList();
    }
}
