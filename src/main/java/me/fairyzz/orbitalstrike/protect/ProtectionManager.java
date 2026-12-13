package me.fairyzz.orbitalstrike.protect;

import me.fairyzz.orbitalstrike.OrbitalStrikePlugin;
import me.fairyzz.orbitalstrike.util.Msg;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Named cubic regions where orbital strikes refuse to fire.
 *
 * <p>Configured under {@code protected-regions} in config.yml:
 * <pre>
 * protected-regions:
 *   spawn:
 *     world: world
 *     min: [-100, 0, -100]
 *     max: [ 100, 320, 100 ]
 * </pre>
 */
public class ProtectionManager {

    private final OrbitalStrikePlugin plugin;
    private final List<Region> regions = new ArrayList<>();

    public ProtectionManager(OrbitalStrikePlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        regions.clear();
        ConfigurationSection root = plugin.getConfig().getConfigurationSection("protected-regions");
        if (root == null) return;

        for (String key : root.getKeys(false)) {
            ConfigurationSection section = root.getConfigurationSection(key);
            if (section == null) continue;

            String world = section.getString("world", "world");
            List<?> min = section.getList("min");
            List<?> max = section.getList("max");
            if (min == null || max == null || min.size() < 3 || max.size() < 3) {
                plugin.getLogger().warning("protected-regions." + key + " needs min and max with 3 numbers");
                continue;
            }
            try {
                Region region = new Region(key, world,
                        num(min.get(0)), num(min.get(1)), num(min.get(2)),
                        num(max.get(0)), num(max.get(1)), num(max.get(2)));
                regions.add(region);
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("protected-regions." + key + " has invalid coordinates");
            }
        }
        plugin.getLogger().info("Loaded " + regions.size() + " protected region(s).");
    }

    private double num(Object value) {
        if (value instanceof Number n) return n.doubleValue();
        try {
            return Double.parseDouble(String.valueOf(value));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(value + " is not a number");
        }
    }

    public boolean isProtected(Location location) {
        if (location == null) return false;
        for (Region region : regions) {
            if (region.contains(location)) return true;
        }
        return false;
    }

    public String regionAt(Location location) {
        if (location == null) return null;
        for (Region region : regions) {
            if (region.contains(location)) return region.name();
        }
        return null;
    }

    /** Sends the standard denial and returns true when the strike must not run. */
    public boolean denyIfProtected(Player player, Location target) {
        if (!isProtected(target)) return false;
        Msg.send(player, "§cStrikes are blocked in protected region §f" + regionAt(target) + "§c.");
        return true;
    }

    public List<Region> getRegions() {
        return List.copyOf(regions);
    }

    public record Region(String name, String world, double minX, double minY, double minZ,
                         double maxX, double maxY, double maxZ) {

        public boolean contains(Location location) {
            World world = location.getWorld();
            if (world == null) return false;
            if (!world.getName().equalsIgnoreCase(this.world)) return false;
            return location.getX() >= minX && location.getX() <= maxX
                    && location.getY() >= minY && location.getY() <= maxY
                    && location.getZ() >= minZ && location.getZ() <= maxZ;
        }

        public String describe() {
            return String.format(Locale.ROOT, "%s [%s] %.0f,%.0f,%.0f → %.0f,%.0f,%.0f",
                    name, world, minX, minY, minZ, maxX, maxY, maxZ);
        }
    }
}
