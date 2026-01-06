package me.moontimer.rTPZone;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.event.player.PlayerTeleportEvent;

public final class ZoneGuiListener implements Listener {

    private final RTPZone plugin;

    public ZoneGuiListener(RTPZone plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        Inventory topInventory = event.getView().getTopInventory();
        if (!(topInventory.getHolder() instanceof ZoneGuiHolder)) {
            return;
        }

        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        Inventory clickedInventory = event.getClickedInventory();
        if (clickedInventory == null || !clickedInventory.equals(topInventory)) {
            return;
        }

        ItemStack item = event.getCurrentItem();
        if (item == null || item.getType().isAir()) {
            return;
        }

        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return;
        }

        NamespacedKey key = plugin.getZoneKey();
        String zoneId = meta.getPersistentDataContainer().get(key, PersistentDataType.STRING);
        if (zoneId == null || zoneId.isEmpty()) {
            return;
        }

        Zone zone = plugin.getZoneManager().getZone(zoneId);
        if (zone == null) {
            player.sendMessage(color("&cDiese Zone existiert nicht mehr."));
            return;
        }

        if (!zone.isEnabled()) {
            player.sendMessage(color("&cDiese Zone ist deaktiviert."));
            return;
        }

        if (!zone.getPermission().isEmpty() && !hasZonePermission(player, zone.getPermission())) {
            player.sendMessage(color("&cDu hast keine Berechtigung fuer diese Zone."));
            return;
        }

        Location target = zone.createRandomLocation(plugin.getLogger());
        if (target == null) {
            player.sendMessage(color("&cDie Welt fuer diese Zone konnte nicht geladen werden."));
            return;
        }

        player.closeInventory();
        player.teleport(target, PlayerTeleportEvent.TeleportCause.PLUGIN);
        player.sendMessage(color("&aTeleportiert nach " + zone.getName() + "&a."));
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        Inventory topInventory = event.getView().getTopInventory();
        if (topInventory.getHolder() instanceof ZoneGuiHolder) {
            event.setCancelled(true);
        }
    }

    private boolean hasZonePermission(Player player, String permission) {
        return player.hasPermission(permission) || player.hasPermission("rtpzone.zone.*");
    }

    private String color(String input) {
        return ChatColor.translateAlternateColorCodes('&', input);
    }
}
