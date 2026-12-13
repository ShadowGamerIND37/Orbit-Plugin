package me.fairyzz.orbitalstrike.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Single front door for {@code /essential}:
 *
 * <pre>
 *   /essential                    → command hub (GUI or text listing)
 *   /essential nuke|stab|...      → strike rods
 *   /essential give ...           → rods for other players
 *   /essential setrod ...         → staff-only rods
 *   /essential status|reload|help → hub utilities
 * </pre>
 *
 * <p>Every sub-command funnels through the same handler classes, so the access rules
 * (operators plus key-activated players only) apply everywhere.
 */
public class EssentialDispatcher implements CommandExecutor, TabCompleter {

    private final EssentialCommand hub;
    private final Map<String, CommandBase> subCommands = new LinkedHashMap<>();
    private final Map<String, CommandBase> aliases = new LinkedHashMap<>();

    public EssentialDispatcher(EssentialCommand hub) {
        this.hub = hub;
    }

    public void register(String name, CommandBase handler) {
        subCommands.put(name.toLowerCase(Locale.ROOT), handler);
    }

    public void alias(String alias, String target) {
        CommandBase handler = subCommands.get(target.toLowerCase(Locale.ROOT));
        if (handler != null) aliases.put(alias.toLowerCase(Locale.ROOT), handler);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            return hub.onCommand(sender, command, label, args);
        }
        String key = args[0].toLowerCase(Locale.ROOT);
        CommandBase target = subCommands.get(key);
        if (target == null) target = aliases.get(key);
        if (target == null) {
            return hub.onCommand(sender, command, label, args);
        }
        String[] rest = Arrays.copyOfRange(args, 1, args.length);
        return target.onCommand(sender, command, label, rest);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length <= 1) {
            List<String> keys = new ArrayList<>(subCommands.keySet());
            List<String> hubOptions = hub.onTabComplete(sender, command, alias, args);
            if (hubOptions != null) {
                for (String option : hubOptions) {
                    if (!keys.contains(option)) keys.add(option);
                }
            }
            String prefix = args.length == 0 ? "" : args[0].toLowerCase(Locale.ROOT);
            return keys.stream()
                    .filter(k -> k.startsWith(prefix))
                    .sorted()
                    .collect(Collectors.toList());
        }
        CommandBase target = subCommands.get(args[0].toLowerCase(Locale.ROOT));
        if (target == null) target = aliases.get(args[0].toLowerCase(Locale.ROOT));
        if (target == null) return hub.onTabComplete(sender, command, alias, args);
        String[] rest = Arrays.copyOfRange(args, 1, args.length);
        return target.onTabComplete(sender, command, alias, rest);
    }

    /** Used by the hub to know what to advertise. */
    public Map<String, CommandBase> getSubCommands() {
        return subCommands;
    }

    /** Convenience used by the hub's text listing. */
    public List<String> subCommandNames() {
        return new ArrayList<>(subCommands.keySet());
    }

}
