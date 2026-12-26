package com.feartroll.command;

import com.feartroll.FearTroll;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class TrollCommand implements CommandExecutor, TabCompleter {

    private final FearTroll plugin;
    private static final List<String> MODES = Arrays.asList("alco", "crash", "shuffle", "drop");
    private static final List<String> INTENSITIES = Arrays.asList("1", "2", "3", "4", "5");

    public TrollCommand(FearTroll plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof ConsoleCommandSender) && !sender.hasPermission("feartroll.admin")) {
            send(sender, msg("no-permission"));
            return true;
        }

        if (args.length < 2) {
            send(sender, msg("usage"));
            return true;
        }

        String mode = args[0].toLowerCase(Locale.ROOT);
        Player target = Bukkit.getPlayerExact(args[1]);

        if (target == null || !target.isOnline()) {
            send(sender, msg("player-not-found"));
            return true;
        }

        if (sender instanceof Player player && player.getUniqueId().equals(target.getUniqueId())) {
            send(sender, msg("self-troll"));
            return true;
        }

        switch (mode) {
            case "alco" -> handleAlco(sender, target);
            case "crash" -> handleCrash(sender, target, args);
            case "shuffle" -> handleShuffle(sender, target);
            case "drop" -> handleDrop(sender, target);
            default -> send(sender, msg("usage"));
        }

        return true;
    }

    private void handleAlco(CommandSender sender, Player target) {
        var manager = plugin.getTrollManager();
        if (manager.isDrunk(target)) {
            manager.setDrunk(target, false);
            send(sender, msg("alco-disabled").replace("%player%", target.getName()));
        } else {
            manager.setDrunk(target, true);
            send(sender, msg("alco-enabled").replace("%player%", target.getName()));
        }
    }

    private void handleCrash(CommandSender sender, Player target, String[] args) {
        int intensity = plugin.getConfig().getInt("settings.crash-intensity", 3);

        if (args.length >= 3) {
            try {
                intensity = Integer.parseInt(args[2]);
                if (intensity < 1 || intensity > 5) {
                    send(sender, msg("invalid-intensity"));
                    return;
                }
            } catch (NumberFormatException e) {
                send(sender, msg("invalid-intensity"));
                return;
            }
        }

        plugin.getTrollManager().startCrash(target, intensity);
        send(sender, msg("crash-started")
                .replace("%player%", target.getName())
                .replace("%intensity%", String.valueOf(intensity)));
    }

    private void handleShuffle(CommandSender sender, Player target) {
        plugin.getTrollManager().shuffleInventory(target);
        send(sender, msg("shuffle-done").replace("%player%", target.getName()));
    }

    private void handleDrop(CommandSender sender, Player target) {
        plugin.getTrollManager().dropInventory(target);
        send(sender, msg("drop-done").replace("%player%", target.getName()));
    }

    private String msg(String key) {
        String prefix = plugin.getConfig().getString("messages.prefix", "&8[&cFearTroll&8] ");
        String message = plugin.getConfig().getString("messages." + key, "&cMessage not found: " + key);
        return message.replace("%prefix%", prefix);
    }

    private void send(CommandSender sender, String message) {
        sender.sendMessage(LegacyComponentSerializer.legacyAmpersand().deserialize(message));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!(sender instanceof ConsoleCommandSender) && !sender.hasPermission("feartroll.admin")) {
            return List.of();
        }

        if (args.length == 1) {
            return MODES.stream()
                    .filter(m -> m.startsWith(args[0].toLowerCase(Locale.ROOT)))
                    .collect(Collectors.toList());
        }

        if (args.length == 2) {
            String partial = args[1].toLowerCase(Locale.ROOT);
            List<String> names = new ArrayList<>();
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (p.getName().toLowerCase(Locale.ROOT).startsWith(partial)) {
                    names.add(p.getName());
                }
            }
            return names;
        }

        if (args.length == 3 && args[0].equalsIgnoreCase("crash")) {
            return INTENSITIES.stream()
                    .filter(i -> i.startsWith(args[2]))
                    .collect(Collectors.toList());
        }

        return List.of();
    }
}
