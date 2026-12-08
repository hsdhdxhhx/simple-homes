package io.github.hsdhdxhhx.simplehomes.manager;

import io.github.hsdhdxhhx.simplehomes.SimpleHomesPlugin;
import io.github.hsdhdxhhx.simplehomes.model.HomeLocation;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TeleportManager {

    private final SimpleHomesPlugin plugin;
    private final Map<UUID, BukkitTask> pendingWarmups = new HashMap<>();
    private final Map<UUID, Long> cooldownExpiryMillis = new HashMap<>();

    public TeleportManager(SimpleHomesPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean isWarmingUp(UUID playerId) {
        return pendingWarmups.containsKey(playerId);
    }

    public long getRemainingCooldownSeconds(Player player) {
        if (player.hasPermission("simplehomes.bypass.cooldown")) {
            return 0L;
        }
        Long expiry = cooldownExpiryMillis.get(player.getUniqueId());
        if (expiry == null) {
            return 0L;
        }
        long remainingMs = expiry - System.currentTimeMillis();
        if (remainingMs <= 0L) {
            cooldownExpiryMillis.remove(player.getUniqueId());
            return 0L;
        }
        return (remainingMs + 999L) / 1000L;
    }

    public void initiateTeleport(Player player, String homeName, HomeLocation destination) {
        UUID playerId = player.getUniqueId();

        if (isWarmingUp(playerId)) {
            plugin.sendMessage(player, "teleport-already-warming");
            return;
        }

        long remainingCooldown = getRemainingCooldownSeconds(player);
        if (remainingCooldown > 0L) {
            plugin.sendMessage(
                    player,
                    "teleport-cooldown",
                    Placeholder.unparsed("seconds", String.valueOf(remainingCooldown))
            );
            return;
        }

        int warmupSeconds = Math.max(0, plugin.getConfig().getInt("warmup-seconds", 3));
        if (warmupSeconds == 0 || player.hasPermission("simplehomes.bypass.warmup")) {
            executeTeleport(player, homeName, destination);
            return;
        }

        plugin.sendMessage(
                player,
                "teleport-warmup",
                Placeholder.unparsed("name", homeName),
                Placeholder.unparsed("seconds", String.valueOf(warmupSeconds))
        );

        BukkitTask task = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            pendingWarmups.remove(playerId);
            if (!player.isOnline()) {
                return;
            }
            executeTeleport(player, homeName, destination);
        }, warmupSeconds * 20L);

        pendingWarmups.put(playerId, task);
    }

    public void cancelWarmup(Player player, String messageKey) {
        BukkitTask task = pendingWarmups.remove(player.getUniqueId());
        if (task != null) {
            task.cancel();
            if (messageKey != null) {
                plugin.sendMessage(player, messageKey);
            }
        }
    }

    public void cancelWarmupSilently(UUID playerId) {
        BukkitTask task = pendingWarmups.remove(playerId);
        if (task != null) {
            task.cancel();
        }
    }

    public void cancelAllWarmups() {
        for (BukkitTask task : pendingWarmups.values()) {
            task.cancel();
        }
        pendingWarmups.clear();
    }

    private void executeTeleport(Player player, String homeName, HomeLocation destination) {
        Location target = destination.toBukkitLocation();
        if (target == null) {
            plugin.sendMessage(
                    player,
                    "home-world-missing",
                    Placeholder.unparsed("name", homeName)
            );
            return;
        }

        if (player.teleport(target)) {
            int cooldownSeconds = Math.max(0, plugin.getConfig().getInt("cooldown-seconds", 10));
            if (cooldownSeconds > 0 && !player.hasPermission("simplehomes.bypass.cooldown")) {
                cooldownExpiryMillis.put(
                        player.getUniqueId(),
                        System.currentTimeMillis() + (cooldownSeconds * 1000L)
                );
            }
            plugin.sendMessage(
                    player,
                    "teleport-success",
                    Placeholder.unparsed("name", homeName)
            );
        } else {
            plugin.sendMessage(
                    player,
                    "teleport-failed",
                    Placeholder.unparsed("name", homeName)
            );
        }
    }
}
