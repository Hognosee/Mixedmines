package br.com.mixedmines;

import br.com.mixedmines.command.MixedMinesCommand;
import br.com.mixedmines.command.MixedMinesTabCompleter;
import br.com.mixedmines.listener.MineBlockBreakListener;
import br.com.mixedmines.listener.SelectionListener;
import br.com.mixedmines.manager.MineManager;
import br.com.mixedmines.manager.MinesFileManager;
import br.com.mixedmines.placeholder.MixedMinesPlaceholder;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class MixedMinesPlugin extends JavaPlugin {

    private static MixedMinesPlugin instance;
    private MinesFileManager minesFileManager;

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
        }
        getLogger().info("MixedMines habilitado. Minas carregadas: " +
                MineManager.getMines().size());
    }

    @Override
    public void onDisable() {
        if (minesFileManager != null) minesFileManager.save();
        MineManager.getMines().clear();
        instance = null;
    }

    public void reloadPlugin() {
        reloadConfig();
        minesFileManager.reload();
        MineManager.loadMines(minesFileManager.getConfig());
    }

    public static MixedMinesPlugin getInstance() {
        return instance;
    }

    public MinesFileManager getMinesFileManager() {
        return minesFileManager;
    }
}
