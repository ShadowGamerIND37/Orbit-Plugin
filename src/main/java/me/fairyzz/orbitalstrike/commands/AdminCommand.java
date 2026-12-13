package me.fairyzz.orbitalstrike.commands;

import me.fairyzz.orbitalstrike.OrbitalStrikePlugin;
import me.fairyzz.orbitalstrike.util.Msg;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * {@code /obadmin ...} — operator tooling for the activation system.
 */
public class AdminCommand extends CommandBase {

    public AdminCommand(OrbitalStrikePlugin plugin) {
        super(plugin);
    }

    @Override
    public String describe() {
        return "Manage activations, reload, inspect the key";
    }

    @Override
    public String usage() {
        return "/obadmin <activate|deactivate|list|key|reload|unlock|lock> [player]";
    }

    @Override
    protected boolean playerOnly() {
        return false;
    }

    @Override
    protected String extraPermission() {
        return "essentialob.admin";
    }

    @Override
    protected boolean run(CommandSender sender, String[] args) {
        if (args.length == 0) {
            Msg.raw(sender, Msg.DIVIDER);
            Msg.raw(sender, "&d&lEssentialOB &7admin");
            Msg.raw(sender, "&8▸ &f/obadmin activate <player> &8— &7mark player as activated");
            Msg.raw(sender, "&8▸ &f/obadmin deactivate <player> &8— &7revoke access");
            Msg.raw(sender, "&8▸ &f/obadmin list &8— &7list activated players");
            Msg.raw(sender, "&8▸ &f/obadmin key &8— &7show the activation key");
            Msg.raw(sender, "&8▸ &f/obadmin regions &8— &7list protected strike regions");
            Msg.raw(sender, "&8▸ &f/obadmin reload &8— &7reload config & activations");
            Msg.raw(sender, "&8▸ &f/obadmin unlock &8— &7open your login session");
            Msg.raw(sender, "&8▸ &f/obadmin lock &8— &7close your login session");
            Msg.raw(sender, Msg.DIVIDER);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "activate" -> {
                Player player = args.length >= 2 ? targetPlayer(sender, args[1]) : null;
                if (player == null) return true;
                plugin.getAccess().setActivated(player.getUniqueId(), true);
                plugin.getAccess().openSession(player);
                Msg.send(sender, "§aActivated §f" + player.getName() + "§a.");
                Msg.send(player, "§aEssentialOB has been unlocked for you by staff. Run §f/essential§a.");
            }
            case "deactivate" -> {
                if (args.length < 2) {
                    Msg.send(sender, "§7Usage: §f/obadmin deactivate <player>");
                    return true;
                }
                Player online = Bukkit.getPlayer(args[1]);
                UUID uuid;
                String name;
                if (online != null) {
                    uuid = online.getUniqueId();
                    name = online.getName();
                } else {
                    OfflinePlayer offline = Bukkit.getOfflinePlayer(args[1]);
                    if (offline == null || offline.getUniqueId() == null) {
                        Msg.send(sender, "§cUnknown player: §f" + args[1]);
                        return true;
                    }
                    uuid = offline.getUniqueId();
                    name = offline.getName() == null ? args[1] : offline.getName();
                }
                boolean changed = plugin.getAccess().setActivated(uuid, false);
                Msg.send(sender, changed
                        ? "§aDeactivated §f" + name + "§a."
                        : "§7" + name + " §7was not activated.");
            }
            case "list" -> {
                Msg.raw(sender, Msg.DIVIDER);
                Msg.raw(sender, "&d&lEssentialOB &7activated players &8(&f" + plugin.getAccess().getActivatedPlayers().size() + "&8)");
                for (UUID uuid : plugin.getAccess().getActivatedPlayers()) {
                    Player online = Bukkit.getPlayer(uuid);
                    String name = online != null ? online.getName() : String.valueOf(Bukkit.getOfflinePlayer(uuid).getName());
                    Msg.raw(sender, (online != null ? "&a● &f" : "&8○ &7") + name + " &8(" + uuid + ")");
                }
                Msg.raw(sender, Msg.DIVIDER);
            }
            case "key" -> Msg.send(sender, "§7Activation key: §f" + plugin.getPluginConfig().getActivationKey());
            case "regions" -> {
                Msg.raw(sender, Msg.DIVIDER);
                Msg.raw(sender, "&d&lEssentialOB &7protected regions");
                if (plugin.getProtection().getRegions().isEmpty()) {
                    Msg.raw(sender, "&7None configured — see config.yml → protected-regions.");
                }
                for (var region : plugin.getProtection().getRegions()) {
                    Msg.raw(sender, "&8▸ &f" + region.describe());
                }
                Msg.raw(sender, Msg.DIVIDER);
            }
            case "reload" -> {
                plugin.reloadAll();
                Msg.send(sender, "§aReloaded config and activations.");
            }
            case "unlock" -> {
                if (sender instanceof Player player) {
                    plugin.getAccess().openSession(player);
                    Msg.send(sender, "§aSession opened — commands are available.");
                } else {
                    Msg.send(sender, "§cOnly players have sessions.");
                }
            }
            case "lock" -> {
                if (sender instanceof Player player) {
                    plugin.getAccess().closeSession(player.getUniqueId());
                    Msg.send(sender, "§7Session closed — run §f/activate <key> §7to unlock again.");
                } else {
                    Msg.send(sender, "§cOnly players have sessions.");
                }
            }
            default -> Msg.send(sender, "§7Unknown sub-command. Run §f/obadmin §7for help.");
        }
        return true;
    }

    @Override
    protected List<String> tab(CommandSender sender, String[] args) {
        List<String> out = new ArrayList<>();
        if (args.length == 1) {
            out.addAll(List.of("activate", "deactivate", "list", "key", "regions", "reload", "unlock", "lock"));
        } else if (args.length == 2) {
            if (args[0].equalsIgnoreCase("activate")) {
                out.addAll(onlinePlayerNames());
            } else if (args[0].equalsIgnoreCase("deactivate")) {
                out.addAll(onlinePlayerNames());
            }
        }
        return out;
    }
}
