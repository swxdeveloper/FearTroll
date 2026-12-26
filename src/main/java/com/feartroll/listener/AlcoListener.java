package com.feartroll.listener;

import com.feartroll.FearTroll;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class AlcoListener implements Listener {

    private final FearTroll plugin;

    public AlcoListener(FearTroll plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onAttack(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player attacker)) {
            return;
        }

        if (!plugin.getTrollManager().isDrunk(attacker)) {
            return;
        }

        plugin.getTrollManager().applyDrunkLook(attacker);
    }
}
