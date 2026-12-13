package br.com.mixedmines.hologram;

import br.com.mixedmines.MixedMinesPlugin;
import br.com.mixedmines.manager.MineManager;
import br.com.mixedmines.model.Mine;
import com.gmail.filoghost.holographicdisplays.api.Hologram;
import com.gmail.filoghost.holographicdisplays.api.HologramsAPI;
import org.bukkit.Location;
import java.util.HashMap;
import java.util.Map;

public final class MineHologramManager {
    private static final Map<String, Hologram> holograms = new HashMap<String, Hologram>();
    private MineHologramManager() { }

    public static void createHologram(Mine mine) {
        if (mine == null || mine.getPos1() == null || mine.getPos1().getWorld() == null) return;
        Location location = mine.getPos1().clone().add(0.5D, 3.0D, 0.5D);
        deleteHologram(mine.getName());
        Hologram hologram = HologramsAPI.createHologram(MixedMinesPlugin.getInstance(), location);
        holograms.put(mine.getName().toLowerCase(), hologram);
        updateHologram(mine);
    }

    public static void updateHologram(Mine mine) {
        if (mine == null) return;
        Hologram hologram = holograms.get(mine.getName().toLowerCase());
        if (hologram == null) return;
        hologram.clearLines();
        hologram.appendTextLine("§b§lMina " + mine.getName());
        hologram.appendTextLine("§7Minerado: §e" + String.format(java.util.Locale.US, "%.2f", mine.getBrokenPercentage()) + "%");
        hologram.appendTextLine("§7Reset: §c" + mine.getResetPercent() + "%");
    }

    public static void updateAll() {
        for (Mine mine : MineManager.getMines().values()) updateHologram(mine);
    }

    public static void deleteHologram(String mineName) {
        if (mineName == null) return;
        Hologram hologram = holograms.remove(mineName.toLowerCase());
        if (hologram != null) hologram.delete();
    }

    public static void deleteAll() {
        for (Hologram hologram : holograms.values()) if (hologram != null) hologram.delete();
        holograms.clear();
    }
}
