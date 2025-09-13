package pyke.pyhopperlimiter.config;

import org.bukkit.configuration.file.FileConfiguration;
import pyke.pyhopperlimiter.PyHopperLimiter;

public class ConfigManager {

    private final PyHopperLimiter plugin;

    // config values
    private int maxHoppersPerChunk;
    private String limitReachedMessage;
    private String cooldownMessage;
    private String noPermissionMessage;
    private String reloadSuccessMessage;
    private long cooldownMillis;

    public ConfigManager(PyHopperLimiter plugin) {
        this.plugin = plugin;
        loadValues();
    }

    /**
     * Load all values from config.yml
     */
    private void loadValues() {
        FileConfiguration config = plugin.getConfig();

        this.maxHoppersPerChunk = config.getInt("max-hoppers-per-chunk", 10);
        this.limitReachedMessage = config.getString("messages.limit-reached",
                "&cYou reached the limit of %limit% hoppers in this chunk!");
        this.cooldownMessage = config.getString("messages.cooldown",
                "&ePlease wait a moment before trying again!");
        this.noPermissionMessage = config.getString("messages.no-permission",
                "&cYou don't have permission to use this command!");
        this.reloadSuccessMessage = config.getString("messages.reload-success",
                "&aPyHopperLimiter config has been reloaded!");
        this.cooldownMillis = config.getLong("cooldown-millis", 2000);
    }

    /**
     * Reload config.yml and re-read values
     */
    public void reload() {
        plugin.reloadConfig();
        loadValues();
    }

    // Getters for values
    public int getMaxHoppersPerChunk() { return maxHoppersPerChunk; }
    public String getLimitReachedMessage() { return limitReachedMessage; }
    public String getCooldownMessage() { return cooldownMessage; }
    public String getNoPermissionMessage() { return noPermissionMessage; }
    public String getReloadSuccessMessage() { return reloadSuccessMessage; }
    public long getCooldownMillis() { return cooldownMillis; }
}
