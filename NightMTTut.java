package me.keano.nightmttut;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;

public class NightMTTut extends JavaPlugin {

    private static NightMTTut instance;

    private static FileConfiguration config;
    private static File configFile;

    private static FileConfiguration messagesConfig;
    private static File messagesFile;

    private static FileConfiguration tutorialConfig;
    private static File tutorialFile;

    private static FileConfiguration tutorialGedaanConfig;
    private static File tutorialGedaanFile;

    private static rewards rewards;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();
        saveDefaultMessagesConfig();
        saveDefaultTutorialConfig();
        saveDefaultTutorialGedaanConfig();

        reloadConfig();
        reloadMessagesConfig();
        reloadTutorialConfig();
        reloadTutorialGedaanConfig();

        rewards = new rewards();

        getCommand("nightmttut").setExecutor(new commands());
        getServer().getPluginManager().registerEvents(new TutorialStartCommand(), this);

        getLogger().info("NightMT Tutorial Plugin succesvol ingeschakeld.");
    }

    @Override
    public void onDisable() {
        getLogger().info("NightMT Tutorial Plugin uitgeschakeld.");
    }

    public static NightMTTut getInstance() {
        return instance;
    }

    @Override
    public FileConfiguration getConfig() {
        if (config == null) reloadConfig();
        return config;
    }

    @Override
    public void reloadConfig() {
        if (configFile == null) configFile = new File(getDataFolder(), "config.yml");
        config = YamlConfiguration.loadConfiguration(configFile);
    }

    public void saveConfigFile() {
        if (config == null || configFile == null) return;
        try {
            config.save(configFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static FileConfiguration getMessagesConfig() {
        return messagesConfig;
    }

    public void reloadMessagesConfig() {
        if (messagesFile == null) messagesFile = new File(getDataFolder(), "messages.yml");
        messagesConfig = YamlConfiguration.loadConfiguration(messagesFile);
    }

    public void saveMessagesConfig() {
        if (messagesConfig == null || messagesFile == null) return;
        try {
            messagesConfig.save(messagesFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void saveDefaultMessagesConfig() {
        if (messagesFile == null) messagesFile = new File(getDataFolder(), "messages.yml");
        if (!messagesFile.exists()) {
            saveResource("messages.yml", false);
        }
    }

    public static FileConfiguration getTutorialConfig() {
        return tutorialConfig;
    }

    public void reloadTutorialConfig() {
        if (tutorialFile == null) tutorialFile = new File(getDataFolder(), "tutorial.yml");
        tutorialConfig = YamlConfiguration.loadConfiguration(tutorialFile);
    }

    public static void saveTutorialConfig() {
        if (tutorialConfig == null || tutorialFile == null) return;
        try {
            tutorialConfig.save(tutorialFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void saveDefaultTutorialConfig() {
        if (tutorialFile == null) tutorialFile = new File(getDataFolder(), "tutorial.yml");
        if (!tutorialFile.exists()) {
            saveResource("tutorial.yml", false);
        }
    }

    public static FileConfiguration getTutorialGedaanConfig() {
        return tutorialGedaanConfig;
    }

    public void reloadTutorialGedaanConfig() {
        if (tutorialGedaanFile == null) tutorialGedaanFile = new File(getDataFolder(), "tutorialGedaan.yml");
        tutorialGedaanConfig = YamlConfiguration.loadConfiguration(tutorialGedaanFile);
    }

    public void saveTutorialGedaanConfig() {
        if (tutorialGedaanConfig == null || tutorialGedaanFile == null) return;
        try {
            tutorialGedaanConfig.save(tutorialGedaanFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void saveDefaultTutorialGedaanConfig() {
        if (tutorialGedaanFile == null) tutorialGedaanFile = new File(getDataFolder(), "tutorialGedaan.yml");
        if (!tutorialGedaanFile.exists()) {
            try {
                tutorialGedaanFile.createNewFile();
                tutorialGedaanConfig = YamlConfiguration.loadConfiguration(tutorialGedaanFile);
                tutorialGedaanConfig.save(tutorialGedaanFile);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static rewards getRewards() {
        return rewards;
    }

    public void reloadAllConfigs() {
        reloadConfig();
        reloadMessagesConfig();
        reloadTutorialConfig();
        reloadTutorialGedaanConfig();
    }
}
