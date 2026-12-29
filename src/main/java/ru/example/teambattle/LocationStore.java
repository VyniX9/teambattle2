package ru.example.teambattle;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

public class LocationStore {

    private final TeamBattlePlugin plugin;

    public LocationStore(TeamBattlePlugin plugin) {
        this.plugin = plugin;
    }

    public Location load(String path) {
        String raw = plugin.getConfig().getString(path);
        if (raw == null || raw.isBlank() || raw.equalsIgnoreCase("none")) return null;
        String[] parts = raw.split(";");
        if (parts.length < 6) return null;
        World world = Bukkit.getWorld(parts[0]);
        if (world == null) return null;
        try {
            return new Location(world,
                    Double.parseDouble(parts[1]),
                    Double.parseDouble(parts[2]),
                    Double.parseDouble(parts[3]),
                    Float.parseFloat(parts[4]),
                    Float.parseFloat(parts[5]));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    public void save(String path, Location loc) {
        plugin.getConfig().set(path, loc.getWorld().getName() + ";"
                + loc.getX() + ";" + loc.getY() + ";" + loc.getZ() + ";"
                + loc.getYaw() + ";" + loc.getPitch());
        plugin.saveConfig();
    }
}
