package me.fairyzz.orbitalstrike.commands;

import me.fairyzz.orbitalstrike.OrbitalStrikePlugin;
import me.fairyzz.orbitalstrike.access.AccessManager;
import me.fairyzz.orbitalstrike.util.Msg;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

/**
 * {@code /activate <key>} — the only command normal players can reach.
 *
 * <p>Typing the hardcoded key unlocks the full EssentialOB command list for that player
 * only. Other players do not see the list, and the activated player's strikes are
 * private (other players receive no broadcasts).
 */
public class ActivateCommand extends CommandBase {

    /**
     * Activation is the one command that must always be reachable, so it ignores
     * the normal access gate (but never reveals anything before a correct key).
     */
    @Override
    protected boolean bypassAccessGate() {
        return true;
    }

    public ActivateCommand(OrbitalStrikePlugin plugin) {
        super(plugin);
    }

    @Override
    public String describe() {
        return "Unlock EssentialOB with your secret key";
    }

    @Override
    public String usage() {
        return "/activate <key>";
    }

    @Override
    protected boolean run(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            Msg.send(sender, "§cOnly players can activate.");
            return true;
        }

        if (args.length == 0) {
            Msg.raw(player, Msg.DIVIDER);
            Msg.raw(player, "&d&lEssentialOB &7— activation");
            Msg.raw(player, "&7Usage: &f/activate <key>");
            if (plugin.getAccess().isStaff(player)) {
                Msg.raw(player, "&7You already have full access as staff.");
            } else if (plugin.getAccess().isActivated(player.getUniqueId())) {
                Msg.raw(player, "&aYou are already activated.");
                Msg.raw(player, "&7Run &f/essential &7to open the command list.");
            }
            Msg.raw(player, Msg.DIVIDER);
            return true;
        }

        String supplied = args[0];
        for (int i = 1; i < args.length; i++) supplied += args[i];
        AccessManager.ActivateResult result = plugin.getAccess().activate(player, supplied);
        switch (result) {
            case SUCCESS -> {
                Msg.raw(player, Msg.DIVIDER);
                Msg.raw(player, "&d&lEssentialOB &7— activated");
                Msg.raw(player, "&aThe key was accepted. The command list is now unlocked for you.");
                Msg.raw(player, "&7Run &f/essential &7to see everything you can do.");
                Msg.raw(player, "&8Only you can see and use these commands.");
                Msg.raw(player, Msg.DIVIDER);
                plugin.getGuiManager().openMain(player);
                playChime(player);
            }
            case ALREADY_ACTIVE -> {
                Msg.send(player, "§aYou are already activated. Run §f/essential §ato open the menu.");
                plugin.getGuiManager().openMain(player);
            }
            case WRONG_KEY -> {
                Msg.send(player, "§cThat key is not valid. Format: §fXXXX-XX-XX-XX-XX-XX");
                if (plugin.getPluginConfig().isLogFailedKeys()) {
                    plugin.getLogger().info("Failed activation attempt from " + player.getName()
                            + " (§7" + player.getUniqueId() + "§r)");
                }
                playDeny(player);
            }
            default -> Msg.send(player, "§cOnly players can activate.");
        }
        return true;
    }

    private void playChime(Player player) {
        if (!plugin.getPluginConfig().isActivationSounds()) return;
        player.playSound(player.getLocation(), org.bukkit.Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1.2f);
    }

    private void playDeny(Player player) {
        if (!plugin.getPluginConfig().isActivationSounds()) return;
        player.playSound(player.getLocation(), org.bukkit.Sound.BLOCK_NOTE_BLOCK_BASS, 1f, 0.6f);
    }

    @Override
    protected List<String> tab(CommandSender sender, String[] args) {
        return Collections.emptyList();
    }
}
