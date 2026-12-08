package io.github.hsdhdxhhx.simplehomes.command;

import io.github.hsdhdxhhx.simplehomes.SimpleHomesPlugin;
import io.github.hsdhdxhhx.simplehomes.manager.HomeManager;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.UUID;

public class SetHomeCommand implements CommandExecutor {

    private static final String DEFAULT_HOME_NAME = "home";

    private final SimpleHomesPlugin plugin;
    private final HomeManager homeManager;

    public SetHomeCommand(SimpleHomesPlugin plugin, HomeManager homeManager) {
        this.plugin = plugin;
        this.homeManager = homeManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            plugin.sendMessage(sender, "player-only");
            return true;
        }

        if (!player.hasPermission("simplehomes.sethome")) {
            plugin.sendMessage(player, "no-permission");
            return true;
        }

        String rawName = args.length > 0 ? args[0] : DEFAULT_HOME_NAME;
        if (!homeManager.isValidName(rawName)) {
            plugin.sendMessage(player, "invalid-name");
            return true;
        }

        String name = homeManager.normalizeName(rawName);
        UUID playerId = player.getUniqueId();

        boolean alreadyExists = homeManager.hasHome(playerId, name);
        if (!alreadyExists) {
            int maxHomes = homeManager.getMaxHomes(player);
            int currentCount = homeManager.getHomeNames(playerId).size();
            if (currentCount >= maxHomes) {
                plugin.sendMessage(
                        player,
                        "home-limit-reached",
                        Placeholder.unparsed("limit", String.valueOf(maxHomes))
                );
                return true;
            }
        }

        boolean updated = homeManager.setHome(playerId, name, player.getLocation());
        plugin.sendMessage(
                player,
                updated ? "home-updated" : "home-set",
                Placeholder.unparsed("name", name)
        );
        return true;
    }
}
