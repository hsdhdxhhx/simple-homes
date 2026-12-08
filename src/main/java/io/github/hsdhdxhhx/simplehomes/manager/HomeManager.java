package io.github.hsdhdxhhx.simplehomes.manager;

import io.github.hsdhdxhhx.simplehomes.SimpleHomesPlugin;
import io.github.hsdhdxhhx.simplehomes.model.HomeLocation;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissionAttachmentInfo;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.logging.Level;
import java.util.regex.Pattern;

public class HomeManager {

    private static final Pattern VALID_NAME = Pattern.compile("^[a-zA-Z0-9_-]{1,32}$");
    private static final String LIMIT_PREFIX = "simplehomes.limit.";

    private final SimpleHomesPlugin plugin;
    private final File dataDir;
    private final Map<UUID, Map<String, HomeLocation>> cache = new HashMap<>();

    public HomeManager(SimpleHomesPlugin plugin) {
        this.plugin = plugin;
        this.dataDir = new File(plugin.getDataFolder(), "data");
        if (!dataDir.exists() && !dataDir.mkdirs()) {
            plugin.getLogger().warning("Could not create data directory: " + dataDir.getAbsolutePath());
        }
    }

    public boolean isValidName(String name) {
        return name != null && VALID_NAME.matcher(name).matches();
    }

    public String normalizeName(String name) {
        return name.toLowerCase(Locale.ROOT);
    }

    public int getMaxHomes(Player player) {
        if (player.hasPermission("simplehomes.limit.unlimited")) {
            return Integer.MAX_VALUE;
        }

        int highest = -1;
        for (PermissionAttachmentInfo info : player.getEffectivePermissions()) {
            if (!info.getValue()) {
                continue;
            }
            String perm = info.getPermission().toLowerCase(Locale.ROOT);
            if (!perm.startsWith(LIMIT_PREFIX)) {
                continue;
            }
            String suffix = perm.substring(LIMIT_PREFIX.length());
            try {
                int parsed = Integer.parseInt(suffix);
                if (parsed >= 0 && parsed > highest) {
                    highest = parsed;
                }
            } catch (NumberFormatException ignored) {
                // Ignore non-numeric limit permissions such as simplehomes.limit.unlimited
            }
        }

        if (highest >= 0) {
            return highest;
        }
        return Math.max(0, plugin.getConfig().getInt("default-max-homes", 3));
    }

    public Map<String, HomeLocation> getHomes(UUID playerId) {
        return Collections.unmodifiableMap(getOrLoadHomes(playerId));
    }

    public Set<String> getHomeNames(UUID playerId) {
        return Collections.unmodifiableSet(getOrLoadHomes(playerId).keySet());
    }

    public HomeLocation getHome(UUID playerId, String name) {
        return getOrLoadHomes(playerId).get(normalizeName(name));
    }

    public boolean hasHome(UUID playerId, String name) {
        return getOrLoadHomes(playerId).containsKey(normalizeName(name));
    }

    public boolean setHome(UUID playerId, String name, Location location) {
        String key = normalizeName(name);
        Map<String, HomeLocation> homes = getOrLoadHomes(playerId);
        boolean existed = homes.containsKey(key);
        homes.put(key, HomeLocation.fromBukkitLocation(location));
        savePlayer(playerId, homes);
        return existed;
    }

    public boolean deleteHome(UUID playerId, String name) {
        String key = normalizeName(name);
        Map<String, HomeLocation> homes = getOrLoadHomes(playerId);
        HomeLocation removed = homes.remove(key);
        if (removed == null) {
            return false;
        }
        savePlayer(playerId, homes);
        return true;
    }

    public void unloadPlayer(UUID playerId) {
        cache.remove(playerId);
    }

    public void clearCache() {
        cache.clear();
    }

    private Map<String, HomeLocation> getOrLoadHomes(UUID playerId) {
        return cache.computeIfAbsent(playerId, this::loadPlayer);
    }

    private Map<String, HomeLocation> loadPlayer(UUID playerId) {
        Map<String, HomeLocation> homes = new TreeMap<>();
        File file = getPlayerFile(playerId);
        if (!file.exists()) {
            return homes;
        }

        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection section = yaml.getConfigurationSection("homes");
        if (section == null) {
            return homes;
        }

        for (String key : section.getKeys(false)) {
            ConfigurationSection homeSec = section.getConfigurationSection(key);
            if (homeSec == null) {
                continue;
            }
            String worldName = homeSec.getString("world");
            if (worldName == null || worldName.isEmpty()) {
                continue;
            }
            double x = homeSec.getDouble("x");
            double y = homeSec.getDouble("y");
            double z = homeSec.getDouble("z");
            float yaw = (float) homeSec.getDouble("yaw");
            float pitch = (float) homeSec.getDouble("pitch");
            homes.put(normalizeName(key), new HomeLocation(worldName, x, y, z, yaw, pitch));
        }
        return homes;
    }

    private void savePlayer(UUID playerId, Map<String, HomeLocation> homes) {
        if (!dataDir.exists() && !dataDir.mkdirs()) {
            plugin.getLogger().warning("Could not create data directory: " + dataDir.getAbsolutePath());
            return;
        }

        File file = getPlayerFile(playerId);
        YamlConfiguration yaml = new YamlConfiguration();
        for (Map.Entry<String, HomeLocation> entry : homes.entrySet()) {
            String base = "homes." + entry.getKey();
            HomeLocation loc = entry.getValue();
            yaml.set(base + ".world", loc.worldName());
            yaml.set(base + ".x", loc.x());
            yaml.set(base + ".y", loc.y());
            yaml.set(base + ".z", loc.z());
            yaml.set(base + ".yaw", loc.yaw());
            yaml.set(base + ".pitch", loc.pitch());
        }

        try {
            yaml.save(file);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to save homes for " + playerId, e);
        }
    }

    private File getPlayerFile(UUID playerId) {
        return new File(dataDir, playerId.toString() + ".yml");
    }
}
