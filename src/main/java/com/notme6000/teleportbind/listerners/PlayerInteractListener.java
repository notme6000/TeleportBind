package com.notme6000.teleportbind.listeners;

import com.notme6000.teleportbind.TeleportBindPlugin;
import com.notme6000.teleportbind.managers.ItemManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.UUID;

public class PlayerInteractListener implements Listener {
    
    private final TeleportBindPlugin plugin;
    private final ItemManager itemManager;
    
    public PlayerInteractListener(TeleportBindPlugin plugin) {
        this.plugin = plugin;
        this.itemManager = plugin.getItemManager();
    }
    
    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        
        ItemStack item = event.getItem();
        if (item == null || !itemManager.isTeleportBind(item)) {
            return;
        }
        
        event.setCancelled(true);
        
        Player player = event.getPlayer();
        
        // Check permission
        if (!player.hasPermission("teleportbind.use")) {
            player.sendMessage(plugin.getConfig().getString("messages.no-permission", "&cNo permission!")
                    .replace("&", "§"));
            return;
        }
        
        // Check cooldown
        if (plugin.isOnCooldown(player.getUniqueId())) {
            long remaining = plugin.getRemainingCooldown(player.getUniqueId());
            player.sendMessage(plugin.getConfig().getString("messages.cooldown-active", "&cCooldown active!")
                    .replace("{time}", String.valueOf(remaining))
                    .replace("&", "§"));
            return;
        }
        
        // Get creator information
        UUID creatorId = itemManager.getCreatorId(item);
        String creatorName = itemManager.getCreatorName(item);
        
        if (creatorId == null) {
            player.sendMessage(plugin.getConfig().getString("messages.invalid-item", "&cInvalid teleport bind!")
                    .replace("&", "§"));
            return;
        }
        
        Player creator = plugin.getServer().getPlayer(creatorId);
        if (creator == null || !creator.isOnline()) {
            player.sendMessage(plugin.getConfig().getString("messages.creator-offline", "&cCreator is offline!")
                    .replace("&", "§"));
            return;
        }
        
        // Teleport the creator to the player's location
        creator.teleport(player.getLocation());
        
        // Send messages
        String summonMessage = plugin.getConfig().getString("messages.teleport-summoned", "&aSummoned!")
                .replace("{creator}", creatorName)
                .replace("&", "§");
        player.sendMessage(summonMessage);
        
        String teleportedMessage = plugin.getConfig().getString("messages.teleport-success", "&aYou were summoned!")
                .replace("{player}", player.getName())
                .replace("&", "§");
        creator.sendMessage(teleportedMessage);
        
        // Set cooldown
        plugin.setCooldown(player.getUniqueId());
        
        // Consume the item (reduce stack size by 1)
        if (item.getAmount() > 1) {
            item.setAmount(item.getAmount() - 1);
        } else {
            player.getInventory().setItemInMainHand(null);
        }
    }
}
