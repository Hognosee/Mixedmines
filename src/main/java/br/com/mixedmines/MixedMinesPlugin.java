package br.com.mixedmines;

import br.com.mixedmines.command.MixedMinesCommand;
import br.com.mixedmines.command.MixedMinesTabCompleter;
import br.com.mixedmines.hologram.MineHologramManager;
import br.com.mixedmines.listener.MineBlockBreakListener;
import br.com.mixedmines.listener.SelectionListener;
import br.com.mixedmines.manager.MineManager;
import br.com.mixedmines.manager.MinesFileManager;
import br.com.mixedmines.model.Mine;
import br.com.mixedmines.placeholder.MixedMinesPlaceholder;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class MixedMinesPlugin extends JavaPlugin {
    private static MixedMinesPlugin instance;
    private MinesFileManager minesFileManager;
    private int hologramTaskId = -1;
    private boolean hologramsAvailable = false;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        minesFileManager = new MinesFileManager(this);
        MineManager.loadMines(minesFileManager.getConfig());
        MixedMinesCommand executor = new MixedMinesCommand(this);
        getCommand("mixedmines").setExecutor(executor);
        getCommand("mixedmines").setTabCompleter(new MixedMinesTabCompleter(this));
        getServer().getPluginManager().registerEvents(new MineBlockBreakListener(), this);
        getServer().getPluginManager().registerEvents(new SelectionListener(), this);

        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new MixedMinesPlaceholder(this).register();
            getLogger().info("Hook com PlaceholderAPI habilitado.");
        } else {
            getLogger().info("PlaceholderAPI não encontrada; hook ignorado.");
        }
        setupHolograms();
        getLogger().info("MixedMines habilitado. Minas carregadas: " + MineManager.getMines().size());
    }

    private void setupHolograms() {
        if (hologramTaskId != -1) {
            Bukkit.getScheduler().cancelTask(hologramTaskId);
            hologramTaskId = -1;
        }
        if (hologramsAvailable) {
            MineHologramManager.deleteAll();
            hologramsAvailable = false;
        }
        if (!getConfig().getBoolean("holograms.enabled", true)) return;
        if (Bukkit.getPluginManager().getPlugin("HolographicDisplays") == null) {
            getLogger().info("HolographicDisplays não encontrado; hologramas desativados.");
            return;
        }
        hologramsAvailable = true;
        for (Mine mine : MineManager.getMines().values()) MineHologramManager.createHologram(mine);
        long interval = Math.max(1L, getConfig().getLong("holograms.update-ticks", 40L));
        hologramTaskId = Bukkit.getScheduler().scheduleSyncRepeatingTask(this, new Runnable() {
            @Override public void run() { MineHologramManager.updateAll(); }
        }, interval, interval);
    }

    @Override
    public void onDisable() {
        if (hologramTaskId != -1) {
            Bukkit.getScheduler().cancelTask(hologramTaskId);
            hologramTaskId = -1;
        }
        if (hologramsAvailable) {
            MineHologramManager.deleteAll();
            hologramsAvailable = false;
        }
        if (minesFileManager != null) minesFileManager.save();
        MineManager.getMines().clear();
        instance = null;
    }

    public void reloadPlugin() {
        reloadConfig();
        minesFileManager.reload();
        MineManager.loadMines(minesFileManager.getConfig());
        setupHolograms();
    }

    public static MixedMinesPlugin getInstance() { return instance; }
    public MinesFileManager getMinesFileManager() { return minesFileManager; }
}
