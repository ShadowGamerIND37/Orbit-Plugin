package me.fairyzz.orbitalstrike.commands;

import me.fairyzz.orbitalstrike.OrbitalStrikePlugin;
import me.fairyzz.orbitalstrike.config.PluginConfig;
import me.fairyzz.orbitalstrike.items.StrikeRodFactory;
import me.fairyzz.orbitalstrike.strikes.StasisStrike;
import me.fairyzz.orbitalstrike.strikes.TotemStasis;
import me.fairyzz.orbitalstrike.util.Msg;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Backbone for every EssentialOB command.
 *
 * <p>The whole command surface is hidden from normal players: anything that is not
 * {@code /activate} stays invisible (and unusable) until the sender is an operator or
 * has activated with the hardcoded key.
 */
public abstract class CommandBase implements CommandExecutor, TabCompleter {

    protected static final String[] STRIKE_TYPES = {"nuke", "stab", "dogs", "chunkeater", "stasis", "wither", "totem"};
    protected static final List<String> COORD_TYPES = List.of("stasis", "totem");

    protected final OrbitalStrikePlugin plugin;
    protected final PluginConfig cfg;
    protected final StrikeRodFactory rodFactory;
    protected final StasisStrike stasisStrike;
    protected final TotemStasis totemStasis;

    protected CommandBase(OrbitalStrikePlugin plugin) {
        this.plugin = plugin;
        this.cfg = plugin.getPluginConfig();
        this.rodFactory = new StrikeRodFactory(plugin);
        this.stasisStrike = new StasisStrike(plugin);
        this.totemStasis = new TotemStasis(plugin);
    }

    // ------------------------------------------------------------------ hooks

    /** Short line shown in the /essential help listing. */
    public abstract String describe();

    /** Example usage shown in help and error messages. */
    public abstract String usage();

    /** Extra permission node (besides the base access) required for this command. */
    protected String extraPermission() {
        return null;
    }

    /**
     * Whether a key-activated player automatically satisfies {@link #extraPermission()}.
     *
     * <p>True for normal commands (activation is meant to unlock the whole suite) and
     * false for staff-only tooling such as {@code /obadmin} or {@code /essential setrod}.
     */
    protected boolean activationGrantsPermission() {
        return true;
    }

    protected boolean playerOnly() {
        return true;
    }

    /** Commands that must stay reachable even without access (only /activate). */
    protected boolean bypassAccessGate() {
        return false;
    }

    protected abstract boolean run(CommandSender sender, String[] args);

    // ------------------------------------------------------------------ entry

