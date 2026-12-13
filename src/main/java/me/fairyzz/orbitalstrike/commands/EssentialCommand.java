package me.fairyzz.orbitalstrike.commands;

import me.fairyzz.orbitalstrike.OrbitalStrikePlugin;
import me.fairyzz.orbitalstrike.util.Msg;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * {@code /essential} — the storefront of EssentialOB.
 *
 * <p>Only visible to operators and activated players; it lists every command and
 * opens the clickable GUI.
 */
public class EssentialCommand extends CommandBase {

    public EssentialCommand(OrbitalStrikePlugin plugin) {
        super(plugin);
    }

    @Override
    public String describe() {
        return "List every EssentialOB command";
    }

    @Override
    public String usage() {
        return "/essential [gui|help|reload|status]";
    }

    @Override
    protected boolean playerOnly() {
        return false;
    }

    @Override
    protected String extraPermission() {
        return null;
    }

    @Override
    protected boolean run(CommandSender sender, String[] args) {
        if (args.length == 0) {
            if (sender instanceof Player player && plugin.getPluginConfig().isGuiEnabled()) {
                plugin.getGuiManager().openMain(player);
            } else {
                printHelp(sender);
            }
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "help", "commands" -> printHelp(sender);
            case "gui", "menu" -> {
                if (sender instanceof Player player) {
                    plugin.getGuiManager().openMain(player);
                } else {
                    Msg.send(sender, "§cThe GUI is only available in-game.");
                }
            }
            case "status", "whoami" -> printStatus(sender);
            case "list" -> {
                if (!plugin.getAccess().isStaff(sender)) {
                    printHelp(sender);
                    return true;
                }
                plugin.getCommand("obadmin").execute(sender, "obadmin", new String[]{"list"});
            }
            case "activate", "deactivate" -> {
                if (!plugin.getAccess().isStaff(sender)) {
                    printHelp(sender);
                    return true;
                }
                if (args.length < 2) {
                    Msg.send(sender, "§7Usage: §f/essential " + args[0] + " <player>");
                    return true;
                }
                plugin.getCommand("obadmin").execute(sender, "obadmin", new String[]{args[0], args[1]});
            }
            case "reload" -> {
                if (!sender.hasPermission("essentialob.admin") && !plugin.getAccess().isStaff(sender)) {
                    Msg.send(sender, "§cYou don't have permission to reload EssentialOB.");
                    return true;
                }
                plugin.reloadAll();
                Msg.send(sender, "§aConfiguration and activations reloaded.");
            }
            default -> printHelp(sender);
        }
        return true;
    }

    private void printStatus(CommandSender sender) {
        Msg.raw(sender, Msg.DIVIDER);
        Msg.raw(sender, "&d&lEssentialOB &7status");
        if (sender instanceof Player player) {
            Msg.raw(sender, "&7Player: &f" + player.getName());
            Msg.raw(sender, "&7Staff: " + (plugin.getAccess().isStaff(player) ? "&ayes" : "&7no"));
            Msg.raw(sender, "&7Activated: " + (plugin.getAccess().isActivated(player.getUniqueId()) ? "&ayes" : "&7no"));
            Msg.raw(sender, "&7Session: " + (plugin.getAccess().isSessionActive(player) ? "&aopen" : "&cclosed"));
        } else {
            Msg.raw(sender, "&7Sender: &fconsole");
        }
        Msg.raw(sender, "&7Activated players: &f" + plugin.getAccess().getActivatedPlayers().size());
        Msg.raw(sender, Msg.DIVIDER);
    }

    private void printHelp(CommandSender sender) {
        boolean staff = plugin.getAccess().isStaff(sender);
        Msg.raw(sender, Msg.DIVIDER);
        Msg.raw(sender, "&d&lEssentialOB &7commands");
        Msg.raw(sender, "");
        for (String line : commandLines(sender, staff)) Msg.raw(sender, line);
        Msg.raw(sender, "");
        Msg.raw(sender, "&8Strikes are private — other players never see your activations.");
        if (!staff) {
            Msg.raw(sender, plugin.getPluginConfig().isSessionRequired()
                    ? "&8Access ends when the server restarts — run &f/activate <key>&8 again."
                    : "&8Your activation is saved and returns automatically when you rejoin.");
        }
        Msg.raw(sender, Msg.DIVIDER);
    }

    public List<String> commandLines(CommandSender sender, boolean staff) {
        List<String> lines = new ArrayList<>();
        lines.add("&7&lStrikes");
        for (String type : enabledStrikes()) {
            String coords = COORD_TYPES.contains(type) ? " &8<x> <y> <z>" : "";
            lines.add("&8▸ &f/essential " + type + coords + " &8— &7" + strikeBlurb(type));
        }
        lines.add("");
        lines.add("&7&lItems & roles");
        lines.add("&8▸ &f/essential fire <strike> &8— &7cast instantly at your crosshair");
        lines.add("&8▸ &f/essential give <player> <strike> &8— &7hand a rod to somebody else");
        if (staff) {
            lines.add("&8▸ &f/essential setrod <player> <strike> &8— &7staff-only rod delivery");
            lines.add("&8▸ &f/obadmin activate|deactivate <player> &8— &7manage access");
            lines.add("&8▸ &f/obadmin list|key|regions|reload &8— &7inspect & maintain");
            lines.add("&8▸ &f/obadmin unlock|lock &8— &7open or close your session");
        }
        lines.add("");
        lines.add("&7&lAccess");
        lines.add("&8▸ &f/activate <key> &8— &7unlock EssentialOB for yourself");
        lines.add("&8▸ &f/essential &8— &7open the clickable menu");
        lines.add("&8▸ &f/essential status &8— &7see your access state");
        lines.add("&8▸ &f/ondeactivate &8— &7lock EssentialOB again on this account");
        return lines;
    }

    private String strikeBlurb(String type) {
        return switch (type) {
            case "nuke" -> "ringed orbital bombardment";
            case "stab" -> "tunnel straight down to bedrock";
            case "dogs" -> "a pack of armoured wolves";
            case "chunkeater" -> "erase an entire chunk";
            case "stasis" -> "save a teleport point, escape later";
            case "wither" -> "skull rain that hunts players";
            case "totem" -> "totem that teleports you on pop";
            default -> "orbital strike";
        };
    }

    @Override
    protected List<String> tab(CommandSender sender, String[] args) {
        List<String> out = new ArrayList<>();
        if (args.length == 1) {
            out.addAll(List.of("help", "gui", "status", "fire", "give"));
            if (plugin.getAccess().isStaff(sender)) {
                out.addAll(List.of("reload", "list", "activate", "deactivate", "setrod"));
            }
        } else if (args.length == 2) {
            if (args[0].equalsIgnoreCase("fire")) {
                out.addAll(enabledStrikes());
            } else {
                switch (args[0].toLowerCase()) {
                    case "activate", "deactivate", "setrod", "give" -> out.addAll(onlinePlayerNames());
                    default -> { }
                }
            }
        } else if (args.length >= 3 && args[0].equalsIgnoreCase("setrod")) {
            if (args.length == 3) out.addAll(enabledStrikes());
            else out.addAll(coordHint(args.length - 2));
        } else if (args.length >= 3 && args[0].equalsIgnoreCase("give")) {
            if (args.length == 3) out.addAll(enabledStrikes());
            else out.addAll(coordHint(args.length - 2));
        }
        return out;
    }
}
