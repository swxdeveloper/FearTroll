package com.feartroll.manager;

import com.feartroll.FearTroll;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class TrollManager {

    private final FearTroll plugin;
    private final Set<UUID> drunkPlayers = new HashSet<>();
    private final Map<UUID, BukkitTask> crashTasks = new HashMap<>();
    private final Map<UUID, BukkitTask> alcoTasks = new HashMap<>();

    private int alcoDuration;
    private int crashDuration;
    private int crashIntensity;
    private int maxParticlesPerTick;

    public TrollManager(FearTroll plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        alcoDuration = plugin.getConfig().getInt("settings.alco-duration", 60);
        crashDuration = plugin.getConfig().getInt("settings.crash-duration", 12);
        crashIntensity = Math.max(1, Math.min(5, plugin.getConfig().getInt("settings.crash-intensity", 3)));
        maxParticlesPerTick = Math.max(50, Math.min(600, plugin.getConfig().getInt("settings.max-particles-per-tick", 400)));
    }

    public void setDrunk(Player player, boolean enable) {
        UUID uuid = player.getUniqueId();

        if (enable) {
            if (drunkPlayers.contains(uuid)) {
                return;
            }
            drunkPlayers.add(uuid);
            player.addPotionEffect(new PotionEffect(PotionEffectType.NAUSEA, 20 * 30, 1, false, false, false));

            if (alcoDuration > 0) {
                BukkitTask existing = alcoTasks.remove(uuid);
                if (existing != null) {
                    existing.cancel();
                }

                BukkitTask task = new BukkitRunnable() {
                    @Override
                    public void run() {
                        drunkPlayers.remove(uuid);
                        alcoTasks.remove(uuid);
                        if (player.isOnline()) {
                            player.removePotionEffect(PotionEffectType.NAUSEA);
                        }
                    }
                }.runTaskLater(plugin, 20L * alcoDuration);

                alcoTasks.put(uuid, task);
            }
        } else {
            drunkPlayers.remove(uuid);
            BukkitTask task = alcoTasks.remove(uuid);
            if (task != null) {
                task.cancel();
            }
            player.removePotionEffect(PotionEffectType.NAUSEA);
        }
    }

    public boolean isDrunk(Player player) {
        return drunkPlayers.contains(player.getUniqueId());
    }

    public void applyDrunkLook(Player player) {
        if (!player.isOnline()) {
            return;
        }

        float yaw = player.getLocation().getYaw() + ThreadLocalRandom.current().nextFloat(-65f, 65f);
        float pitch = player.getLocation().getPitch() + ThreadLocalRandom.current().nextFloat(-40f, 40f);
        pitch = Math.max(-90f, Math.min(90f, pitch));

        Location loc = player.getLocation();
        loc.setYaw(yaw);
        loc.setPitch(pitch);
        player.teleport(loc);
    }

    public void startCrash(Player target) {
        startCrash(target, crashIntensity);
    }

    public void startCrash(Player target, int intensity) {
        stopCrash(target);

        intensity = Math.max(1, Math.min(5, intensity));
        final int totalTicks = crashDuration * 20;
        final int finalIntensity = intensity;
        final int maxPerTick = maxParticlesPerTick;

        BukkitTask task = new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (!target.isOnline() || ticks >= totalTicks) {
                    cancel();
                    crashTasks.remove(target.getUniqueId());
                    return;
                }

                Location base = target.getLocation().add(0, 1.1, 0);
                int remaining = maxPerTick;

                int dustCount = Math.min(remaining / 2, 80 + finalIntensity * 40);
                remaining -= dustCount;

                target.spawnParticle(Particle.DUST, base, dustCount,
                        2.2 + finalIntensity * 0.4, 2.2 + finalIntensity * 0.4, 2.2 + finalIntensity * 0.4, 0.08,
                        new Particle.DustOptions(Color.fromRGB(220, 20, 60), 1.8f + finalIntensity * 0.3f));

                if (remaining > 0) {
                    int dust2 = Math.min(remaining / 2, 60 + finalIntensity * 30);
                    remaining -= dust2;
                    target.spawnParticle(Particle.DUST, base, dust2,
                            2.5, 2.5, 2.5, 0.1,
                            new Particle.DustOptions(Color.fromRGB(0, 200, 255), 2.2f));
                }

                if (remaining > 30) {
                    target.spawnParticle(Particle.EXPLOSION, base, 4 + finalIntensity, 1.4, 1.4, 1.4, 0.12);
                    remaining -= 20;
                }

                if (remaining > 20 && ticks % 2 == 0) {
                    target.spawnParticle(Particle.FLASH, base, 2 + finalIntensity, 1.0, 1.0, 1.0, 0);
                    target.spawnParticle(Particle.SONIC_BOOM, base, 1 + finalIntensity / 2, 0.8, 0.8, 0.8, 0);
                }

                if (remaining > 15) {
                    target.spawnParticle(Particle.SCULK_SOUL, base, 10 + finalIntensity * 5, 1.8, 1.8, 1.8, 0.06);
                }

                ticks++;
            }
        }.runTaskTimer(plugin, 0L, 1L);

        crashTasks.put(target.getUniqueId(), task);
    }

    public void stopCrash(Player player) {
        BukkitTask task = crashTasks.remove(player.getUniqueId());
        if (task != null) {
            task.cancel();
        }
    }

    public void shuffleInventory(Player player) {
        var inv = player.getInventory();
        var contents = inv.getContents();
        for (int i = contents.length - 1; i > 0; i--) {
            int j = ThreadLocalRandom.current().nextInt(i + 1);
            var temp = contents[i];
            contents[i] = contents[j];
            contents[j] = temp;
        }
        inv.setContents(contents);
        player.updateInventory();
    }

    public void dropInventory(Player player) {
        Location loc = player.getLocation();
        var inv = player.getInventory();

        for (var item : inv.getContents()) {
            if (item != null && !item.getType().isAir()) {
                player.getWorld().dropItemNaturally(loc, item.clone());
            }
        }

        for (var item : inv.getArmorContents()) {
            if (item != null && !item.getType().isAir()) {
                player.getWorld().dropItemNaturally(loc, item.clone());
            }
        }

        var offhand = inv.getItemInOffHand();
        if (offhand != null && !offhand.getType().isAir()) {
            player.getWorld().dropItemNaturally(loc, offhand.clone());
        }

        inv.clear();
        inv.setArmorContents(null);
        inv.setItemInOffHand(null);
        player.updateInventory();
    }

    public void shutdown() {
        drunkPlayers.clear();
        crashTasks.values().forEach(BukkitTask::cancel);
        crashTasks.clear();
        alcoTasks.values().forEach(BukkitTask::cancel);
        alcoTasks.clear();
    }
}
