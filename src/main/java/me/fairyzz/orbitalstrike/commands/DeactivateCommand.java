package me.fairyzz.orbitalstrike.commands;

import me.fairyzz.orbitalstrike.OrbitalStrikePlugin;
import me.fairyzz.orbitalstrike.util.Msg;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * {@code /ondeactivate} — a player locks EssentialOB again on their own account.
 */
public class DeactivateCommand extends CommandBase {

    public DeactivateCommand(OrbitalStrikePlugin plugin) {
        super(plugin);
    }

    @Override
    public String describe() {
        return "Lock EssentialOB again on your account";
    }

    @Override
    public String usage() {
        return "/ondeactivate";
    }

    @Override
    protected boolean run(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            Msg.send(sender, "§cOnly players can deactivate themselves.");
            return true;
        }
        boolean removed = plugin.getAccess().deactivate(player);
        if (removed) {
            Msg.send(sender, "§7EssentialOB is locked again. Run §f/activate <key> §7to unlock it.");
        } else {
            Msg.send(sender, "§7You were not activated.");
        }
        return true;
    }

    @Override
    protected List<String> tab(CommandSender sender, String[] args) {
        return List.of();
    }
}
