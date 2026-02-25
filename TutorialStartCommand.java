package me.keano.nightmttut;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitRunnable;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class TutorialStartCommand implements Listener {

    public static final Map<UUID, Location> origineleLocaties = new HashMap<>();
    public static final Map<UUID, Integer> tutorialActive = new HashMap<>();
    public static final Map<UUID, Location> currentFrozenLocation = new HashMap<>();
    public static final Set<UUID> oneTimeRetryAllowed = new HashSet<>();
    public static final Set<UUID> retryUsed = new HashSet<>();

    public static void startTutorial(final Player player) {
        final UUID uuid = player.getUniqueId();
        FileConfiguration messages = NightMTTut.getMessagesConfig();

        if (TutorialManager.hasCompleted(uuid)) {
            player.sendMessage("§7[§9§lNight§7§lMT§7] §c" + messages.getString("berichten.voltooid"));
            return;
        }

        if (tutorialActive.containsKey(uuid)) {
            player.sendMessage("§7[§9§lNight§7§lMT§7] §c" + messages.getString("berichten.alBezig"));
            return;
        }

        if (retryUsed.contains(uuid)) {
            player.sendMessage("§7[§9§lNight§7§lMT§7] §c" + messages.getString("berichten.vroegtijdigAfgebroken"));
            return;
        }

        if (oneTimeRetryAllowed.remove(uuid)) {
            retryUsed.add(uuid);
        }

        final List<String> steps = TutorialManager.getAllSteps();
        if (steps.isEmpty()) {
            player.sendMessage("§7[§9§lNight§7§lMT§7] §c" + messages.getString("berichten.geenStappen"));
            return;
        }

        player.sendMessage("§7[§9§lNight§7§lMT§7] §a" + messages.getString("berichten.start"));

        origineleLocaties.put(uuid, player.getLocation());
        tutorialActive.put(uuid, 0);

        player.setGameMode(GameMode.SPECTATOR);

        new BukkitRunnable() {
            int index = 0;

            @Override
            public void run() {
                if (!tutorialActive.containsKey(uuid) || !player.isOnline()) {
                    cleanupRuntimeState(uuid);
                    cancel();
                    return;
                }

                if (index >= steps.size()) {
                    TutorialManager.markCompleted(uuid);

                    NightMTTut.getRewards().geefBeloning(player);
                    player.sendTitle("§a§lTutorial Afgerond!", "§7" + messages.getString("berichten.klaar"), 10, 60, 10);
                    player.sendMessage("§7[§9§lNight§7§lMT§7] §a" + messages.getString("berichten.klaar"));

                    Location terug = origineleLocaties.remove(uuid);
                    if (terug != null) {
                        player.teleport(terug);
                    }

                    player.setGameMode(GameMode.SURVIVAL);
                    player.setWalkSpeed(0.2f);
                    player.setFlySpeed(0.1f);

                    cleanupRuntimeState(uuid);
                    cancel();
                    return;
                }

                String stepName = steps.get(index);
                Location loc = TutorialManager.getLocation(stepName);
                String uitleg = TutorialManager.getDescription(stepName);

                if (loc == null) {
                    player.sendMessage("§7[§9§lNight§7§lMT§7] §cLocatie niet gevonden: " + stepName);
                    index++;
                    tutorialActive.put(uuid, index);
                    return;
                }

                player.teleport(loc);
                currentFrozenLocation.put(uuid, loc.clone());

                TutorialManager.sendStepTitle(player, stepName, uitleg);
                player.sendMessage("§7[§9§lNight§7§lMT§7] §6Locatie: §e" + stepName);
                player.sendMessage("§7[§9§lNight§7§lMT§7] §f" + uitleg);
                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, 1.2F);

                index++;
                tutorialActive.put(uuid, index);
            }
        }.runTaskTimer(NightMTTut.getInstance(), 0L, 300L);

        new BukkitRunnable() {
            @Override
            public void run() {
                if (!tutorialActive.containsKey(uuid) || !player.isOnline()) {
                    cancel();
                    return;
                }
                Location expected = currentFrozenLocation.get(uuid);
                if (expected != null && !player.getLocation().getBlock().equals(expected.getBlock())) {
                    player.teleport(expected);
                }
            }
        }.runTaskTimer(NightMTTut.getInstance(), 0L, 2L);
    }

    public static void savePlayerData(UUID uuid, Player player) {
        File file = new File(NightMTTut.getInstance().getDataFolder(), "tutorialData.yml");
        FileConfiguration config = YamlConfiguration.loadConfiguration(file);

        Location loc = player.getLocation();
        String locString = loc.getWorld().getName() + ", " + loc.getX() + ", " + loc.getY() + ", " + loc.getZ();
        String tijd = LocalDateTime.now().withNano(0).toString().replace("T", " ");
        int stap = tutorialActive.getOrDefault(uuid, 0);

        String base = "quitDuringTutorial." + uuid;
        config.set(base + ".naam", player.getName());
        config.set(base + ".locatie", locString);
        config.set(base + ".tijd", tijd);
        config.set(base + ".stap", stap);

        try {
            config.save(file);
        } catch (IOException e) {
            NightMTTut.getInstance().getLogger().severe("Kon tutorialData.yml niet opslaan: " + e.getMessage());
        }
    }

    public static void restorePlayerData(Player player) {
        File file = new File(NightMTTut.getInstance().getDataFolder(), "tutorialData.yml");
        if (!file.exists()) {
            return;
        }

        FileConfiguration config = YamlConfiguration.loadConfiguration(file);
        UUID uuid = player.getUniqueId();
        FileConfiguration messages = NightMTTut.getMessagesConfig();

        String base = "quitDuringTutorial." + uuid;
        if (!config.contains(base)) {
            return;
        }

        cleanupRuntimeState(uuid);

        World world = Bukkit.getWorlds().isEmpty() ? null : Bukkit.getWorlds().get(0);
        Location spawnLocatie = world != null ? world.getSpawnLocation() : player.getLocation();
        player.teleport(spawnLocatie);
        player.setGameMode(GameMode.SURVIVAL);

        Bukkit.getScheduler().runTaskLater(NightMTTut.getInstance(), () -> {
            if (retryUsed.contains(uuid)) {
                player.sendTitle("§c§lTutorial Afgebroken!", "§7" + messages.getString("berichten.vroegtijdigAfgebroken"), 10, 60, 10);
                player.sendMessage("§7[§9§lNight§7§lMT§7] §c" + messages.getString("berichten.vroegtijdigAfgebroken"));
            } else {
                player.sendTitle("§c§lTutorial Gestopt!", "§7" + messages.getString("berichten.tutorialAutomatischGestopt"), 10, 60, 10);
                player.sendMessage("§7[§9§lNight§7§lMT§7] §c" + messages.getString("berichten.tutorialAutomatischGestopt"));
                player.sendMessage("§7[§9§lNight§7§lMT§7] §e" + messages.getString("berichten.herkansing"));
                oneTimeRetryAllowed.add(uuid);
            }
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 0.8f);
        }, 40L);

        config.set(base, null);
        try {
            config.save(file);
        } catch (IOException e) {
            NightMTTut.getInstance().getLogger().severe("Kon tutorialData.yml niet opslaan: " + e.getMessage());
        }
    }

    public static void removeTutorialCompleted(UUID uuid) {
        FileConfiguration gedaan = NightMTTut.getTutorialGedaanConfig();
        gedaan.set("done." + uuid, null);
        NightMTTut.getInstance().saveTutorialGedaanConfig();
    }

    public static void clearRuntimeState() {
        origineleLocaties.clear();
        tutorialActive.clear();
        currentFrozenLocation.clear();
        oneTimeRetryAllowed.clear();
        retryUsed.clear();
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();
        if (tutorialActive.containsKey(uuid)) {
            savePlayerData(uuid, player);
            cleanupRuntimeState(uuid);
            Bukkit.getLogger().info("[NightMT Tutorial] " + player.getName() + " verliet de server tijdens de tutorial.");
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        restorePlayerData(event.getPlayer());
    }

    private static void cleanupRuntimeState(UUID uuid) {
        tutorialActive.remove(uuid);
        currentFrozenLocation.remove(uuid);
    }
}
