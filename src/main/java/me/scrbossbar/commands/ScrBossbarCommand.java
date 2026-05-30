package me.scrbossbar.commands;

import me.scrbossbar.ScrBossbarPlugin;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class ScrBossbarCommand implements TabExecutor {

    private static final List<String> ACTIONS = Arrays.asList("on", "off", "toggle", "status", "ac", "kapat", "durum");

    private final ScrBossbarPlugin plugin;

    public ScrBossbarCommand(ScrBossbarPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Bu komutu sadece oyuncular kullanabilir.");
            return true;
        }

        if (args.length == 0) {
            sendStatus(player);
            sendUsage(player, label);
            return true;
        }

        String action = normalize(args[0]);
        if (isEnableAction(action)) {
            plugin.setBossBarDisabled(player, false);
            player.sendMessage(ChatColor.GREEN + "BossBar gösterimi sizin için açıldı.");
        } else if (isDisableAction(action)) {
            plugin.setBossBarDisabled(player, true);
            plugin.getBossBarManager().removeBossBar(player);
            player.sendMessage(ChatColor.YELLOW + "BossBar gösterimi sizin için kapatıldı.");
        } else if (action.equals("toggle")) {
            boolean nextDisabled = !plugin.isBossBarDisabled(player);
            plugin.setBossBarDisabled(player, nextDisabled);
            if (nextDisabled) {
                plugin.getBossBarManager().removeBossBar(player);
                player.sendMessage(ChatColor.YELLOW + "BossBar gösterimi sizin için kapatıldı.");
            } else {
                player.sendMessage(ChatColor.GREEN + "BossBar gösterimi sizin için açıldı.");
            }
        } else if (action.equals("status") || action.equals("durum")) {
            sendStatus(player);
        } else {
            player.sendMessage(ChatColor.RED + "Geçersiz argüman.");
            sendUsage(player, label);
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1) {
            return Collections.emptyList();
        }
        String prefix = normalize(args[0]);
        return ACTIONS.stream()
                .filter(action -> action.startsWith(prefix))
                .collect(Collectors.toList());
    }

    private void sendStatus(Player player) {
        boolean enabled = !plugin.isBossBarDisabled(player);
        player.sendMessage(ChatColor.GRAY + "BossBar kişisel durumunuz: "
                + (enabled ? ChatColor.GREEN + "AÇIK" : ChatColor.RED + "KAPALI"));
    }

    private void sendUsage(Player player, String label) {
        player.sendMessage(ChatColor.YELLOW + "Kullanım: /" + label + " <on|off|toggle|status>");
        player.sendMessage(ChatColor.GRAY + "Türkçe: /" + label + " <aç|kapat|durum>");
    }

    private boolean isEnableAction(String action) {
        return action.equals("on") || action.equals("ac") || action.equals("aç")
                || action.equals("enable") || action.equals("aktif");
    }

    private boolean isDisableAction(String action) {
        return action.equals("off") || action.equals("kapat") || action.equals("disable")
                || action.equals("pasif") || action.equals("kapali") || action.equals("kapalı");
    }

    private String normalize(String value) {
        return value.toLowerCase(Locale.ROOT);
    }
}
