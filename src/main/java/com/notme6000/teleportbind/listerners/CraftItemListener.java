package com.notme6000.teleportbind.listeners;

import com.notme6000.teleportbind.TeleportBindPlugin;
import com.notme6000.teleportbind.managers.ItemManager;
import com.notme6000.teleportbind.managers.RecipeManager;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.inventory.ItemStack;

public class CraftItemListener implements Listener {
    
    private final TeleportBindPlugin plugin;
    private final ItemManager itemManager;
    private final RecipeManager recipeManager;
    
    public CraftItemListener(TeleportBindPlugin plugin) {
        this.plugin = plugin;
        this.itemManager = plugin.getItemManager();
        this.recipeManager = plugin.getRecipeManager();
    }
    
    @EventHandler
    public void onPrepareCraft(PrepareItemCraftEvent event) {
        if (event.getRecipe() == null) return;
        
        // Check if it's our recipe
        if (event.getRecipe().getResult().getType() == Material.PAPER) {
            CraftingInventory inventory = event.getInventory();
            
            // Verify the recipe pattern matches ours
            if (isTeleportBindRecipe(inventory)) {
                Player player = (Player) event.getView().getPlayer();
                
                // Check permission
                if (plugin.getConfig().getBoolean("recipe.permission-required", true) && 
                    !player.hasPermission("teleportbind.craft")) {
                    event.getInventory().setResult(null);
                    return;
                }
                
                // Create the actual teleport bind item
                ItemStack teleportBind = itemManager.createTeleportBind(player.getUniqueId(), player.getName());
                event.getInventory().setResult(teleportBind);
            }
        }
    }
    
    @EventHandler
    public void onCraftItem(CraftItemEvent event) {
        if (event.getRecipe() == null) return;
        
        if (event.getRecipe().getResult().getType() == Material.PAPER && 
            isTeleportBindRecipe(event.getInventory())) {
            
            Player player = (Player) event.getWhoClicked();
            
            // Send crafting message
            String message = plugin.getConfig().getString("messages.item-received", "&aYou have crafted a Teleport Bind!");
            player.sendMessage(message.replace("&", "§"));
        }
    }
    
    private boolean isTeleportBindRecipe(CraftingInventory inventory) {
        // Check if the crafting matrix matches our recipe pattern
        ItemStack[] matrix = inventory.getMatrix();
        
        // Expected pattern: EEE, EGE, EEE (E = ender pearl, G = gold ingot)
        if (matrix.length != 9) return false;
        
        for (int i = 0; i < 9; i++) {
            ItemStack item = matrix[i];
            
            // Center slot should be gold ingot
            if (i == 4) {
                if (item == null || item.getType() != Material.GOLD_INGOT) return false;
            } 
            // All other slots should be ender pearls
            else {
                if (item == null || item.getType() != Material.ENDER_PEARL) return false;
            }
        }
        
        return true;
    }
}
