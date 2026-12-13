package me.fairyzz.orbitalstrike.commands;

import me.fairyzz.orbitalstrike.OrbitalStrikePlugin;
import me.fairyzz.orbitalstrike.util.Msg;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * {@code /essential give <player> <strike> [x y z]} and the staff-only {@code /essential setrod}.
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
        return staffOnly ? "essentialob.admin" : "essentialob.give";
    }

    @Override
    protected boolean run(CommandSender sender, String[] args) {
        if (args.length < 2) {
            Msg.send(sender, "§7Usage: §f" + usage());
            return true;
        }
        Player target = targetPlayer(sender, args[0]);
        if (target == null) return true;

        String type = args[1].toLowerCase();
        if (!isKnownStrike(type)) {
            Msg.send(sender, "§cUnknown strike type: §f" + args[1]);
            return true;
        }

        giveItem(sender, target, type, args, 2, true);
        return true;
    }

    @Override
    protected List<String> tab(CommandSender sender, String[] args) {
        if (args.length == 1) {
            return onlinePlayerNames();
        }
        if (args.length == 2) {
            return enabledStrikes();
        }
        if (args.length >= 3 && COORD_TYPES.contains(args[1].toLowerCase())) {
            return coordHint(args.length - 2);
        }
        return List.of();
    }
}
