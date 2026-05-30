package me.scrbossbar.managers;

import me.scrbossbar.ScrBossbarPlugin;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class BossBarManager {

    private static final String DEFAULT_FORMAT = "&f%target% &7%health%/%max_health%";

    private final ScrBossbarPlugin plugin;
    // Hangi oyuncunun ekranında hangi hedefin BossBar'ı var?
    // Key: Viewer Player UUID, Value: ActiveBossBarData
    private final Map<UUID, ActiveBossBarData> activeBars = new HashMap<>();

    private final DecimalFormat decimalFormat = new DecimalFormat("#.##", DecimalFormatSymbols.getInstance(Locale.US));
    private final DecimalFormat integerFormat = new DecimalFormat("#", DecimalFormatSymbols.getInstance(Locale.US));

    public BossBarManager(ScrBossbarPlugin plugin) {
        this.plugin = plugin;
    }

    public void showOrUpdateBossBar(Player viewer, Player target) {
        showOrUpdateBossBar(viewer, target, -1.0);
    }

    public void showOrUpdateBossBar(Player viewer, Player target, double damage) {
        if (viewer == null || target == null || !viewer.isOnline() || !target.isOnline() || target.isDead()) {
            if (viewer != null) {
                removeBossBar(viewer);
            }
            return;
        }

        if (!plugin.getConfig().getBoolean("global-status", true) || plugin.isBossBarDisabled(viewer)) {
            removeBossBar(viewer);
            return;
        }

        ActiveBossBarData bossBarData = activeBars.get(viewer.getUniqueId());

        // Eğer farklı bir hedefe vurduysa, eski bossbar'ı sil
        if (bossBarData != null && !bossBarData.getTargetUUID().equals(target.getUniqueId())) {
            removeBossBar(viewer);
            bossBarData = null;
        }

        double maxHealth = getMaxHealth(target);
        double health = Math.max(0.0, target.getHealth() + target.getAbsorptionAmount());
        double lastDamage = damage >= 0.0 ? damage : bossBarData != null ? bossBarData.getLastDamage() : 0.0;
        boolean useDecimal = plugin.getConfig().getBoolean("bossbar.decimal-format", true);
        String title = buildTitle(target, health, maxHealth, lastDamage, useDecimal);
        double progress = clamp(health / maxHealth, 0.0, 1.0);

        BarColor barColor = determineBarColor(health);
        BarStyle barStyle = getBarStyleFromConfig();

        if (bossBarData == null) {
            BossBar bossBar = Bukkit.createBossBar(title, barColor, barStyle);
            bossBar.setProgress(progress);
            bossBar.addPlayer(viewer);

            BukkitTask task = startRemovalTask(viewer.getUniqueId());
            bossBarData = new ActiveBossBarData(bossBar, target.getUniqueId(), task, lastDamage);
            activeBars.put(viewer.getUniqueId(), bossBarData);
        } else {
            BossBar bossBar = bossBarData.getBossBar();
            bossBar.setTitle(title);
            bossBar.setProgress(progress);
            bossBar.setColor(barColor);
            bossBar.setStyle(barStyle);
            bossBarData.setLastDamage(lastDamage);

            // Süreyi yenile
            bossBarData.getTask().cancel();
            BukkitTask newTask = startRemovalTask(viewer.getUniqueId());
            bossBarData.setTask(newTask);
        }
    }

    public void updateBossBarIfActive(Player target) {
        updateBossBarIfActive(target, null);
    }

    public void updateBossBarIfActive(Player target, UUID excludedViewerId) {
        List<UUID> viewerIds = new ArrayList<>();
        for (Map.Entry<UUID, ActiveBossBarData> entry : activeBars.entrySet()) {
            if (entry.getValue().getTargetUUID().equals(target.getUniqueId())) {
                UUID viewerId = entry.getKey();
                if (excludedViewerId == null || !viewerId.equals(excludedViewerId)) {
                    viewerIds.add(viewerId);
                }
            }
        }

        for (UUID viewerId : viewerIds) {
            Player viewer = Bukkit.getPlayer(viewerId);
            if (viewer == null || !viewer.isOnline()) {
                removeBossBar(viewerId);
                continue;
            }
            showOrUpdateBossBar(viewer, target);
        }
    }

    public void removeBossBarsForTarget(Player target) {
        activeBars.entrySet().removeIf(entry -> {
            if (entry.getValue().getTargetUUID().equals(target.getUniqueId())) {
                cleanup(entry.getValue());
                return true;
            }
            return false;
        });
    }

    public void removeBossBar(Player viewer) {
        removeBossBar(viewer.getUniqueId());
    }

    private void removeBossBar(UUID viewerId) {
        ActiveBossBarData data = activeBars.remove(viewerId);
        if (data != null) {
            cleanup(data);
        }
    }

    public void removeAll() {
        for (ActiveBossBarData data : activeBars.values()) {
            cleanup(data);
        }
        activeBars.clear();
    }

    private BukkitTask startRemovalTask(UUID viewerId) {
        int duration = Math.max(1, plugin.getConfig().getInt("bossbar.duration", 5));
        return new BukkitRunnable() {
            @Override
            public void run() {
                removeBossBar(viewerId);
            }
        }.runTaskLater(plugin, duration * 20L);
    }

    private String buildTitle(Player target, double health, double maxHealth, double damage, boolean useDecimal) {
        String format = plugin.getConfig().getString("bossbar.format", DEFAULT_FORMAT);
        if (format == null || format.isBlank()) {
            format = DEFAULT_FORMAT;
        }

        String title = format.replace("%target%", target.getName())
                .replace("%health%", formatNumber(health, useDecimal))
                .replace("%max_health%", formatNumber(maxHealth, useDecimal))
                .replace("%damage%", formatNumber(Math.max(0.0, damage), useDecimal));

        return ChatColor.translateAlternateColorCodes('&', title);
    }

    private String formatNumber(double value, boolean useDecimal) {
        return useDecimal ? decimalFormat.format(value) : integerFormat.format(value);
    }

    private double getMaxHealth(Player target) {
        AttributeInstance maxHealthAttribute = target.getAttribute(Attribute.GENERIC_MAX_HEALTH);
        if (maxHealthAttribute == null || maxHealthAttribute.getValue() <= 0.0) {
            return 20.0;
        }
        return maxHealthAttribute.getValue();
    }

    private BarColor determineBarColor(double health) {
        double highThreshold = plugin.getConfig().getDouble("colors.high.threshold", 15.0);
        double mediumThreshold = plugin.getConfig().getDouble("colors.medium.threshold", 5.0);

        if (health >= highThreshold) {
            return getBarColorFromConfig("colors.high.color", BarColor.GREEN);
        } else if (health >= mediumThreshold) {
            return getBarColorFromConfig("colors.medium.color", BarColor.YELLOW);
        } else {
            return getBarColorFromConfig("colors.low.color", BarColor.RED);
        }
    }

    private BarColor getBarColorFromConfig(String path, BarColor def) {
        String colorStr = plugin.getConfig().getString(path);
        if (colorStr == null) return def;
        try {
            return BarColor.valueOf(colorStr.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            plugin.getLogger().warning("Geçersiz renk: " + colorStr + " at " + path);
            return def;
        }
    }

    private BarStyle getBarStyleFromConfig() {
        String styleStr = plugin.getConfig().getString("bossbar.style", BarStyle.SOLID.name());
        if (styleStr == null) return BarStyle.SOLID;
        try {
            return BarStyle.valueOf(styleStr.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            plugin.getLogger().warning("Geçersiz BossBar stili: " + styleStr + " at bossbar.style");
            return BarStyle.SOLID;
        }
    }

    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private void cleanup(ActiveBossBarData data) {
        data.getBossBar().removeAll();
        data.getTask().cancel();
    }

    private static class ActiveBossBarData {
        private final BossBar bossBar;
        private final UUID targetUUID;
        private BukkitTask task;
        private double lastDamage;

        public ActiveBossBarData(BossBar bossBar, UUID targetUUID, BukkitTask task, double lastDamage) {
            this.bossBar = bossBar;
            this.targetUUID = targetUUID;
            this.task = task;
            this.lastDamage = lastDamage;
        }

        public BossBar getBossBar() {
            return bossBar;
        }

        public UUID getTargetUUID() {
            return targetUUID;
        }

        public BukkitTask getTask() {
            return task;
        }

        public void setTask(BukkitTask task) {
            this.task = task;
        }

        public double getLastDamage() {
            return lastDamage;
        }

        public void setLastDamage(double lastDamage) {
            this.lastDamage = lastDamage;
        }
    }
}
