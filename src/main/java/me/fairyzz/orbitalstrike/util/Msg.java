package me.fairyzz.orbitalstrike.util;

import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

/**
 * Small helper for consistent EssentialOB styling.
 */
public final class Msg {

    public static final String PREFIX  = "§d§lEssentialOB §8» §r";
    public static final String ARROW   = "§8▸ ";
    public static final String DIVIDER = "§8§m                                        ";

    private Msg() {
    }

    public static void send(CommandSender to, String text) {
        if (to != null) to.sendMessage(PREFIX + text);
    }

    public static void raw(CommandSender to, String text) {
        if (to != null) to.sendMessage(color(text));
    }

    public static String color(String input) {
        return input == null ? "" : ChatColor.translateAlternateColorCodes('&', input);
    }

    public static String pretty(String enumName) {
        if (enumName == null) return "";
        String lower = enumName.toLowerCase().replace('_', ' ');
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }

    public static String time(long millis) {
        long seconds = Math.max(0L, millis / 1000L);
        if (seconds < 60) return seconds + "s";
        long minutes = seconds / 60;
        if (minutes < 60) return minutes + "m " + (seconds % 60) + "s";
        long hours = minutes / 60;
        return hours + "h " + (minutes % 60) + "m";
    }
}
