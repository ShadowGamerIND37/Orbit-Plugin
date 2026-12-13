package me.fairyzz.orbitalstrike;

import me.fairyzz.orbitalstrike.access.AccessManager;
import me.fairyzz.orbitalstrike.commands.ActivateCommand;
import me.fairyzz.orbitalstrike.commands.AdminCommand;
import me.fairyzz.orbitalstrike.commands.DeactivateCommand;
import me.fairyzz.orbitalstrike.commands.EssentialCommand;
import me.fairyzz.orbitalstrike.commands.EssentialDispatcher;
import me.fairyzz.orbitalstrike.commands.FireCommand;
import me.fairyzz.orbitalstrike.commands.GiveCommand;
import me.fairyzz.orbitalstrike.commands.StrikeCommand;
import me.fairyzz.orbitalstrike.config.PluginConfig;
import me.fairyzz.orbitalstrike.gui.GuiManager;
import me.fairyzz.orbitalstrike.listeners.AccessListener;
import me.fairyzz.orbitalstrike.protect.ProtectionManager;
import me.fairyzz.orbitalstrike.listeners.ChunkEaterPlaceListener;
import me.fairyzz.orbitalstrike.listeners.ExplosionListener;
import me.fairyzz.orbitalstrike.listeners.FishingRodListener;
import me.fairyzz.orbitalstrike.listeners.GuiListener;
import me.fairyzz.orbitalstrike.listeners.InteractListener;
import me.fairyzz.orbitalstrike.listeners.TotemStasisListener;
import me.fairyzz.orbitalstrike.updater.UpdateChecker;
import org.bukkit.NamespacedKey;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class OrbitalStrikePlugin extends JavaPlugin {

    private static final String[] STRIKE_TYPES = {"nuke", "stab", "dogs", "chunkeater", "stasis", "wither", "totem"};

    private final Map<UUID, Set<UUID>> strikeTNT = new HashMap<>();
    private final Map<UUID, String> pendingStrikes = new HashMap<>();
    private final Set<UUID> trackedTNT = new HashSet<>();
    private final Map<UUID, Map<String, Long>> playerCooldowns = new HashMap<>();

    private PluginConfig pluginConfig;
    private AccessManager access;
    private GuiManager guiManager;
    private ProtectionManager protection;
    private UpdateChecker updateChecker;
    private NamespacedKey strikeTypeKey;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        pluginConfig = new PluginConfig(this);
        strikeTypeKey = new NamespacedKey(this, "strike_type");

        access = new AccessManager(this);
        guiManager = new GuiManager(this);
        protection = new ProtectionManager(this);

        updateChecker = new UpdateChecker(this);
        updateChecker.checkAsync();

        registerCommands();

        getServer().getPluginManager().registerEvents(new InteractListener(this), this);
        getServer().getPluginManager().registerEvents(new FishingRodListener(this), this);
        getServer().getPluginManager().registerEvents(updateChecker, this);
        getServer().getPluginManager().registerEvents(new ChunkEaterPlaceListener(this), this);
        getServer().getPluginManager().registerEvents(new TotemStasisListener(this), this);
        getServer().getPluginManager().registerEvents(new ExplosionListener(this), this);
        getServer().getPluginManager().registerEvents(new AccessListener(this), this);
        getServer().getPluginManager().registerEvents(new GuiListener(this), this);

        getServer().getScheduler().runTaskLater(this, () -> updateChecker.sendConsoleUpdate(), 40L);
        getLogger().info("EssentialOB enabled — /activate " + pluginConfig.getActivationKey());
    }

    private void registerCommands() {
        bind("activate", new ActivateCommand(this));
        bind("ondeactivate", new DeactivateCommand(this));
        bind("obadmin", new AdminCommand(this));

        EssentialCommand hub = new EssentialCommand(this);
        EssentialDispatcher dispatcher = new EssentialDispatcher(hub);
        for (String type : STRIKE_TYPES) {
            dispatcher.register(type, new StrikeCommand(this, type));
        }
        dispatcher.register("fire", new FireCommand(this));
        dispatcher.register("give", new GiveCommand(this, false));
        dispatcher.register("setrod", new GiveCommand(this, true));
        dispatcher.alias("rod", "give");
        bind("essential", dispatcher);
    }

    private void bind(String commandName, CommandExecutor executor) {
        PluginCommand command = getCommand(commandName);
        if (command == null) {
            getLogger().warning("Command /" + commandName + " is missing from plugin.yml");
            return;
        }
        command.setExecutor(executor);
        if (executor instanceof TabCompleter completer) command.setTabCompleter(completer);
        command.setPermission(null);
    }

    @Override
    public void onDisable() {
        if (access != null) access.save();
        strikeTNT.clear();
        pendingStrikes.clear();
        trackedTNT.clear();
        playerCooldowns.clear();
    }

    public void reloadAll() {
        pluginConfig.reload();
        access.load();
        access.clearSessions();
        protection.reload();
    }

    public PluginConfig getPluginConfig() {
        return pluginConfig;
    }

    public AccessManager getAccess() {
        return access;
    }

    public GuiManager getGuiManager() {
        return guiManager;
    }

    public ProtectionManager getProtection() {
        return protection;
    }

    public Map<UUID, Set<UUID>> getStrikeTNT() {
        return strikeTNT;
    }

    public Map<UUID, String> getPendingStrikes() {
        return pendingStrikes;
    }

    public Set<UUID> getTrackedTNT() {
        return trackedTNT;
    }

    public void tagStrikeTNT(TNTPrimed tnt, String type) {
        tnt.getPersistentDataContainer().set(strikeTypeKey, PersistentDataType.STRING, type);
        trackedTNT.add(tnt.getUniqueId());
    }

    public String getStrikeType(TNTPrimed tnt) {
        return tnt.getPersistentDataContainer().get(strikeTypeKey, PersistentDataType.STRING);
    }

    public CooldownManager getCooldowns() {
        return new CooldownManager(playerCooldowns);
    }

    public static class CooldownManager {
        private final Map<UUID, Map<String, Long>> cooldowns;

        public CooldownManager(Map<UUID, Map<String, Long>> cooldowns) {
            this.cooldowns = cooldowns;
        }

        public void put(UUID uuid, String strikeType, long timestamp) {
            cooldowns.computeIfAbsent(uuid, k -> new HashMap<>()).put(strikeType.toLowerCase(), timestamp);
        }

        public Long get(UUID uuid, String strikeType) {
            Map<String, Long> playerMap = cooldowns.get(uuid);
            return playerMap != null ? playerMap.get(strikeType.toLowerCase()) : null;
        }

        public void clearPlayer(UUID uuid) {
            cooldowns.remove(uuid);
        }
    }
}
