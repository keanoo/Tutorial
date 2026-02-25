package me.keano.nightmttut;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class TutorialManager {

    private TutorialManager() {
        // Utility class
    }

    public static boolean hasCompleted(UUID uuid) {
        FileConfiguration gedaan = NightMTTut.getTutorialGedaanConfig();
        return gedaan.contains("done." + uuid);
    }

    public static void markCompleted(UUID uuid) {
        FileConfiguration gedaan = NightMTTut.getTutorialGedaanConfig();
        gedaan.set("done." + uuid, true);
        NightMTTut.getInstance().saveTutorialGedaanConfig();
    }

    public static void resetTutorialState(UUID uuid) {
        TutorialStartCommand.retryUsed.remove(uuid);
        TutorialStartCommand.oneTimeRetryAllowed.remove(uuid);
        TutorialStartCommand.tutorialActive.remove(uuid);
        TutorialStartCommand.currentFrozenLocation.remove(uuid);
        TutorialStartCommand.origineleLocaties.remove(uuid);
    }

    public static void createTutorial(Player player) {
        FileConfiguration tutorial = NightMTTut.getTutorialConfig();
        tutorial.set("tutorial", null);
        tutorial.createSection("tutorial");
        NightMTTut.saveTutorialConfig();
        player.sendMessage("§a" + NightMTTut.getMessagesConfig().getString("berichten.tutorialAangemaakt"));
    }

    public static void deleteTutorial(Player player) {
        FileConfiguration tutorial = NightMTTut.getTutorialConfig();
        tutorial.set("tutorial", null);
        NightMTTut.saveTutorialConfig();
        player.sendMessage("§c" + NightMTTut.getMessagesConfig().getString("berichten.tutorialVerwijderd"));
    }

    public static void saveConfig(Player player) {
        NightMTTut.saveTutorialConfig();
        player.sendMessage("§e" + NightMTTut.getMessagesConfig().getString("berichten.configOpgeslagen"));
    }

    public static void setLocation(Player player, String stepName) {
        FileConfiguration tutorial = NightMTTut.getTutorialConfig();
        Location loc = player.getLocation();
        String base = "tutorial." + stepName + ".location";
        tutorial.set(base + ".world", loc.getWorld().getName());
        tutorial.set(base + ".x", loc.getX());
        tutorial.set(base + ".y", loc.getY());
        tutorial.set(base + ".z", loc.getZ());
        tutorial.set(base + ".yaw", loc.getYaw());
        tutorial.set(base + ".pitch", loc.getPitch());
        NightMTTut.saveTutorialConfig();
        player.sendMessage("§a" + NightMTTut.getMessagesConfig().getString("berichten.locatieOpgeslagen").replace("%naam%", stepName));
    }

    public static void setDescription(Player player, String stepName, String message) {
        FileConfiguration tutorial = NightMTTut.getTutorialConfig();
        if (!tutorial.contains("tutorial." + stepName)) {
            player.sendMessage("§cStap bestaat niet: " + stepName);
            return;
        }
        tutorial.set("tutorial." + stepName + ".message", message);
        NightMTTut.saveTutorialConfig();
        player.sendMessage("§a" + NightMTTut.getMessagesConfig().getString("berichten.beschrijvingOpgeslagen").replace("%naam%", stepName));
    }

    public static void removeStep(Player player, String stepName) {
        FileConfiguration tutorial = NightMTTut.getTutorialConfig();
        if (!tutorial.contains("tutorial." + stepName)) {
            player.sendMessage("§cStap bestaat niet: " + stepName);
            return;
        }
        tutorial.set("tutorial." + stepName, null);
        NightMTTut.saveTutorialConfig();
        player.sendMessage("§cStap verwijderd: " + stepName);
    }

    public static void listSteps(Player player) {
        List<String> steps = getAllSteps();
        if (steps.isEmpty()) {
            player.sendMessage("§c" + NightMTTut.getMessagesConfig().getString("berichten.geenStappen"));
            return;
        }

        player.sendMessage("§7[§9§lNight§7§lMT§7] §aStappen in de tutorial:");
        for (String step : steps) {
            player.sendMessage("§e- " + step);
        }
    }

    public static Location getLocation(String stepName) {
        FileConfiguration tutorial = NightMTTut.getTutorialConfig();
        String base = "tutorial." + stepName + ".location";
        if (!tutorial.contains(base + ".world")) {
            return null;
        }

        World world = Bukkit.getWorld(tutorial.getString(base + ".world", ""));
        if (world == null) {
            return null;
        }

        double x = tutorial.getDouble(base + ".x");
        double y = tutorial.getDouble(base + ".y");
        double z = tutorial.getDouble(base + ".z");
        float yaw = (float) tutorial.getDouble(base + ".yaw");
        float pitch = (float) tutorial.getDouble(base + ".pitch");

        return new Location(world, x, y, z, yaw, pitch);
    }

    public static String getDescription(String stepName) {
        FileConfiguration tutorial = NightMTTut.getTutorialConfig();
        return tutorial.getString("tutorial." + stepName + ".message", "Geen beschrijving beschikbaar.");
    }

    public static List<String> getAllSteps() {
        FileConfiguration tutorial = NightMTTut.getTutorialConfig();
        ConfigurationSection section = tutorial.getConfigurationSection("tutorial");
        if (section == null) {
            return Collections.emptyList();
        }

        Set<String> keys = section.getKeys(false);
        List<String> orderedSteps = new ArrayList<>(keys);
        orderedSteps.sort(String.CASE_INSENSITIVE_ORDER);
        return orderedSteps;
    }

    public static void sendStepTitle(Player player, String stepName, String message) {
        player.sendTitle("§9§l" + stepName, "§f" + message, 10, 80, 10);
    }

    public static void stopTutorial(UUID uuid) {
        Player player = Bukkit.getPlayer(uuid);
        TutorialStartCommand.tutorialActive.remove(uuid);
        TutorialStartCommand.currentFrozenLocation.remove(uuid);
        TutorialStartCommand.oneTimeRetryAllowed.add(uuid);

        if (player == null) {
            return;
        }

        Location original = TutorialStartCommand.origineleLocaties.remove(uuid);
        if (original != null) {
            player.teleport(original);
        }

        player.setGameMode(GameMode.SURVIVAL);
        player.setWalkSpeed(0.2f);
        player.setFlySpeed(0.1f);
    }
}
