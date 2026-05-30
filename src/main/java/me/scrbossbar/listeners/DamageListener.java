package me.scrbossbar.listeners;

import me.scrbossbar.ScrBossbarPlugin;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.entity.PlayerDeathEvent;

public class DamageListener implements Listener {

    private final ScrBossbarPlugin plugin;

    public DamageListener(ScrBossbarPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player target)) return;

        Player damager = getDamagingPlayer(event);
        Player finalDamager = damager != null && !damager.equals(target) ? damager : null;
        double finalDamage = Math.max(0.0, event.getFinalDamage());

        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (target.isDead() || !target.isOnline()) return;
            if (finalDamager != null && finalDamager.isOnline()) {
                plugin.getBossBarManager().showOrUpdateBossBar(finalDamager, target, finalDamage);
                plugin.getBossBarManager().updateBossBarIfActive(target, finalDamager.getUniqueId());
            } else {
                plugin.getBossBarManager().updateBossBarIfActive(target);
            }
        }, 1L);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDamage(EntityDamageEvent event) {
        if (event instanceof EntityDamageByEntityEvent) return;
        if (!(event.getEntity() instanceof Player target)) return;

        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (target.isDead() || !target.isOnline()) return;
            plugin.getBossBarManager().updateBossBarIfActive(target);
        }, 1L);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityRegainHealth(EntityRegainHealthEvent event) {
        if (!(event.getEntity() instanceof Player target)) return;

        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (target.isDead() || !target.isOnline()) return;
            plugin.getBossBarManager().updateBossBarIfActive(target);
        }, 1L);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        plugin.getBossBarManager().removeBossBar(event.getPlayer());
        plugin.getBossBarManager().removeBossBarsForTarget(event.getPlayer());
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        plugin.getBossBarManager().removeBossBar(event.getEntity());
        plugin.getBossBarManager().removeBossBarsForTarget(event.getEntity());
    }

    private Player getDamagingPlayer(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player player) {
            return player;
        }
        if (event.getDamager() instanceof Projectile projectile && projectile.getShooter() instanceof Player player) {
            return player;
        }
        return null;
    }
}
