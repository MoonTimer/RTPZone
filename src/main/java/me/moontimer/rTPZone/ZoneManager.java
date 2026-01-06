package me.moontimer.rTPZone;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import org.bukkit.configuration.ConfigurationSection;

public final class ZoneManager {

    private final RTPZone plugin;
    private final Map<String, Zone> zones = new LinkedHashMap<>();

    public ZoneManager(RTPZone plugin) {
        this.plugin = plugin;
    }

    public void reload() {
        zones.clear();
        plugin.reloadConfig();

        ConfigurationSection zonesSection = plugin.getConfig().getConfigurationSection("zones");
        if (zonesSection == null) {
            plugin.getLogger().warning("Keine Zonen konfiguriert. Fuege Zonen in der config.yml hinzu.");
            return;
        }

        for (String id : zonesSection.getKeys(false)) {
            ConfigurationSection section = zonesSection.getConfigurationSection(id);
            if (section == null) {
                continue;
            }

            Zone zone = Zone.fromConfig(id, section, plugin.getLogger());
            if (zone != null) {
                zones.put(id, zone);
            }
        }
    }

    public Collection<Zone> getZones() {
        return Collections.unmodifiableCollection(zones.values());
    }

    public Zone getZone(String id) {
        return zones.get(id);
    }
}
