package me.moontimer.rTPZone;

import org.bukkit.NamespacedKey;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class RTPZone extends JavaPlugin {

    private ZoneManager zoneManager;
    private NamespacedKey zoneKey;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        zoneManager = new ZoneManager(this);
        zoneManager.reload();
        zoneKey = new NamespacedKey(this, "zone-id");

        getServer().getPluginManager().registerEvents(new ZoneGuiListener(this), this);

        PluginCommand command = getCommand("rtp");
        if (command != null) {
            command.setExecutor(new RtpCommand(this));
        } else {
            getLogger().warning("Befehl /rtp fehlt in der plugin.yml");
        }
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }

    public ZoneManager getZoneManager() {
        return zoneManager;
    }

    public NamespacedKey getZoneKey() {
        return zoneKey;
    }
}
