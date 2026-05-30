package me.scrbossbar.commands;

import me.scrbossbar.ScrBossbarPlugin;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class AdminScrBossbarCommand implements TabExecutor {

    private static final String ADMIN_PERMISSION = "scrbossbar.admin";
    private static final String LEGACY_ADMIN_PERMISSION = "scrutils.admin";
    private static final List<String> ACTIONS = Arrays.asList("reload", "on", "off", "status");

    private final ScrBossbarPlugin plugin;

    public AdminScrBossbarCommand(ScrBossbarPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission(ADMIN_PERMISSION) && !sender.hasPermission(LEGACY_ADMIN_PERMISSION)) {
            sender.sendMessage(ChatColor.RED + "Bunun için yetkiniz yok.");
            return true;
        }

        if (args.length == 0) {
            sendUsage(sender, label);
            return true;
        }

        String action = args[0].toLowerCase(Locale.ROOT);
        if (action.equals("reload")) {
            plugin.reloadPluginConfig();
            sender.sendMessage(ChatColor.GREEN + "ScrBossbar ayarları yeniden yüklendi. Aktif BossBar kayıtları temizlendi.");
        } else if (action.equals("on")) {
            plugin.getConfig().set("global-status", true);
            plugin.saveConfig();
            sender.sendMessage(ChatColor.GREEN + "ScrBossbar BossBar özelliği tüm sunucu için AÇILDI.");
        } else if (action.equals("off")) {
            plugin.getConfig().set("global-status", false);
            plugin.saveConfig();
            plugin.getBossBarManager().removeAll();
            sender.sendMessage(ChatColor.RED + "ScrBossbar BossBar özelliği tüm sunucu için KAPATILDI.");
        } else if (action.equals("status")) {
            boolean enabled = plugin.getConfig().getBoolean("global-status", true);
            sender.sendMessage(ChatColor.GRAY + "ScrBossbar genel durum: "
                    + (enabled ? ChatColor.GREEN + "AÇIK" : ChatColor.RED + "KAPALI"));
        } else {
            sender.sendMessage(ChatColor.RED + "Geçersiz argüman.");
            sendUsage(sender, label);
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1 || (!sender.hasPermission(ADMIN_PERMISSION) && !sender.hasPermission(LEGACY_ADMIN_PERMISSION))) {
            return Collections.emptyList();
        }
        String prefix = args[0].toLowerCase(Locale.ROOT);
        return ACTIONS.stream()
                .filter(action -> action.startsWith(prefix))
                .collect(Collectors.toList());
    }

    private void sendUsage(CommandSender sender, String label) {
        sender.sendMessage(ChatColor.YELLOW + "Kullanım: /" + label + " <reload|on|off|status>");
    }
}
