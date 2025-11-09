package com.fluxcraft.end6;

import com.fluxcraft.end6.listener.EnderChestListener;
import org.bukkit.plugin.java.JavaPlugin;

public final class End6 extends JavaPlugin {

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(new EnderChestListener(), this);

        getLogger().info("End6 has been enabled! Ender chests are now Super Ender Chests with 6 rows.");
    }

    @Override
    public void onDisable() {
        getLogger().info("End6 has been disabled.");
    }
}
