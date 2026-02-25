package me.keano.nightmttut;

import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.logging.Level;

public class NightMTTut extends JavaPlugin {

    private static NightMTTut instance;

    private FileConfiguration messagesConfig;
    private File messagesFile;

    private FileConfiguration tutorialConfig;
    private File tutorialFile;

    private FileConfiguration tutorialGedaanConfig;
    private File tutorialGedaanFile;

    private rewards rewardsService;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();
        saveDefaultMessagesConfig();
        saveDefaultTutorialConfig();
        saveDefaultTutorialGedaanConfig();

        reloadAllConfigs();

        rewardsService = new rewards();

        commands commandExecutor = new commands();
        PluginCommand command = getCommand("nightmttut");
        if (command != null) {
            command.setExecutor(commandExecutor);
        } else {
            getLogger().warning("Command 'nightmttut' ontbreekt in plugin.yml.");
        }

        getServer().getPluginManager().registerEvents(new TutorialStartCommand(), this);
        getServer().getPluginManager().registerEvents(new NPC(), this);

        getLogger().info("NightMT Tutorial Plugin succesvol ingeschakeld.");
    }

    @Override
    public void onDisable() {
        TutorialStartCommand.clearRuntimeState();
        getLogger().info("NightMT Tutorial Plugin uitgeschakeld.");
    }

    public static NightMTTut getInstance() {
        return instance;
    }

    public static FileConfiguration getMessagesConfig() {
        return getInstance().messagesConfig;
    }

    public static FileConfiguration getTutorialConfig() {
        return getInstance().tutorialConfig;
    }

    public static FileConfiguration getTutorialGedaanConfig() {
        return getInstance().tutorialGedaanConfig;
    }

    public static rewards getRewards() {
        return getInstance().rewardsService;
    }

    public void reloadMessagesConfig() {
        if (messagesFile == null) {
            messagesFile = new File(getDataFolder(), "messages.yml");
        }
        messagesConfig = YamlConfiguration.loadConfiguration(messagesFile);
    }

    public void saveMessagesConfig() {
        saveYaml(messagesConfig, messagesFile, "messages.yml");
    }

    public void saveDefaultMessagesConfig() {
        if (messagesFile == null) {
            messagesFile = new File(getDataFolder(), "messages.yml");
        }
        if (!messagesFile.exists()) {
            saveResource("messages.yml", false);
        }
    }

    public void reloadTutorialConfig() {
        if (tutorialFile == null) {
            tutorialFile = new File(getDataFolder(), "tutorial.yml");
        }
        tutorialConfig = YamlConfiguration.loadConfiguration(tutorialFile);
    }

    public static void saveTutorialConfig() {
        getInstance().saveYaml(getInstance().tutorialConfig, getInstance().tutorialFile, "tutorial.yml");
    }

    public void saveDefaultTutorialConfig() {
        if (tutorialFile == null) {
            tutorialFile = new File(getDataFolder(), "tutorial.yml");
        }
        if (!tutorialFile.exists()) {
            saveResource("tutorial.yml", false);
        }
    }

    public void reloadTutorialGedaanConfig() {
        if (tutorialGedaanFile == null) {
            tutorialGedaanFile = new File(getDataFolder(), "tutorialGedaan.yml");
        }
        tutorialGedaanConfig = YamlConfiguration.loadConfiguration(tutorialGedaanFile);
    }

    public void saveTutorialGedaanConfig() {
        saveYaml(tutorialGedaanConfig, tutorialGedaanFile, "tutorialGedaan.yml");
    }

    public void saveDefaultTutorialGedaanConfig() {
        if (tutorialGedaanFile == null) {
            tutorialGedaanFile = new File(getDataFolder(), "tutorialGedaan.yml");
        }
        if (!tutorialGedaanFile.exists()) {
            try {
                if (tutorialGedaanFile.createNewFile()) {
                    tutorialGedaanConfig = YamlConfiguration.loadConfiguration(tutorialGedaanFile);
                    tutorialGedaanConfig.save(tutorialGedaanFile);
                }
            } catch (IOException e) {
                getLogger().log(Level.SEVERE, "Kon tutorialGedaan.yml niet aanmaken.", e);
            }
        }
    }

    public void reloadAllConfigs() {
        reloadConfig();
        reloadMessagesConfig();
        reloadTutorialConfig();
        reloadTutorialGedaanConfig();
    }

    private void saveYaml(FileConfiguration config, File file, String name) {
        if (config == null || file == null) {
            return;
        }
        try {
            config.save(file);
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Kon " + name + " niet opslaan.", e);
        }
    }
}
