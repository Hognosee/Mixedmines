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

public final class MineResetUtil {

    private MineResetUtil() {
    }

    public static void resetMine(final Mine mine) {
        if (mine == null || mine.isResetting()) return;

        final Location pos1 = mine.getPos1();
        final Location pos2 = mine.getPos2();
        if (pos1 == null || pos2 == null || pos1.getWorld() == null ||
                pos2.getWorld() == null ||
                !pos1.getWorld().getName().equalsIgnoreCase(pos2.getWorld().getName())) {
            return;
        }

        final World world = pos1.getWorld();
        final int minX = Math.min(pos1.getBlockX(), pos2.getBlockX());
        final int maxX = Math.max(pos1.getBlockX(), pos2.getBlockX());
        final int minY = Math.min(pos1.getBlockY(), pos2.getBlockY());
        final int maxY = Math.max(pos1.getBlockY(), pos2.getBlockY());
        final int minZ = Math.min(pos1.getBlockZ(), pos2.getBlockZ());
        final int maxZ = Math.max(pos1.getBlockZ(), pos2.getBlockZ());
        final int mined = mine.getBrokenBlocks();

        // Move players out of the region before changing blocks.
        double centerX = (minX + maxX) / 2.0D + 0.5D;
        double centerZ = (minZ + maxZ) / 2.0D + 0.5D;
        Location safe = new Location(world, centerX, maxY + 2.0D, centerZ);
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (mine.contains(player.getLocation())) {
                player.teleport(safe);
            }
        }

        final int total = mine.getVolume();
        if (total <= 0) return;

        int batchSize = MixedMinesPlugin.getInstance().getConfig()
                .getInt("settings.reset-batch-size", 500);
        if (batchSize < 1) batchSize = 500;
        final int perTick = batchSize;

        new BukkitRunnable() {
            private int index = 0;

            @Override
            public void run() {
                int processed = 0;
                while (index < total && processed < perTick) {
                    int xOffset = index % (maxX - minX + 1);
                    int zOffset = (index / (maxX - minX + 1)) % (maxZ - minZ + 1);
                    int yOffset = index / ((maxX - minX + 1) * (maxZ - minZ + 1));

                    int x = minX + xOffset;
                    int y = minY + yOffset;
                    int z = minZ + zOffset;

                    Block block = world.getBlockAt(x, y, z);
                    Material material = mine.getRandomMaterial();
                    block.setType(material, false);

                    index++;
                    processed++;
                }

                if (index >= total) {
                    mine.resetStats();
                    mine.setResetting(false);
                    cancel();

                    if (!mine.isSilent()) {
                        Bukkit.broadcastMessage("§e§lMIXEDMINES §7» A mina §a" +
                                mine.getName() + " §7foi resetada! §8(" +
                                mined + " blocos minerados)");
                    }
                }
            }
        }.runTaskTimer(MixedMinesPlugin.getInstance(), 0L, 1L);
    }
}
