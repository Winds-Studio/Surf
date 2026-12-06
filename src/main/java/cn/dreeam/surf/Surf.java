package cn.dreeam.surf;

import cn.dreeam.surf.command.CommandHandler;
import cn.dreeam.surf.config.ConfigManager;
import cn.dreeam.surf.modules.ModuleManager;
import cn.dreeam.surf.modules.checks.ItemCheckRegistry;
import com.tcoded.folialib.FoliaLib;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bstats.bukkit.Metrics;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;

public class Surf extends JavaPlugin {

    private static Surf instance;
    public static Logger LOGGER;

    private static ConfigManager configManager;
    private final CommandHandler commandHandler = new CommandHandler(this);

    public FoliaLib foliaLib = new FoliaLib(this);

    public boolean isRoseStackerEnabled = false;

    @Override
    public void onEnable() {
        instance = this;
        LOGGER = LogManager.getLogger(instance.getName());

        isRoseStackerEnabled = getServer().getPluginManager().getPlugin("RoseStacker") != null;

        loadConfig(); // load config, item checks and modules
        commandHandler.registerCommands(); // register commands
        new Metrics(instance, 16810);

        LOGGER.info("Surf {} enabled. By Dreeam.", instance.getDescription().getVersion());
    }

    @Override
    public void onDisable() {
        LOGGER.info("Surf {} disabled. By Dreeam", instance.getDescription().getVersion());
    }

    public void createDirectory(File dir) throws IOException {
        try {
            Files.createDirectories(dir.toPath());
        } catch (FileAlreadyExistsException e) { // Thrown if dir exists but is not a directory
            if (dir.delete()) createDirectory(dir);
        }
    }

    // Also used for reloading
    public void loadConfig() {
        try {
            createDirectory(getDataFolder());
            configManager = new ConfigManager();
            configManager.saveConfig();

            ItemCheckRegistry.reload();
            ModuleManager.reload(this);
        } catch (Exception e) {
            LOGGER.error("Failed to load config file!", e);
        }
    }

    public static Surf getInstance() {
        return instance;
    }
    public CommandHandler getCommandHandler() {
        return commandHandler;
    }
    public static ConfigManager configManager() {
        return configManager;
    }
}
