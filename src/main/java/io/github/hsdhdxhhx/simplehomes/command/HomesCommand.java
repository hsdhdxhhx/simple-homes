package io.github.hsdhdxhhx.simplehomes.command;

import io.github.hsdhdxhhx.simplehomes.SimpleHomesPlugin;
import io.github.hsdhdxhhx.simplehomes.manager.HomeManager;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Set;

public class HomesCommand implements CommandExecutor {

    private final SimpleHomesPlugin plugin;
    private final HomeManager homeManager;

    public HomesCommand(SimpleHomesPlugin plugin, HomeManager homeManager) {
        this.plugin = plugin;
        this.homeManager = homeManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            plugin.sendMessage(sender, "player-only");
            return true;
        }

        if (!player.hasPermission("simplehomes.homes")) {
            plugin.sendMessage(player, "no-permission");
            return true;
        }

        Set<String> homes = homeManager.getHomeNames(player.getUniqueId());
        if (homes.isEmpty()) {
            plugin.sendMessage(player, "homes-empty");
            return true;
        }

        int maxHomes = homeManager.getMaxHomes(player);
        String limitText = maxHomes == Integer.MAX_VALUE ? "unlimited" : String.valueOf(maxHomes);

        plugin.sendMessage(
                player,
                "homes-list",
                Placeholder.unparsed("count", String.valueOf(homes.size())),
                Placeholder.unparsed("limit", limitText),
                Placeholder.unparsed("homes", String.join(", ", homes))
        );
        return true;
    }
}
