package me.fairyzz.orbitalstrike.commands;

import me.fairyzz.orbitalstrike.OrbitalStrikePlugin;
import me.fairyzz.orbitalstrike.strikes.StrikeExecutor;
import me.fairyzz.orbitalstrike.util.Msg;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.util.RayTraceResult;

import java.util.List;

/**
 * {@code /essential fire <strike>} — cast a strike at whatever the player is looking at,
 * without needing a rod in hand. Command-only access for activated players who do not
 * want to juggle items.
 */
public class FireCommand extends CommandBase {

    private final StrikeExecutor executor;

    public FireCommand(OrbitalStrikePlugin plugin) {
        super(plugin);
        this.executor = new StrikeExecutor(plugin);
    }

    @Override
    public String describe() {
        return "Cast a strike at your crosshair";
    }

    @Override
    public String usage() {
        return "/essential fire <strike>";
    }

    @Override
    protected List<String> tab(CommandSender sender, String[] args) {
        if (args.length == 1) return enabledStrikes();
        return List.of();
    }

    @Override
    protected boolean run(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) return false;
        if (args.length != 1) return false;

        String type = args[0].toLowerCase();
        if (!isKnownStrike(type)) {
            Msg.send(player, "§cUnknown strike type: §f" + args[0]);
            return true;
        }
        if (!cfg.isStrikeEnabled(type)) {
            Msg.send(player, "§cThat strike is disabled in the config.");
            return true;
        }
        if (cfg.isWorldDisabled(player.getWorld())) {
            Msg.send(player, "§cStrikes are disabled in this world.");
            return true;
        }
        if (type.equals("stasis")) {
            Msg.send(player, "§7Use §f/essential stasis <x> <y> <z> §7to bind a stasis point.");
            return true;
        }

        RayTraceResult result = player.rayTraceBlocks((double) cfg.getInt("rod.distance", 100));
        if (result == null || result.getHitBlock() == null) {
            Msg.send(player, "§cLook at a block first.");
            return true;
        }
        Block hit = result.getHitBlock();
        Location target = hit.getLocation().add(0, 60, 0);

        if (type.equals("chunkeater")) {
            executor.executeChunkEater(player, hit.getLocation());
        } else {
            executor.execute(player, player.getInventory().getItemInMainHand(), type, target);
        }
        return true;
    }
}
