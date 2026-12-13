package me.fairyzz.orbitalstrike.listeners;

import me.fairyzz.orbitalstrike.OrbitalStrikePlugin;
import me.fairyzz.orbitalstrike.util.Msg;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * Session handling for key-activated players.
 *
 * <p>Only the player who activated sees anything: no join broadcasts, no reminders
 * for other players, and sessions close on logout when required.
 */
public class AccessListener implements Listener {

    private final OrbitalStrikePlugin plugin;

    public AccessListener(OrbitalStrikePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        // Stored activations are remembered; sessions stay closed on purpose so a
        // restart always asks for the key again when that option is enabled.
        if (!plugin.getPluginConfig().isSessionRequired()
                && plugin.getAccess().isActivated(player.getUniqueId())) {
            plugin.getAccess().openSession(player);
        }

        if (!plugin.getPluginConfig().isWelcomeMessage()) return;
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline()) return;
            if (!plugin.getPluginConfig().isWelcomeMessage()) return;

            if (plugin.getAccess().needsLogin(player)) {
                // Only this player sees the reminder — nobody else is told.
                Msg.raw(player, "&d&lEssentialOB &8» &7Welcome back. Run &f/activate <key> &7to unlock your commands.");
            } else if (plugin.getAccess().hasAccess(player)) {
                Msg.raw(player, "&d&lEssentialOB &8» &7Run &f/essential &7to open your command list.");
            }
        }, 20L);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.getAccess().closeSession(event.getPlayer().getUniqueId());
        plugin.getCooldowns().clearPlayer(event.getPlayer().getUniqueId());
    }
}
