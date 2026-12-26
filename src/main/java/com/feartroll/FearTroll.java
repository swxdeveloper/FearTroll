package com.feartroll;

import com.feartroll.command.TrollCommand;
import com.feartroll.listener.AlcoListener;
import com.feartroll.manager.TrollManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class FearTroll extends JavaPlugin {

    private TrollManager trollManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.trollManager = new TrollManager(this);

        TrollCommand command = new TrollCommand(this);
        getCommand("troll").setExecutor(command);
        getCommand("troll").setTabCompleter(command);

        getServer().getPluginManager().registerEvents(new AlcoListener(this), this);

        getLogger().info("");
        getLogger().info("  ███████╗███████╗ █████╗ ██████╗ ████████╗██████╗  ██████╗ ██╗     ██╗     ");
        getLogger().info("  ██╔════╝██╔════╝██╔══██╗██╔══██╗╚══██╔══╝██╔══██╗██╔═══██╗██║     ██║     ");
        getLogger().info("  █████╗  █████╗  ███████║██████╔╝   ██║   ██████╔╝██║   ██║██║     ██║     ");
        getLogger().info("  ██╔══╝  ██╔══╝  ██╔══██║██╔══██╗   ██║   ██╔══██╗██║   ██║██║     ██║     ");
        getLogger().info("  ██║     ███████╗██║  ██║██║  ██║   ██║   ██║  ██║╚██████╔╝███████╗███████╗");
        getLogger().info("  ╚═╝     ╚══════╝╚═╝  ╚═╝╚═╝  ╚═╝   ╚═╝   ╚═╝  ╚═╝ ╚═════╝ ╚══════╝╚══════╝");
        getLogger().info("");
        getLogger().info("  FearTroll v" + getDescription().getVersion() + " enabled");
        getLogger().info("");
    }

    @Override
    public void onDisable() {
        if (trollManager != null) {
            trollManager.shutdown();
        }
        getLogger().info("FearTroll disabled");
    }

    public TrollManager getTrollManager() {
        return trollManager;
    }

    public void reloadPluginConfig() {
        reloadConfig();
        trollManager.reload();
    }
}
