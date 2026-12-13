package me.fairyzz.orbitalstrike.gui;

import me.fairyzz.orbitalstrike.OrbitalStrikePlugin;
import me.fairyzz.orbitalstrike.util.Msg;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

/**
 * Opens the EssentialOB menu, falling back to the text command list when GUIs are
 * disabled in {@code config.yml} or opening fails for any reason.
 */
public class GuiManager {

    private final OrbitalStrikePlugin plugin;

    public GuiManager(OrbitalStrikePlugin plugin) {
        this.plugin = plugin;
    }

    public boolean isAvailable() {
        return plugin.getPluginConfig().isGuiEnabled();
    }

    public void openMain(Player player) {
        if (player == null) return;
        if (!isAvailable()) {
            Msg.send(player, "\u00a77Run \u00a7f/essential help \u00a77to see every command.");
            return;
        }
        try {
            MainMenu.open(player);
        } catch (Throwable t) {
            plugin.getLogger().warning("Could not open the EssentialOB menu: " + t);
            Msg.send(player, "\u00a77Run \u00a7f/essential help \u00a77to see every command.");
        }
    }

    /** Keeps the menu on the main thread no matter who calls this. */
    public void openAsync(Player player) {
        if (player == null) return;
        if (Bukkit.isPrimaryThread()) {
            openMain(player);
        } else {
            Bukkit.getScheduler().runTask(plugin, () -> openMain(player));
        }
    }
}
