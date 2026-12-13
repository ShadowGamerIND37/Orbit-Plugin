package me.fairyzz.orbitalstrike.config;

import me.fairyzz.orbitalstrike.OrbitalStrikePlugin;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PluginConfig {

    private final OrbitalStrikePlugin plugin;
    private FileConfiguration cfg;

    public PluginConfig(OrbitalStrikePlugin plugin) {
        this.plugin = plugin;
        this.cfg = plugin.getConfig();
        registerDefaults();
        plugin.saveConfig();
    }

    public void reload() {
        plugin.reloadConfig();
        cfg = plugin.getConfig();
    }

    // ------------------------------------------------------------- accessors

    public boolean getBoolean(String path, boolean def) { return cfg.getBoolean(path, def); }
    public int getInt(String path, int def)             { return cfg.getInt(path, def); }
    public double getDouble(String path, double def)    { return cfg.getDouble(path, def); }
    public String getString(String path, String def)    { return cfg.getString(path, def); }
    public List<String> getStringList(String path)      { return cfg.getStringList(path); }

    // ------------------------------------------------------------------ access

    /** Legacy permission node, kept so existing LuckPerms setups keep working. */
    public String getPermission() {
        return cfg.getString("permission", "orbital.use");
    }

    public String getActivationKey() {
        String key = cfg.getString("activation.key", "OB-KM-WQ-PL-ZX-TR");
        if (key == null || key.isBlank()) key = "OB-KM-WQ-PL-ZX-TR";
        return key.trim();
    }

    /** When true an activated player has to run /activate again after every restart. */
    public boolean isSessionRequired() {
        return cfg.getBoolean("activation.require-login-each-session", false);
    }

    public boolean isRememberActivations() {
        return cfg.getBoolean("activation.remember", true);
    }

    public boolean isLogFailedKeys() {
        return cfg.getBoolean("activation.log-failed-attempts", true);
    }

    public boolean isActivationSounds() {
        return cfg.getBoolean("activation.sounds", true);
    }

    public boolean isActivationRequiredForOps() {
        return cfg.getBoolean("activation.requires-key-for-ops", false);
    }

    public boolean isGuiEnabled() {
        return cfg.getBoolean("gui.enabled", true);
    }

    public boolean isWelcomeMessage() {
        return cfg.getBoolean("messages.welcome-on-join", true);
    }

    public List<String> getWelcomeLines() {
        List<String> lines = cfg.getStringList("messages.welcome-lines");
        if (lines.isEmpty()) {
            lines = new ArrayList<>();
            lines.add("&d&lEssentialOB &7is available on this server.");
            lines.add("&7Ask staff for the key, then run &f/activate <key>&7.");
        }
        return lines;
    }

    /** When true (default) unactivated players never see EssentialOB entries or messages. */
    public boolean isHideFromUnactivated() {
        return cfg.getBoolean("activation.hide-from-unactivated", true);
    }

    public String getPrefix() {
        return cfg.getString("messages.prefix", "§d§lEssentialOB §8» §r");
    }

    // --------------------------------------------------------------- strikes

    public boolean isCooldownsEnabled() {
        return cfg.getBoolean("cooldowns.enabled", true);
    }

    public int getCooldown(String strikeType) {
        return cfg.getInt("cooldowns." + strikeType, 0);
    }

    public boolean isWorldDisabled(World world) {
        if (world == null) return false;
        List<String> disabled = cfg.getStringList("disabled-worlds");
        return disabled.contains("*") || disabled.contains(world.getName());
    }

    public boolean isStrikeEnabled(String type) {
        return cfg.getBoolean("strikes." + type.toLowerCase() + ".enabled", true);
    }

    // --------------------------------------------------------------- defaults

    private void registerDefaults() {
        cfg.addDefault("permission", "orbital.use");

        cfg.addDefault("activation.key", "OB-KM-WQ-PL-ZX-TR");
        cfg.addDefault("activation.require-login-each-session", false);
        cfg.addDefault("activation.remember", true);
        cfg.addDefault("activation.log-failed-attempts", true);
        cfg.addDefault("activation.sounds", true);
        cfg.addDefault("activation.requires-key-for-ops", false);
        cfg.addDefault("activation.hide-from-unactivated", true);

        cfg.addDefault("gui.enabled", true);
        cfg.addDefault("messages.welcome-on-join", true);
        cfg.addDefault("messages.prefix", "§d§lEssentialOB §8» §r");

        addWorldDefaults();
        addCooldownDefaults();
        addRodDefaults();
        addStrikeDefaults();
        addNukeDefaults();
        addStabDefaults();
        addDogsDefaults();
        addWitherDefaults();
        cfg.options().copyDefaults(true);
    }

    private void addWorldDefaults() {
        List<String> disabled = new ArrayList<>();
        disabled.add("");
        cfg.addDefault("disabled-worlds", disabled);
    }

    private void addCooldownDefaults() {
        Map<String, Object> cooldowns = new HashMap<>();
        cooldowns.put("enabled", false);
        cooldowns.put("nuke", 300);
        cooldowns.put("stab", 120);
        cooldowns.put("dogs", 180);
        cooldowns.put("chunkeater", 600);
        cooldowns.put("stasis", 240);
        cooldowns.put("wither", 240);
        cooldowns.put("totem", 240);
        cfg.addDefault("cooldowns", cooldowns);
    }

    private void addRodDefaults() {
        Map<String, Object> rod = new HashMap<>();
        rod.put("distance", 100);
        rod.put("throw-rod", true);
        cfg.addDefault("rod", rod);
    }

    private void addStrikeDefaults() {
        Map<String, Boolean> strikes = new HashMap<>();
        strikes.put("nuke.enabled", true);
        strikes.put("stab.enabled", true);
        strikes.put("dogs.enabled", true);
        strikes.put("chunkeater.enabled", true);
        strikes.put("stasis.enabled", true);
        strikes.put("wither.enabled", true);
        strikes.put("totem.enabled", true);
        for (Map.Entry<String, Boolean> entry : strikes.entrySet()) {
            cfg.addDefault("strikes." + entry.getKey(), entry.getValue());
        }
    }

    private void addNukeDefaults() {
        Map<String, Object> nuke = new HashMap<>();
        nuke.put("rings", 10);
        nuke.put("height", 15);
        nuke.put("yield", 6.0);
        nuke.put("tnt-per-ring-base", 40);
        nuke.put("tnt-per-ring-increase", 2);
        nuke.put("fuse-ticks", 160);
        nuke.put("center-tnt", true);
        nuke.put("Animated-rings", true);
        nuke.put("damaged-rings", true);
        nuke.put("break-blocks", true);
        cfg.addDefault("nuke", nuke);
        cfg.addDefault("nuke.break-blocks", true);
    }

    private void addStabDefaults() {
        Map<String, Object> stab = new HashMap<>();
        stab.put("yield", 4.0);
        stab.put("break-blocks", true);
        cfg.addDefault("stab", stab);
        cfg.addDefault("stab.break-blocks", true);
    }

    private void addDogsDefaults() {
        Map<String, Object> dogs = new HashMap<>();
        dogs.put("count", 50);
        dogs.put("radius", 5.0);
        dogs.put("effect-duration", 2400);
        List<String> effects = new ArrayList<>();
        effects.add("SPEED:1");
        effects.add("STRENGTH:2");
        dogs.put("effects", effects);
        cfg.addDefault("dogs", dogs);
    }

    private void addWitherDefaults() {
        Map<String, Object> wither = new HashMap<>();
        wither.put("charged", true);
        wither.put("range", 20);
        wither.put("width", 20);
        wither.put("speed", 3);
        wither.put("skulls", 15);
        wither.put("duration-ticks", 600);
        cfg.addDefault("wither", wither);
        cfg.addDefault("wither.charged", true);
        cfg.addDefault("wither.range", 20);
        cfg.addDefault("wither.width", 20);
        cfg.addDefault("wither.speed", 3);
        cfg.addDefault("wither.skulls", 15);
        cfg.addDefault("wither.duration-ticks", 600);
    }
}
