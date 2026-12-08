package io.github.hsdhdxhhx.simplehomes.model;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

public record HomeLocation(
        String worldName,
        double x,
        double y,
        double z,
        float yaw,
        float pitch
) {
    public static HomeLocation fromBukkitLocation(Location location) {
        World world = location.getWorld();
        if (world == null) {
            throw new IllegalArgumentException("Location world cannot be null");
        }
        return new HomeLocation(
                world.getName(),
                location.getX(),
                location.getY(),
                location.getZ(),
                location.getYaw(),
                location.getPitch()
        );
    }

    public Location toBukkitLocation() {
        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            return null;
        }
        return new Location(world, x, y, z, yaw, pitch);
    }
}
