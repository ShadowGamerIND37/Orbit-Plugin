package me.fairyzz.orbitalstrike.listeners;

import me.fairyzz.orbitalstrike.OrbitalStrikePlugin;
import me.fairyzz.orbitalstrike.gui.MainMenu;
import me.fairyzz.orbitalstrike.gui.ObHolder;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

/**
 * Turns clicks in the EssentialOB menu into the matching command.
 *
 * <p>The menu never performs privileged actions itself: every button dispatches a
 * normal command, which then runs through the same access gate as chat input. A player
 * who kept a stale menu open after {@code /ondeactivate} therefore just gets the usual
 * denial instead of a bypass.
 */
public class GuiListener implements Listener {

    private final OrbitalStrikePlugin plugin;

    public GuiListener(OrbitalStrikePlugin plugin) {
        this.plugin = plugin;
    }

    private static boolean isMenu(Inventory inventory) {
        return inventory != null && inventory.getHolder() instanceof ObHolder;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        Inventory top = event.getView().getTopInventory();
        if (!isMenu(top)) return;

        // Read-only menu: cancel everything, including shift-clicks into the player inventory.
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (!isMenu(event.getClickedInventory())) return;
        if (event.getClick().isKeyboardClick()) return;
        if (event.getRawSlot() != event.getSlot()) return;

        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType().isAir()) return;

        String command = MainMenu.commandOf(clicked);
        if (command == null || command.isBlank()) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.4f, 0.7f);
            return;
        }

        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.5f);
        player.closeInventory();

        // One tick later: the inventory is fully closed before the command runs.
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (!player.isOnline()) return;
            if (!plugin.getAccess().hasAccess(player)) {
                plugin.getAccess().sendDenied(player);
                return;
            }
            plugin.getServer().dispatchCommand(player, command);
        });
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        Inventory top = event.getView().getTopInventory();
        if (!isMenu(top)) return;
        for (int slot : event.getRawSlots()) {
            if (slot < top.getSize()) {
                event.setCancelled(true);
                return;
            }
        }
    }
}
