package me.fairyzz.orbitalstrike.commands;

import me.fairyzz.orbitalstrike.OrbitalStrikePlugin;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

/**
 * {@code /essential <strike>} — hands the player the matching strike rod
 * (identical to the old {@code /orbital <strike>} behaviour).
 *
 * <p>Use {@code /essential fire <strike>} to cast instantly.
 */
public class StrikeCommand extends CommandBase {

    private final String type;

    public StrikeCommand(OrbitalStrikePlugin plugin, String type) {
        super(plugin);
        this.type = type;
    }

    @Override
    public String describe() {
        return "Receive a " + type + " rod";
    }

    @Override
    public String usage() {
        return COORD_TYPES.contains(type)
                ? "/essential " + type + " <x> <y> <z>"
                : "/essential " + type;
    }

    @Override
    protected List<String> tab(CommandSender sender, String[] args) {
        if (COORD_TYPES.contains(type)) return coordHint(args.length);
        return Collections.emptyList();
    }

    @Override
    protected boolean run(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) return false;
        giveItem(sender, player, type, args, 1, false);
        return true;
    }
}
