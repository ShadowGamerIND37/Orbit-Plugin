package me.fairyzz.orbitalstrike.commands;

import me.fairyzz.orbitalstrike.OrbitalStrikePlugin;
import me.fairyzz.orbitalstrike.util.Msg;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * {@code /essential give <player> <strike> [x y z]} and the staff-only
 * {@code /essential setrod <player> <strike> [x y z]}.
 *
 * <p>Activated players may use {@code give}; {@code setrod} always requires
 * {@code essentialob.admin} or operator status.
 */
public class GiveCommand extends CommandBase {

    private final boolean staffOnly;

    public GiveCommand(OrbitalStrikePlugin plugin, boolean staffOnly) {
        super(plugin);
        this.staffOnly = staffOnly;
    }

    @Override
    public String describe() {
        return staffOnly ? "Staff-only rod delivery" : "Give another player a strike rod";
    }

    @Override
    public String usage() {
        return staffOnly
                ? "/essential setrod <player> <strike> [x y z]"
                : "/essential give <player> <strike> [x y z]";
    }

    @Override
    protected String extraPermission() {
        return staffOnly ? "essentialob.admin" : null;
    }

    /** Rod delivery to other players is a normal perk of activation; setrod stays staff-only. */
    @Override
    protected boolean activationGrantsPermission() {
        return !staffOnly;
    }

    @Override
    protected boolean run(CommandSender sender, String[] args) {
        if (args.length < 2) {
            Msg.send(sender, "\u00a77Usage: \u00a7f" + usage());
            return true;
        }
        Player target = targetPlayer(sender, args[0]);
        if (target == null) return true;

        String type = args[1].toLowerCase();
        if (!isKnownStrike(type)) {
            Msg.send(sender, "\u00a7cUnknown strike type: \u00a7f" + args[1]);
            return true;
        }

        String[] leftover = new String[args.length - 2];
        System.arraycopy(args, 2, leftover, 0, leftover.length);
        String prefix = (staffOnly ? "/essential setrod <player> " : "/essential give <player> ") + type;
        giveItem(sender, target, type, leftover, prefix);

        if (sender != target && !staffOnly && !sender.hasPermission("essentialob.admin")) {
            Msg.send(target, "\u00a77You received an EssentialOB item from \u00a7f" + sender.getName() + "\u00a77.");
        }
        return true;
    }

    @Override
    protected List<String> tab(CommandSender sender, String[] args) {
        if (args.length == 1) return onlinePlayerNames();
        if (args.length == 2) return enabledStrikes();
        if (args.length >= 3 && COORD_TYPES.contains(args[1].toLowerCase())) {
            return coordHint(args.length - 2);
        }
        return List.of();
    }
}
