package me.fairyzz.orbitalstrike.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

/**
 * Marks an inventory as belonging to EssentialOB so click handlers can recognise it
 * without guessing from the window title (titles are not unique).
 */
public final class ObHolder implements InventoryHolder {

    private Inventory inventory;

    void bind(Inventory inventory) {
        this.inventory = inventory;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
