package io.github.hsdhdxhhx.simplehomes;

import io.github.hsdhdxhhx.simplehomes.command.DelHomeCommand;
import io.github.hsdhdxhhx.simplehomes.command.HomeCommand;
import io.github.hsdhdxhhx.simplehomes.command.HomesCommand;
import io.github.hsdhdxhhx.simplehomes.command.SetHomeCommand;
import io.github.hsdhdxhhx.simplehomes.command.SimpleHomesCommand;
import io.github.hsdhdxhhx.simplehomes.listener.TeleportListener;
import io.github.hsdhdxhhx.simplehomes.manager.HomeManager;
import io.github.hsdhdxhhx.simplehomes.manager.TeleportManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.java.JavaPlugin;

public class SimpleHomesPlugin extends JavaPlugin {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();

    private HomeManager homeManager;
    private TeleportManager teleportManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.homeManager = new HomeManager(this);
        this.teleportManager = new TeleportManager(this);

        registerCommand("sethome", new SetHomeCommand(this, homeManager), null);

        HomeCommand homeCommand = new HomeCommand(this, homeManager, teleportManager);
        registerCommand("home", homeCommand, homeCommand);

        DelHomeCommand delHomeCommand = new DelHomeCommand(this, homeManager);
        registerCommand("delhome", delHomeCommand, delHomeCommand);

        registerCommand("homes", new HomesCommand(this, homeManager), null);

        SimpleHomesCommand adminCommand = new SimpleHomesCommand(this);
        registerCommand("simplehomes", adminCommand, adminCommand);

        getServer().getPluginManager().registerEvents(new TeleportListener(homeManager, teleportManager), this);
    }

    @Override
    public void onDisable() {
        if (teleportManager != null) {
            teleportManager.cancelAllWarmups();
        }
        if (homeManager != null) {
            homeManager.clearCache();
        }
    }

    public HomeManager getHomeManager() {
        return homeManager;
    }

    public TeleportManager getTeleportManager() {
        return teleportManager;
    }

    public void sendMessage(CommandSender sender, String key, TagResolver... resolvers) {
        String raw = getConfig().getString("messages." + key);
        if (raw == null || raw.isEmpty()) {
            return;
        }
        Component component = MINI_MESSAGE.deserialize(raw, resolvers);
        sender.sendMessage(component);
    }

    private void registerCommand(String name, CommandExecutor executor, TabCompleter completer) {
        PluginCommand command = getCommand(name);
        if (command == null) {
            getLogger().warning("Command '" + name + "' is missing from plugin.yml.");
            return;
        }
        command.setExecutor(executor);
        if (completer != null) {
            command.setTabCompleter(completer);
        }
    }
}
