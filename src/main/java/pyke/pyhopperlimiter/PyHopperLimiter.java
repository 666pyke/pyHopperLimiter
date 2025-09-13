package pyke.pyhopperlimiter;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.block.BlockState;
import org.bukkit.plugin.java.JavaPlugin;
import pyke.pyhopperlimiter.commands.HopperLimiterCommand;
import pyke.pyhopperlimiter.config.ConfigManager;
import pyke.pyhopperlimiter.listeners.HopperPlacementListener;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class PyHopperLimiter extends JavaPlugin {

    private ConfigManager configManager;
    private HopperPlacementListener listener;

    // cache for number of hoppers per chunk
    public final Map<Chunk, Integer> hopperCounts = new ConcurrentHashMap<>();

    @Override
    public void onEnable() {
        // save default config.yml if it does not exist
        saveDefaultConfig();

        // load config values
        this.configManager = new ConfigManager(this);

        // register listener
        this.listener = new HopperPlacementListener(this, configManager);
        getServer().getPluginManager().registerEvents(listener, this);

        // register command
        getCommand("hopperlimiter").setExecutor(new HopperLimiterCommand(this));


        // run initial scan on already loaded chunks
        updateHopperCounts();

        // print startup banner
        printBanner();
    }

    @Override
    public void onDisable() {
        // clear cache on shutdown
        hopperCounts.clear();
    }

    public void updateHopperCounts() {
        hopperCounts.clear();

        Bukkit.getWorlds().forEach(world -> {
            for (Chunk chunk : world.getLoadedChunks()) {
                int hoppers = 0;
                for (BlockState state : chunk.getTileEntities()) {
                    if (state.getType().name().equals("HOPPER")) {
                        hoppers++;
                    }
                }
                if (hoppers > 0) {
                    hopperCounts.put(chunk, hoppers);
                }
            }
        });

        getLogger().info("Initial scan finished. Chunks with hoppers: " + hopperCounts.size());
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    private void printBanner() {
        String name = getDescription().getName();

        getLogger().info("");
        getLogger().info("               ___ ___                                   .____    .__        .__  __                ");
        getLogger().info("______ ___.__./   |   \\  ____ ______ ______   ___________|    |   |__| _____ |__|/  |_  ___________ ");
        getLogger().info("\\____ <   |  /    ~    \\/  _ \\\\____ \\\\____ \\_/ __ \\_  __ \\    |   |  |/     \\|  \\   __\\/ __ \\_  __ \\");
        getLogger().info("|  |_> >___  \\    Y    (  <_> )  |_> >  |_> >  ___/|  | \\/    |___|  |  Y Y  \\  ||  | \\  ___/|  | \\/");
        getLogger().info("|   __// ____| \\___|_  / \\____/|   __/|   __/ \\___  >__|  |_______ \\__|__|_|  /__||__|  \\___  >__|   ");
        getLogger().info("|__|   \\/           \\/        |__|   |__|        \\/              \\/        \\/              \\/       ");
        getLogger().info("");
        getLogger().info("    " + name + " v" + getDescription().getVersion());
        getLogger().info("    Author(s): " + getDescription().getAuthors().get(0));
        getLogger().info("");
    }

}
