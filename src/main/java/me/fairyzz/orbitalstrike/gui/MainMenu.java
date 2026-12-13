package me.fairyzz.orbitalstrike.gui;

import me.fairyzz.orbitalstrike.util.Msg;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

/**
 * The clickable EssentialOB menu.
 *
 * <p>Layout (9x5):
 * <pre>
 *   row 0        strikes: nuke · stab · dogs · chunkeater · stasis · wither · totem
 *   row 1        fire shortcuts for the same strikes
 *   row 2        tools: give, rod info, status
 *   row 3        access: activate help / deactivate
 *   row 4        border
 * </pre>
 *
 * <p>Every button only ever issues a command the player is already allowed to run, so
 * clicking can never grant access that {@code AccessManager} would refuse.
 */
public final class MainMenu {

    public static final String TITLE = "\u00a78EssentialOB";

    /** Invisible marker prefixed to the lore line that stores a button's command. */
    public static final String TAG = "\u00a78\u00a7o";

    private static final String[] STRIKES = {"nuke", "stab", "dogs", "chunkeater", "stasis", "wither", "totem"};
    private static final int[] STRIKE_SLOTS = {10, 11, 12, 13, 14, 15, 16};
    private static final int[] FIRE_SLOTS   = {19, 20, 21, 22, 23, 24, 25};

    private MainMenu() {
    }

    public static void open(Player player) {
        if (player == null) return;

        ObHolder holder = new ObHolder();
        Inventory inv = Bukkit.createInventory(holder, 45, TITLE);
        holder.bind(inv);

        for (int i = 0; i < STRIKES.length; i++) {
            inv.setItem(STRIKE_SLOTS[i], button(icon(STRIKES[i]), "\u00a7d" + Msg.pretty(STRIKES[i]),
                    "essential " + STRIKES[i],
                    "\u00a77Click to receive the rod",
                    "\u00a78/essential " + STRIKES[i]));
        }
        for (int i = 0; i < STRIKES.length; i++) {
            inv.setItem(FIRE_SLOTS[i], button(Material.FIRE_CHARGE, "\u00a7cFire \u00a7f" + Msg.pretty(STRIKES[i]),
                    "essential fire " + STRIKES[i],
                    "\u00a77Cast instantly at your crosshair",
                    "\u00a78/essential fire " + STRIKES[i]));
        }

        inv.setItem(28, button(Material.CHEST, "\u00a7eGive a rod",
                "essential help",
                "\u00a77Hand an item to another player",
                "\u00a78/essential give <player> <strike>"));
        inv.setItem(29, button(Material.COMPASS, "\u00a7bYour status",
                "essential status",
                "\u00a77Access, activation, session",
                "\u00a78/essential status"));
        inv.setItem(30, button(Material.BOOK, "\u00a7fCommand list",
                "essential help",
                "\u00a77Every command as text",
                "\u00a78/essential help"));
        inv.setItem(32, button(Material.BARRIER, "\u00a7cLock again",
                "ondeactivate",
                "\u00a77Deactivate EssentialOB on this account",
                "\u00a78/ondeactivate"));

        ItemStack filler = button(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        int[] border = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 17, 18, 26, 27, 31, 33, 34, 35, 36, 37, 38, 39, 40, 41, 42, 43, 44};
        for (int slot : border) inv.setItem(slot, filler);

        player.openInventory(inv);
        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.6f, 1.4f);
    }

    private static Material icon(String strike) {
        return switch (strike) {
            case "nuke" -> Material.NETHER_STAR;
            case "stab" -> Material.IRON_PICKAXE;
            case "dogs" -> Material.BONE;
            case "chunkeater" -> Material.SPONGE;
            case "stasis" -> Material.ENDER_PEARL;
            case "wither" -> Material.WITHER_SKELETON_SKULL;
            case "totem" -> Material.TOTEM_OF_UNDYING;
            default -> Material.TNT;
        };
    }

    /** Every button carries its command as the last lore line, so clicks are unambiguous. */
    public static String commandOf(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        ItemMeta meta = item.getItemMeta();
        if (meta == null || meta.getLore() == null) return null;
        List<String> lore = meta.getLore();
        for (String line : lore) {
            if (line != null && line.startsWith(TAG)) return line.substring(TAG.length());
        }
        return null;
    }

    private static ItemStack button(Material material, String name, String command, String... loreLines) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;
        meta.setDisplayName(name);
        List<String> lore = new ArrayList<>();
        if (loreLines != null) {
            for (String line : loreLines) {
                if (line != null) lore.add(line);
            }
        }
        if (command != null) lore.add(TAG + command);
        if (!lore.isEmpty()) meta.setLore(lore);
        meta.addItemFlags(ItemFlag.values());
        item.setItemMeta(meta);
        return item;
    }
}
