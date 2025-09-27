package com.notme6000.teleportbind;

import com.notme6000.teleportbind.listeners.PlayerInteractListener;
import com.notme6000.teleportbind.listeners.CraftItemListener;
import com.notme6000.teleportbind.managers.RecipeManager;
import com.notme6000.teleportbind.managers.ItemManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TeleportBindPlugin extends JavaPlugin {
    
    private static TeleportBindPlugin instance;
    private RecipeManager recipeManager;
    private ItemManager itemManager;
    
    // Cooldown tracking: player UUID -> last use timestamp
    private Map<UUID, Long> cooldownMap;
    
    @Override
    public void onEnable() {
        instance = this;
        this.cooldownMap = new HashMap<>();
        
        // Save default config
        saveDefaultConfig();
        
        // Initialize managers
        this.itemManager = new ItemManager(this);
        this.recipeManager = new RecipeManager(this, itemManager);
        
        // Register recipe
        recipeManager.registerRecipe();
        
        // Register events
        getServer().getPluginManager().registerEvents(new PlayerInteractListener(this), this);
        getServer().getPluginManager().registerEvents(new CraftItemListener(this), this);
        
        getLogger().info("TeleportBindPlugin has been enabled!");
    }
    
    @Override
    public void onDisable() {
        getLogger().info("TeleportBindPlugin has been disabled!");
    }
    
    public static TeleportBindPlugin getInstance() {
        return instance;
    }
    
    public ItemManager getItemManager() {
        return itemManager;
    }
    
    public RecipeManager getRecipeManager() {
        return recipeManager;
    }
    
    // Cooldown management
    public boolean isOnCooldown(UUID playerId) {
        if (!getConfig().getBoolean("cooldown.enabled", true)) return false;
        if (getServer().getPlayer(playerId).hasPermission("teleportbind.bypass")) return false;
        
        long cooldownTime = getConfig().getLong("cooldown.global-cooldown", 60) * 1000;
        Long lastUse = cooldownMap.get(playerId);
        
        if (lastUse == null) return false;
        
        return System.currentTimeMillis() - lastUse < cooldownTime;
    }
    
    public long getRemainingCooldown(UUID playerId) {
        Long lastUse = cooldownMap.get(playerId);
        if (lastUse == null) return 0;
        
        long cooldownTime = getConfig().getLong("cooldown.global-cooldown", 60) * 1000;
        long remaining = (lastUse + cooldownTime) - System.currentTimeMillis();
        
        return Math.max(0, remaining / 1000);
    }
    
    public void setCooldown(UUID playerId) {
        cooldownMap.put(playerId, System.currentTimeMillis());
    }
    
    public void removeCooldown(UUID playerId) {
        cooldownMap.remove(playerId);
    }
}
