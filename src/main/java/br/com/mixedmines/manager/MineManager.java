package br.com.mixedmines.manager;

import br.com.mixedmines.model.Mine;
import br.com.mixedmines.util.LocationUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.HashMap;
import java.util.Map;

public class MineManager {

    private static final Map<String, Mine> mines = new HashMap<String, Mine>();

    public static void addMine(Mine mine) {
        if (mine != null) mines.put(mine.getName().toLowerCase(), mine);
    }

    public static Mine getMine(String name) {
        return name == null ? null : mines.get(name.toLowerCase());
    }

    public static Map<String, Mine> getMines() {
        return mines;
    }

    public static void loadMines(FileConfiguration config) {
        mines.clear();
        ConfigurationSection minesSection = config.getConfigurationSection("mines");
        if (minesSection == null) return;

        for (String mineName : minesSection.getKeys(false)) {
            ConfigurationSection section = minesSection.getConfigurationSection(mineName);
            if (section == null) continue;

            Location pos1 = LocationUtil.loadLocation(section.getConfigurationSection("pos1"));
            Location pos2 = LocationUtil.loadLocation(section.getConfigurationSection("pos2"));
            if (pos1 == null || pos2 == null || pos1.getWorld() == null ||
                    pos2.getWorld() == null ||
                    !pos1.getWorld().getName().equalsIgnoreCase(pos2.getWorld().getName())) {
                continue;
            }

            Mine mine = new Mine(mineName, pos1, pos2);
            mine.setResetPercent(Math.max(1, Math.min(100,
                    section.getInt("reset-percent", 100))));
            mine.setResetDelay(Math.max(0, section.getInt("reset-delay", 0)));
            mine.setSilent(section.getBoolean("silent", false));

            ConfigurationSection composition = section.getConfigurationSection("composition");
            if (composition != null) {
                for (String materialName : composition.getKeys(false)) {
                    Material material = Material.matchMaterial(materialName);
                    int percent = composition.getInt(materialName);
                    if (material != null && percent > 0 && percent <= 100) {
                        mine.setBlock(material, percent);
                    }
                }
            }
            addMine(mine);
        }
    }
}
