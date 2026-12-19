package me.rexsystems.rexPlayerWarps.util;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.logging.Level;

public final class SchedulerUtils {

    private SchedulerUtils() {
    }

    public static void runSync(Plugin plugin, Runnable task) {
        Bukkit.getGlobalRegionScheduler().run(plugin, scheduledTask -> task.run());
    }

    public static void runAtLocation(Plugin plugin, Location location, Runnable task) {
        if (location == null || location.getWorld() == null) {
            runSync(plugin, task);
            return;
        }
        Bukkit.getRegionScheduler().run(plugin, location, scheduledTask -> task.run());
    }

    public static void runForPlayer(Plugin plugin, Player player, Runnable task) {
        if (player == null || task == null) {
            return;
        }
        player.getScheduler().run(plugin, scheduledTask -> task.run(), null);
    }

    public static void runForPlayerLater(Plugin plugin, Player player, Runnable task, long delayTicks) {
        if (player == null || task == null) {
            return;
        }
        long delay = Math.max(1L, delayTicks);
        player.getScheduler().runDelayed(plugin, scheduledTask -> task.run(), null, delay);
    }

    /**
     * Runs on the sender's own thread: the player's scheduler for a player, the global region otherwise.
     */
    public static void runFor(Plugin plugin, org.bukkit.command.CommandSender sender, Runnable task) {
        if (task == null) {
            return;
        }
        if (sender instanceof Player player) {
            runForPlayer(plugin, player, task);
            return;
        }
        runSync(plugin, task);
    }

    public static void runForEntity(Plugin plugin, Entity entity, Runnable task) {
        if (entity == null || task == null) {
            return;
        }
        entity.getScheduler().run(plugin, scheduledTask -> task.run(), null);
    }

    public static void runAsync(Plugin plugin, Runnable task) {
        if (plugin == null || task == null) {
            return;
        }
        Bukkit.getAsyncScheduler().runNow(plugin, scheduledTask -> {
            try {
                task.run();
            } catch (Throwable failure) {
                plugin.getLogger().log(Level.WARNING, "Async task failed", failure);
            }
        });
    }
}
