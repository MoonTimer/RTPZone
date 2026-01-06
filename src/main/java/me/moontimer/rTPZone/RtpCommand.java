package me.moontimer.rTPZone;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public final class RtpCommand implements CommandExecutor {

    private final RTPZone plugin;

    public RtpCommand(RTPZone plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(color("&cNur Spieler koennen diesen Befehl nutzen."));
            return true;
        }

        if (!player.hasPermission("rtpzone.use")) {
            player.sendMessage(color("&cDu hast keine Berechtigung, RTP zu benutzen."));
            return true;
        }

        List<Zone> zones = new ArrayList<>(plugin.getZoneManager().getZones());
        if (zones.isEmpty()) {
            player.sendMessage(color("&cEs sind keine Zonen konfiguriert."));
            return true;
        }

        Inventory inventory = ZoneGui.create(plugin, zones);
        player.openInventory(inventory);
        return true;
    }

    private String color(String input) {
        return ChatColor.translateAlternateColorCodes('&', input);
    }
}
