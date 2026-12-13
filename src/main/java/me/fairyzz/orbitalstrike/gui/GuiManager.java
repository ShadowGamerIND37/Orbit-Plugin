package me.fairyzz.orbitalstrike.gui;

import me.fairyzz.orbitalstrike.OrbitalStrikePlugin;
import me.fairyzz.orbitalstrike.util.Msg;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.lang.reflect.Method;

/**
 * Thin wrapper that keeps the hand-rolled inventory GUI optional.
 *
 * <p>If anything goes wrong while opening the menu (or GUIs are disabled in the
 * config), the player simply gets the text command list instead.
 */
public class GuiManager {

    private final OrbitalStrikePlugin plugin;
    private Method openMain;

    public GuiManager(OrbitalStrikePlugin plugin) {
        this.plugin = plugin;
        resolve();
    }

    private void resolve() {
        try {
            Class<?> menu = Class.forName("me.fairyzz.orbitalstrike.gui.MainMenu");
            openMain = menu.getMethod("open", Player.class);
        } catch (Throwable ignored) {
            openMain = null;
        }
    }

    public boolean isAvailable() {
        return openMain != null && plugin.getPluginConfig().isGuiEnabled();
    }

    public void openMain(Player player) {
        if (player == null) return;
        if (!isAvailable()) {
            Msg.send(player, "§7Run §f/essential help §7to see every command.");
            return;
        }
        try {
            openMain.invoke(null, player);
        } catch (Throwable t) {
            plugin.getLogger().warning("Could not open the EssentialOB menu: " + t.getMessage());
            Msg.send(player, "§7Run §f/essential help §7to see every command.");
        }
    }

    /** Utility used by the menu so both stay on the main thread. */
    public void openAsync(Player player) {
        if (player == null) return;
        if (Bukkit.isPrimaryThread()) {
            openMain(player);
        } else {
            Bukkit.getScheduler().runTask(plugin, () -> openMain(player));
        }
    }
}