    @Override
    public final boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!bypassAccessGate() && !plugin.getAccess().hasAccess(sender)) {
            // Stay silent for strangers: EssentialOB is invisible to them.
            plugin.getAccess().sendDenied(sender);
            return true;
        }
        String perm = extraPermission();
        if (perm != null && !sender.hasPermission(perm) && !plugin.getAccess().isStaff(sender)
                && !(activationGrantsPermission() && plugin.getAccess().hasAccess(sender))) {
            Msg.send(sender, "§cYou don't have permission to use §f" + usage() + "§c.");
            return true;
        }
        if (playerOnly() && !(sender instanceof Player)) {
            Msg.send(sender, "§cOnly players can run this command.");
            return true;
        }
        if (!run(sender, args)) {
            Msg.send(sender, "§7Usage: §f" + usage());
            return true;
        }
        return true;
    }

    @Override
    public final List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!plugin.getAccess().hasAccess(sender)) return Collections.emptyList();
        if (extraPermission() != null && !sender.hasPermission(extraPermission())
                && !plugin.getAccess().isStaff(sender)
                && !(activationGrantsPermission() && plugin.getAccess().hasAccess(sender))) {
            return Collections.emptyList();
        }
        List<String> out = tab(sender, args);
        if (out == null) return Collections.emptyList();
        if (args.length == 0) return out;
        String last = args[args.length - 1].toLowerCase(Locale.ROOT);
        return out.stream()
                .filter(option -> option.toLowerCase(Locale.ROOT).startsWith(last))
                .sorted()
                .collect(Collectors.toList());
    }

    /** Raw completions for the current argument depth (filtered by the caller). */
    protected List<String> tab(CommandSender sender, String[] args) {
        return Collections.emptyList();
    }

    // ------------------------------------------------------------------ utils

    protected List<String> enabledStrikes() {
        List<String> enabled = new ArrayList<>();
        for (String type : STRIKE_TYPES) {
            if (cfg.isStrikeEnabled(type)) enabled.add(type);
        }
        return enabled;
    }

    protected Player targetPlayer(CommandSender sender, String name) {
        Player target = Bukkit.getPlayer(name);
        if (target == null) {
            Msg.send(sender, "§cPlayer not found: §f" + name);
        }
        return target;
    }

    protected List<String> onlinePlayerNames() {
        Collection<? extends Player> players = Bukkit.getOnlinePlayers();
        List<String> names = new ArrayList<>(players.size());
        for (Player player : players) names.add(player.getName());
        return names;
    }

    protected List<String> coordHint(int coordArg) {
        if (coordArg == 1) return List.of("<x>");
        if (coordArg == 2) return List.of("<y>");
        if (coordArg == 3) return List.of("<z>");
        return Collections.emptyList();
    }

    protected boolean isKnownStrike(String type) {
        return Arrays.asList(STRIKE_TYPES).contains(type);
    }

    /**
     * Gives a rod, or a coordinate-bound item for stasis/totem.
     *
     * @param leftover tokens that followed the strike type inside this sub-command
     *                 (empty for {@code /essential nuke}, {@code x y z} for
     *                 {@code /essential stasis x y z}); the dispatcher already
     *                 removed the sub-command name, so no offset maths is needed
     * @param prefix   literal command prefix used in usage messages, for example
     *                 {@code /essential nuke} or {@code /essential give <player> nuke}
     */
    protected void giveItem(CommandSender sender, Player target, String type, String[] leftover, String prefix) {
        if (!isKnownStrike(type)) {
            Msg.send(sender, "§cUnknown strike type: §f" + type);
            return;
        }
        if (!cfg.isStrikeEnabled(type)) {
            Msg.send(sender, "§cThat strike is disabled in the config.");
            return;
        }

        boolean coords = COORD_TYPES.contains(type);

        if (!coords) {
            if (leftover != null && leftover.length > 0) {
                Msg.send(sender, "§7Usage: §f" + prefix);
                return;
            }
            ItemStack rod = rodFactory.create(type);
            if (rod == null) {
                Msg.send(sender, "\u00a7cCould not create that item.");
                return;
            }
            giveOrDrop(target, rod);
            if (sender != target) {
                Msg.send(sender, "§aGave a §f" + Msg.pretty(type) + " §arod to §f" + target.getName() + "§a.");
            } else {
                Msg.send(sender, "§aYou received a §f" + Msg.pretty(type) + " §arod.");
            }
            return;
        }

        if (leftover == null || leftover.length != 3) {
            Msg.send(sender, "§7Usage: §f" + prefix + " <x> <y> <z>");
            return;
        }
        try {
            double x = Double.parseDouble(leftover[0]);
            double y = Double.parseDouble(leftover[1]);
            double z = Double.parseDouble(leftover[2]);
            Location from = target.getLocation();
            if (type.equals("totem")) {
                totemStasis.give(target, x, y, z);
            } else {
                ItemStack stasis = stasisStrike.create(x, y, z);
                if (stasis == null) {
                    Msg.send(sender, "\u00a7cCould not create that item.");
                    return;
                }
                stasisStrike.storeLocation(target.getUniqueId(), new Location(target.getWorld(), x, y, z));
                giveOrDrop(target, stasis);
            }
            if (sender != target) {
                Msg.send(sender, "§aGave §f" + Msg.pretty(type) + " §acoordinates to §f" + target.getName()
                        + " §8(§f" + fmt(x) + " " + fmt(y) + " " + fmt(z) + "§8)");
            } else {
                Msg.send(sender, "§aBound §f" + Msg.pretty(type) + " §ato §f" + fmt(x) + " " + fmt(y) + " " + fmt(z)
                        + (from == null || from.getWorld() == null ? "" : " §8in §f" + from.getWorld().getName()) + "§a.");
            }
        } catch (NumberFormatException e) {
            Msg.send(sender, "§cInvalid coordinates.");
        }
    }

    /** Adds to the inventory, dropping anything that does not fit instead of losing it. */
    protected void giveOrDrop(Player target, ItemStack item) {
        if (item == null) return;
        Map<Integer, ItemStack> leftover = target.getInventory().addItem(item);
        for (Map.Entry<Integer, ItemStack> entry : leftover.entrySet()) {
            target.getWorld().dropItemNaturally(target.getLocation(), entry.getValue());
        }
    }

    private static String fmt(double value) {
        return value == Math.floor(value) && !Double.isInfinite(value)
                ? String.valueOf((long) value)
                : String.format(Locale.ROOT, "%.2f", value);
    }
}
