package me.fairyzz.orbitalstrike.gui;

import org.bukkit.entity.Player;

/**
 * Placeholder for the clickable menu.
 *
 * <p>The plugin deliberately ships without an inventory implementation so it keeps
 * compiling on every Spigot/Paper API version. {@link GuiManager} uses reflection,
 * so this class can be replaced with a real GUI at any time without touching the
 * rest of the plugin.
 */
public final class MainMenu {

    private MainMenu() {
    }

    public static void open(Player player) {
        me.fairyzz.orbitalstrike.util.Msg.send(player, "§7Run §f/essential help §7to see every command.");
    }
}
