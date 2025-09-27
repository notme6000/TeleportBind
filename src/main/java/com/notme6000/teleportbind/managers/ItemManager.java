package com.notme6000.teleportbind.managers;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ItemManager {
    
    private final JavaPlugin plugin;
    private final NamespacedKey creatorKey;
    private final NamespacedKey bindKey;
    
    public ItemManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.creatorKey = new NamespacedKey(plugin, "teleport_bind_creator");
        this.bindKey = new NamespacedKey(plugin, "teleport_bind");
    }
    
    public ItemStack createTeleportBind(UUID creatorId, String creatorName) {
        ItemStack bindItem = new ItemStack(Material.PAPER);
        ItemMeta meta = bindItem.getItemMeta();
        
        // Set display name
        String displayName = plugin.getConfig().getString("item.display-name", "&dTeleport Bind &7[&6{creator}&7]")
                .replace("{creator}", creatorName);
        meta.displayName(Component.text(displayName.replace("&", "§")));
        
        // Set lore
        List<Component> lore = new ArrayList<>();
        for (String line : plugin.getConfig().getStringList("item.lore")) {
            lore.add(Component.text(line.replace("&", "§").replace("{creator}", creatorName)));
        }
        meta.lore(lore);
        
        // Add enchantment effect if enabled
        if (plugin.getConfig().getBoolean("item.enchantment-effect", true)) {
            meta.addEnchant(Enchantment.UNBREAKING, 1, true);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        }
        
        // Set custom model data if specified
        if (plugin.getConfig().contains("item.custom-model-data")) {
            meta.setCustomModelData(plugin.getConfig().getInt("item.custom-model-data"));
        }
        
        // Add persistent data
        meta.getPersistentDataContainer().set(bindKey, PersistentDataType.BYTE, (byte) 1);
        meta.getPersistentDataContainer().set(creatorKey, PersistentDataType.STRING, creatorId.toString());
        
        bindItem.setItemMeta(meta);
        return bindItem;
    }
    
    public boolean isTeleportBind(ItemStack item) {
        if (item == null || item.getType() != Material.PAPER) return false;
        
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return false;
        
        return meta.getPersistentDataContainer().has(bindKey, PersistentDataType.BYTE);
    }
    
    public UUID getCreatorId(ItemStack item) {
        if (!isTeleportBind(item)) return null;
        
        ItemMeta meta = item.getItemMeta();
        String creatorIdString = meta.getPersistentDataContainer().get(creatorKey, PersistentDataType.STRING);
        
        try {
            return UUID.fromString(creatorIdString);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
    
    public String getCreatorName(ItemStack item) {
        if (!isTeleportBind(item)) return null;
        
        ItemMeta meta = item.getItemMeta();
        if (meta.hasDisplayName()) {
            String displayName = meta.getDisplayName();
            // Extract creator name from display name
            if (displayName.contains("[") && displayName.contains("]")) {
                int start = displayName.indexOf('[') + 1;
                int end = displayName.indexOf(']');
                if (start < end) {
                    return displayName.substring(start, end).replace("§6", "").replace("§", "");
                }
            }
        }
        return null;
    }
}
