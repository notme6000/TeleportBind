package com.notme6000.teleportbind.managers;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.plugin.java.JavaPlugin;

public class RecipeManager {
    
    private final JavaPlugin plugin;
    private final ItemManager itemManager;
    private final NamespacedKey recipeKey;
    
    public RecipeManager(JavaPlugin plugin, ItemManager itemManager) {
        this.plugin = plugin;
        this.itemManager = itemManager;
        this.recipeKey = new NamespacedKey(plugin, "teleport_bind");
    }
    
    public void registerRecipe() {
        if (!plugin.getConfig().getBoolean("recipe.enabled", true)) {
            return;
        }
        
        // Create the result item (will be properly set when crafted)
        ItemStack result = new ItemStack(Material.PAPER);
        
        // Create shaped recipe
        ShapedRecipe recipe = new ShapedRecipe(recipeKey, result);
        
        // Define the recipe pattern
        recipe.shape("EEE", "EGE", "EEE");
        
        // Set ingredients
        recipe.setIngredient('E', Material.ENDER_PEARL);
        recipe.setIngredient('G', Material.GOLD_INGOT);
        
        // Register the recipe
        plugin.getServer().addRecipe(recipe);
    }
    
    public void unregisterRecipe() {
        plugin.getServer().removeRecipe(recipeKey);
    }
    
    public NamespacedKey getRecipeKey() {
        return recipeKey;
    }
}
