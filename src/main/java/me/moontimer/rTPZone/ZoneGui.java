package me.moontimer.rTPZone;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public final class ZoneGui {

    private static final int MAX_SLOTS = 54;

    private ZoneGui() {
    }

    public static Inventory create(RTPZone plugin, List<Zone> zones) {
        int size = calculateInventorySize(zones.size());
        if (zones.size() > MAX_SLOTS) {
            plugin.getLogger().warning("Mehr als 54 Zonen konfiguriert, weitere Zonen werden nicht angezeigt.");
        }

        FileConfiguration config = plugin.getConfig();
        String title = color(config.getString("gui.title", "&8RTP Zones"));

        ZoneGuiHolder holder = new ZoneGuiHolder();
        Inventory inventory = Bukkit.createInventory(holder, size, title);
        holder.setInventory(inventory);

        NamespacedKey key = plugin.getZoneKey();
        int slot = 0;
        for (Zone zone : zones) {
            if (slot >= size) {
                break;
            }

            ItemStack item = createZoneItem(zone, key);
            inventory.setItem(slot, item);
            slot++;
        }

        return inventory;
    }

    private static ItemStack createZoneItem(Zone zone, NamespacedKey key) {
        Material material = zone.isEnabled() ? zone.getIcon() : Material.BARRIER;
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return item;
        }

        String displayName = zone.getName();
        if (!zone.isEnabled()) {
            displayName = displayName + " &7(deaktiviert)";
        }
        meta.setDisplayName(color(displayName));

        List<String> lore = new ArrayList<>();
        lore.add(color("&7Welt: &f" + zone.getWorldName()));
        lore.add(color("&7X: &f" + zone.getMinX() + " .. " + zone.getMaxX()));
        lore.add(color("&7Z: &f" + zone.getMinZ() + " .. " + zone.getMaxZ()));
        if (!zone.isEnabled()) {
            lore.add(color("&cDiese Zone ist deaktiviert."));
        }
        meta.setLore(lore);

        meta.getPersistentDataContainer().set(key, PersistentDataType.STRING, zone.getId());
        item.setItemMeta(meta);
        return item;
    }

    private static int calculateInventorySize(int zoneCount) {
        int rows = (int) Math.ceil(zoneCount / 9.0);
        rows = Math.min(Math.max(rows, 1), 6);
        return rows * 9;
    }

    private static String color(String input) {
        return ChatColor.translateAlternateColorCodes('&', input);
    }
}
