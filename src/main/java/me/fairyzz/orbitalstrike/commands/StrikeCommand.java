package me.fairyzz.orbitalstrike.commands;

import me.fairyzz.orbitalstrike.OrbitalStrikePlugin;
import me.fairyzz.orbitalstrike.util.Msg;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * {@code /essential <strike>} — hands the player the matching strike rod.
 *
 * <p>The dispatcher removes the strike name from the argument array, so anything left
 * in {@code args} belongs to this strike (only {@code stasis} and {@code totem} take
 * {@code x y z}).
 *
 * <p>Use {@code /essential fire <strike>} to cast instantly instead.
 */
public class StrikeCommand extends CommandBase {

    private final String type;

    public StrikeCommand(OrbitalStrikePlugin plugin, String type) {
        super(plugin);
        this.type = type;
    }

    @Override
    public String describe() {
        return COORD_TYPES.contains(type)
                ? "Bind a " + type + " item to coordinates"
                : "Receive a " + type + " rod";
    }

    @Override
    public String usage() {
        return COORD_TYPES.contains(type)
                ? "/essential " + type + " <x> <y> <z>"
                : "/essential " + type;
    }

    @Override
    protected List<String> tab(CommandSender sender, String[] args) {
        return COORD_TYPES.contains(type) ? coordHint(args.length) : List.of();
    }

    @Override
    protected boolean run(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            Msg.send(sender, "\u00a7cOnly players can receive strike items.");
            return true;
        }
        giveItem(sender, player, type, args, "/essential " + type);
        return true;
    }
}
