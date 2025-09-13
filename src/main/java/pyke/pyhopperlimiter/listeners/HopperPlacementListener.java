package pyke.pyhopperlimiter.listeners;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Chunk;
import org.bukkit.Material;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import pyke.pyhopperlimiter.PyHopperLimiter;
import pyke.pyhopperlimiter.config.ConfigManager;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class HopperPlacementListener implements Listener {

    private final PyHopperLimiter plugin;
    private final ConfigManager config;
    private final Map<UUID, Long> cooldowns = new ConcurrentHashMap<>();

    public HopperPlacementListener(PyHopperLimiter plugin, ConfigManager config) {
        this.plugin = plugin;
        this.config = config;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        if (event.getBlock().getType() != Material.HOPPER) return;
        Player player = event.getPlayer();

        if (player.hasPermission("pyhopperlimiter.bypass")) return;

        Chunk chunk = event.getBlock().getChunk();
        int hoppersInChunk = getOrScanHoppersInChunk(chunk);

        if (hoppersInChunk > config.getMaxHoppersPerChunk()) {
            event.setCancelled(true);
            sendCooledMessage(player, config.getLimitReachedMessage()
                    .replace("%limit%", String.valueOf(config.getMaxHoppersPerChunk())));
        } else {
            plugin.hopperCounts.put(chunk, hoppersInChunk + 1);
        }
    }


    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if (event.getBlock().getType() != Material.HOPPER) return;
        Chunk chunk = event.getBlock().getChunk();

        int hoppersInChunk = getOrScanHoppersInChunk(chunk);

        if (hoppersInChunk > 1) {
            plugin.hopperCounts.put(chunk, hoppersInChunk - 1);
        } else {
            plugin.hopperCounts.remove(chunk);
        }
    }


    private void sendCooledMessage(Player player, String message) {
        long now = Instant.now().toEpochMilli();
        UUID uuid = player.getUniqueId();

        if (!cooldowns.containsKey(uuid) || now - cooldowns.get(uuid) > config.getCooldownMillis()) {
            // First time or cooldown expired → send main message
            Component formatted = LegacyComponentSerializer.legacyAmpersand().deserialize(message);
            player.sendMessage(formatted);
            cooldowns.put(uuid, now);
        } else {
            // Cooldown active → send cooldown message
            Component formatted = LegacyComponentSerializer.legacyAmpersand().deserialize(config.getCooldownMessage());
            player.sendMessage(formatted);
        }
    }

    /// Scan chunk method

    private int getOrScanHoppersInChunk(Chunk chunk) {
        // if already cached, return
        if (plugin.hopperCounts.containsKey(chunk)) {
            return plugin.hopperCounts.get(chunk);
        }

        // scan tile entities (efficient)
        int hoppers = 0;
        for (BlockState state : chunk.getTileEntities()) {
            if (state.getType() == Material.HOPPER) {
                hoppers++;
            }
        }

        plugin.hopperCounts.put(chunk, hoppers);
        return hoppers;
    }



}
