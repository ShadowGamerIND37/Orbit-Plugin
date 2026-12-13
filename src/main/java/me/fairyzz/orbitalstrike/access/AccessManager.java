package me.fairyzz.orbitalstrike.access;

import me.fairyzz.orbitalstrike.OrbitalStrikePlugin;
import me.fairyzz.orbitalstrike.util.Msg;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Central place that decides who may see and use EssentialOB.
 *
 * <p>Rules:
 * <ul>
 *   <li>Operators (and the console) always have full access.</li>
 *   <li>A normal player has access only after using {@code /activate <key>} with the correct key.</li>
 *   <li>Activations are stored in {@code activated.yml} so they survive restarts.</li>
 *   <li>Optionally a player can stay logged in automatically when rejoining.</li>
 * </ul>
 */
public class AccessManager {

    /** The hardcoded activation key. */
    public static final String ACTIVATION_KEY = "OB-KM-WQ-PL-ZX-TR";

    private static final String PERM_OP   = "essentialob.op";
    private static final String PERM_USE  = "essentialob.use";

    private final OrbitalStrikePlugin plugin;
    private final Set<UUID> activated = ConcurrentHashMap.newKeySet();
    private final Set<UUID> session   = ConcurrentHashMap.newKeySet();

    private File file;
    private FileConfiguration storage;

    public AccessManager(OrbitalStrikePlugin plugin) {
        this.plugin = plugin;
        load();
    }

    // ---------------------------------------------------------------- storage

    public void load() {
        file = new File(plugin.getDataFolder(), "activated.yml");
        if (!file.exists()) {
            try {
                //noinspection ResultOfMethodCallIgnored
                plugin.getDataFolder().mkdirs();
                //noinspection ResultOfMethodCallIgnored
                file.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().warning("Could not create activated.yml: " + e.getMessage());
            }
        }
        storage = YamlConfiguration.loadConfiguration(file);

        activated.clear();
        ConfigurationSection section = storage.getConfigurationSection("players");
        if (section != null) {
            for (String raw : section.getKeys(false)) {
                try {
                    activated.add(UUID.fromString(raw));
                } catch (IllegalArgumentException ignored) {
                    plugin.getLogger().warning("Ignoring invalid UUID in activated.yml: " + raw);
                }
            }
        }
        plugin.getLogger().info("Loaded " + activated.size() + " activated player(s).");
    }

    public void save() {
        if (storage == null) return;
        storage.set("key", ACTIVATION_KEY);
        storage.set("players", null);
        ConfigurationSection section = storage.createSection("players");
        for (UUID uuid : activated) {
            String name = nameOf(uuid);
            section.set(uuid.toString(), name == null ? System.currentTimeMillis() : name);
        }
        try {
            storage.save(file);
        } catch (IOException e) {
            plugin.getLogger().warning("Could not save activated.yml: " + e.getMessage());
        }
    }

    private String nameOf(UUID uuid) {
        Player online = Bukkit.getPlayer(uuid);
        if (online != null) return online.getName();
        OfflinePlayer offline = Bukkit.getOfflinePlayer(uuid);
        return offline.getName();
    }

    // ----------------------------------------------------------------- access

    public boolean isActivated(UUID uuid) {
        return uuid != null && activated.contains(uuid);
    }

    public boolean isStaff(CommandSender sender) {
        if (!(sender instanceof Player player)) return true;
        return player.isOp() || player.hasPermission(PERM_OP) || player.hasPermission(PERM_USE);
    }

    /** Staff, or activated and (when session keys are on) logged in. */
    public boolean hasAccess(CommandSender sender) {
        if (!(sender instanceof Player player)) return true;
        if (isStaff(player)) return true;
        if (!isActivated(player.getUniqueId())) return false;
        return isSessionActive(player);
    }

    /** Access that ignores the login requirement (used for the activation flow itself). */
    public boolean hasAccessIgnoringSession(CommandSender sender) {
        if (!(sender instanceof Player player)) return true;
        return isStaff(player) || isActivated(player.getUniqueId());
    }

    /** True when the player still has to run /activate for this login. */
    public boolean needsLogin(Player player) {
        if (player == null) return false;
        if (isStaff(player)) return false;
        return isActivated(player.getUniqueId()) && !isSessionActive(player);
    }

    public boolean isSessionActive(Player player) {
        if (!plugin.getPluginConfig().isSessionRequired()) return true;
        return session.contains(player.getUniqueId());
    }

    public void openSession(Player player) {
        session.add(player.getUniqueId());
    }

    public void closeSession(UUID uuid) {
        session.remove(uuid);
    }

    public void clearSessions() {
        session.clear();
    }

    // ------------------------------------------------------------- activation

    public enum ActivateResult {
        SUCCESS,
        ALREADY_ACTIVE,
        WRONG_KEY,
        NOT_PLAYER
    }

    public ActivateResult activate(Player player, String suppliedKey) {
        if (player == null) return ActivateResult.NOT_PLAYER;
        if (isActivated(player.getUniqueId())) {
            openSession(player);
            return ActivateResult.ALREADY_ACTIVE;
        }
        if (!matchesKey(plugin.getPluginConfig().getActivationKey(), suppliedKey)) {
            return ActivateResult.WRONG_KEY;
        }
        activated.add(player.getUniqueId());
        openSession(player);
        save();
        return ActivateResult.SUCCESS;
    }

    /** Case-insensitive comparison that treats '-', '_' and spaces as the same separator. */
    public static boolean matchesKey(String expected, String supplied) {
        if (expected == null || supplied == null) return false;
        return normalise(expected).equals(normalise(supplied));
    }

    private static String normalise(String key) {
        return key.trim().replace('_', '-').replace(' ', '-').toUpperCase(java.util.Locale.ROOT);
    }

    public boolean deactivate(Player player) {
        if (player == null) return false;
        boolean removed = activated.remove(player.getUniqueId());
        session.remove(player.getUniqueId());
        if (removed) save();
        return removed;
    }

    public Set<UUID> getActivatedPlayers() {
        return Collections.unmodifiableSet(new LinkedHashSet<>(activated));
    }

    public boolean setActivated(UUID uuid, boolean state) {
        boolean changed = state ? activated.add(uuid) : activated.remove(uuid);
        if (!state) session.remove(uuid);
        if (changed) save();
        return changed;
    }

    // ------------------------------------------------------------- visibility

    /**
     * Denial that does not leak any command names to strangers: normal players only
     * learn that the key is needed.
     */
    public void sendDenied(CommandSender sender) {
        if (plugin.getPluginConfig().isHideFromUnactivated() && sender instanceof Player player) {
            if (isActivated(player.getUniqueId()) && needsLogin(player)) {
                Msg.send(sender, "§cPlease run §f/activate <key> §cto unlock this command.");
            } else {
                Msg.send(sender, "§cUnknown command.");
            }
            return;
        }
        Msg.send(sender, "§cYou don't have permission to use this command.");
    }
}
