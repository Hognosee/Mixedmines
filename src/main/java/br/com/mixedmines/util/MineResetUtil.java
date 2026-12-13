package br.com.mixedmines.util;

import br.com.mixedmines.MixedMinesPlugin;
import br.com.mixedmines.model.Mine;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public final class MineResetUtil {

    private static final Set<Mine> ACTIVE_RESETS =
            Collections.synchronizedSet(new HashSet<Mine>());

    private MineResetUtil() {
    }

    public static void resetMine(final Mine mine) {
        if (mine == null || !ACTIVE_RESETS.add(mine)) return;

        final Location pos1 = mine.getPos1();
        final Location pos2 = mine.getPos2();
        if (pos1 == null || pos2 == null || pos1.getWorld() == null ||
                pos2.getWorld() == null ||
                !pos1.getWorld().getName().equalsIgnoreCase(pos2.getWorld().getName())) {
            mine.setResetting(false);
            ACTIVE_RESETS.remove(mine);
            return;
        }

        final MixedMinesPlugin plugin = MixedMinesPlugin.getInstance();
        if (plugin == null || !plugin.isEnabled()) {
            mine.setResetting(false);
            ACTIVE_RESETS.remove(mine);
            return;
        }

        final World world = pos1.getWorld();
        final int minX = Math.min(pos1.getBlockX(), pos2.getBlockX());
        final int maxX = Math.max(pos1.getBlockX(), pos2.getBlockX());
        final int minY = Math.min(pos1.getBlockY(), pos2.getBlockY());
        final int maxY = Math.max(pos1.getBlockY(), pos2.getBlockY());
        final int minZ = Math.min(pos1.getBlockZ(), pos2.getBlockZ());
        final int maxZ = Math.max(pos1.getBlockZ(), pos2.getBlockZ());

        final long widthLong = (long) maxX - (long) minX + 1L;
        final long heightLong = (long) maxY - (long) minY + 1L;
        final long depthLong = (long) maxZ - (long) minZ + 1L;
        final long maximum = Math.max(1L,
                plugin.getConfig().getLong("settings.reset-max-blocks", 250000L));

        if (widthLong <= 0L || heightLong <= 0L || depthLong <= 0L
                || widthLong > maximum
                || heightLong > maximum / widthLong
                || depthLong > maximum / (widthLong * heightLong)) {
            plugin.getLogger().warning("Reset cancelado para a mina '" + mine.getName() +
                    "': região excede o limite configurado de " + maximum + " blocos.");
            mine.setResetting(false);
            ACTIVE_RESETS.remove(mine);
            return;
        }

        final long total = widthLong * heightLong * depthLong;
        mine.setResetting(true);
        final int mined = mine.getBrokenBlocks();
        final int width = (int) widthLong;
        final int depth = (int) depthLong;

        // Move players above the mine before replacing its blocks.
        double centerX = (minX + maxX) / 2.0D + 0.5D;
        double centerZ = (minZ + maxZ) / 2.0D + 0.5D;
        double safeY = Math.min(maxY + 2.0D, world.getMaxHeight() - 2.0D);
        Location safeLocation = new Location(world, centerX, safeY, centerZ);
        if (mine.contains(safeLocation)) {
            safeLocation = world.getSpawnLocation().clone().add(0.5D, 1.0D, 0.5D);
        }
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (mine.contains(player.getLocation())) player.teleport(safeLocation);
        }

        int configuredBatch = plugin.getConfig().getInt("settings.reset-batch-size", 500);
        final int batchSize = Math.max(1, configuredBatch);

        new BukkitRunnable() {
            private long index = 0L;

            @Override
            public void run() {
                int processed = 0;
                while (index < total && processed < batchSize) {
                    int x = minX + (int) (index % width);
                    int z = minZ + (int) ((index / width) % depth);
                    int y = minY + (int) (index / ((long) width * depth));

                    Block block = world.getBlockAt(x, y, z);
                    Material material = mine.getRandomMaterial();
                    block.setType(material, false);

                    index++;
                    processed++;
                }

                if (index >= total) {
                    mine.resetStats();
                    mine.setResetting(false);
                    ACTIVE_RESETS.remove(mine);
                    cancel();

                    if (!mine.isSilent()) {
                        Bukkit.broadcastMessage("§e§lMIXEDMINES §7» A mina §a" +
                                mine.getName() + " §7foi resetada! §8(" +
                                mined + " blocos minerados)");
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }
}
