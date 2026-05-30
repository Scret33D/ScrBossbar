package me.scrbossbar;

import me.scrbossbar.commands.AdminScrBossbarCommand;
import me.scrbossbar.commands.ScrBossbarCommand;
import me.scrbossbar.listeners.DamageListener;
import me.scrbossbar.managers.BossBarManager;
import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public class ScrBossbarPlugin extends JavaPlugin {

    public static final String DISABLE_KEY_NAME = "bossbar_disabled";
    private static final String LEGACY_NAMESPACE = "scrutils";

    private BossBarManager bossBarManager;
    private NamespacedKey disabledPreferenceKey;
    private NamespacedKey legacyDisabledPreferenceKey;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        disabledPreferenceKey = new NamespacedKey(this, DISABLE_KEY_NAME);
        legacyDisabledPreferenceKey = NamespacedKey.fromString(LEGACY_NAMESPACE + ":" + DISABLE_KEY_NAME);
        bossBarManager = new BossBarManager(this);

        registerCommand("scrbossbar", new ScrBossbarCommand(this));
        registerCommand("adminscrbossbar", new AdminScrBossbarCommand(this));

        getServer().getPluginManager().registerEvents(new DamageListener(this), this);

        getLogger().info("ScrBossbar eklentisi aktif edildi!");
        sendConsoleBanner("aktif edildi");
    }

    @Override
    public void onDisable() {
        if (bossBarManager != null) {
            bossBarManager.removeAll();
        }
        getLogger().info("ScrBossbar eklentisi deaktif edildi!");
        sendConsoleBanner("deaktif edildi");
    }

    private void registerCommand(String name, TabExecutor executor) {
        PluginCommand command = getCommand(name);
        if (command == null) {
            getLogger().warning("plugin.yml icinde eksik komut: " + name);
            return;
        }
        command.setExecutor(executor);
        command.setTabCompleter(executor);
    }

    public boolean isBossBarDisabled(Player player) {
        PersistentDataContainer data = player.getPersistentDataContainer();
        if (legacyDisabledPreferenceKey != null && data.has(legacyDisabledPreferenceKey, PersistentDataType.BYTE)) {
            data.remove(legacyDisabledPreferenceKey);
            data.set(disabledPreferenceKey, PersistentDataType.BYTE, (byte) 1);
        }
        return data.has(disabledPreferenceKey, PersistentDataType.BYTE);
    }

    public void setBossBarDisabled(Player player, boolean disabled) {
        PersistentDataContainer data = player.getPersistentDataContainer();
        if (disabled) {
            data.set(disabledPreferenceKey, PersistentDataType.BYTE, (byte) 1);
            return;
        }
        data.remove(disabledPreferenceKey);
        if (legacyDisabledPreferenceKey != null) {
            data.remove(legacyDisabledPreferenceKey);
        }
    }

    public void reloadPluginConfig() {
        reloadConfig();
        if (bossBarManager != null) {
            bossBarManager.removeAll();
        }
    }

    public BossBarManager getBossBarManager() {
        return bossBarManager;
    }

    private void sendConsoleBanner(String state) {
        getServer().getConsoleSender().sendMessage(color("&8&l========================================"));
        getServer().getConsoleSender().sendMessage(color("&e&l          ScrBossbar v" + getDescription().getVersion()));
        getServer().getConsoleSender().sendMessage(color("&f        Gelistirici: Sercan"));
        getServer().getConsoleSender().sendMessage(color("&7      Durum: " + state));
        getServer().getConsoleSender().sendMessage(color("&8&l========================================"));
    }

    private String color(String message) {
        return ChatColor.translateAlternateColorCodes('&', message);
    }
}
