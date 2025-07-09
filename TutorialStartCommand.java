package me.keano.nightmttut;

import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.configuration.file.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitRunnable;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;

public class TutorialStartCommand implements Listener, CommandExecutor {

    public static final Map<UUID, Location> origineleLocaties = new HashMap<>();
    public static final Map<UUID, Integer> tutorialActive = new HashMap<>();
    public static final Map<UUID, Location> currentFrozenLocation = new HashMap<>();
    public static final Set<UUID> oneTimeRetryAllowed = new HashSet<>();
    public static final Set<UUID> retryUsed = new HashSet<>();

    public static void startTutorial(final Player player) {
        final UUID uuid = player.getUniqueId();
        FileConfiguration messages = NightMTTut.getMessagesConfig();
        FileConfiguration gedaan = NightMTTut.getTutorialGedaanConfig();

        if (gedaan.contains("done." + uuid)) {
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

        if (oneTimeRetryAllowed.contains(uuid)) {
            oneTimeRetryAllowed.remove(uuid);
            retryUsed.add(uuid);
        }

        List<String> steps = TutorialManager.getAllSteps();
        if (steps.isEmpty()) {
            player.sendMessage("§7[§9§lNight§7§lMT§7] §c" + messages.getString("berichten.geenStappen"));
            return;
        }

        player.sendMessage("§7[§9§lNight§7§lMT§7] §a" + messages.getString("berichten.start"));

        origineleLocaties.put(uuid, player.getLocation());
        tutorialActive.put(uuid, 1);

        player.setGameMode(GameMode.SPECTATOR);

        new BukkitRunnable() {
            int index = 0;

            public void run() {
                if (!tutorialActive.containsKey(uuid)) {
                    cancel();
                    return;
                }

                if (index >= steps.size()) {
                    gedaan.set("done." + uuid, true);
                    NightMTTut.getInstance().saveTutorialGedaanConfig();

                    NightMTTut.getRewards().geefBeloning(player);
                    player.sendTitle("§a§lTutorial Afgerond!", "§7" + messages.getString("berichten.klaar"), 10, 60, 10);
                    player.sendMessage("§7[§9§lNight§7§lMT§7] §a" + messages.getString("berichten.klaar"));

                    Location terug = origineleLocaties.remove(uuid);
                    if (terug != null) {
                        player.teleport(terug);
                        player.setGameMode(GameMode.SURVIVAL);
                    }

                    tutorialActive.remove(uuid);
                    currentFrozenLocation.remove(uuid);
                    cancel();
                    return;
                }

                String stepName = steps.get(index);
                Location loc = TutorialManager.getLocation(stepName);
                String uitleg = TutorialManager.getDescription(stepName);

                if (loc == null) {
                    player.sendMessage("§7[§9§lNight§7§lMT§7] §cLocatie niet gevonden: " + stepName);
                    index++;
                    return;
                }

                player.teleport(loc);
                currentFrozenLocation.put(uuid, loc.clone());

                TutorialManager.sendStepTitle(player, stepName, uitleg);
                player.sendMessage("§7[§9§lNight§7§lMT§7] §6Locatie: §e" + stepName);
                player.sendMessage("§7[§9§lNight§7§lMT§7] §f" + uitleg);
                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_PLING, 1.0F, 1.2F);
                index++;
            }
        }.runTaskTimer(NightMTTut.getInstance(), 0L, 300L);

        new BukkitRunnable() {
            @Override
            public void run() {
                if (!tutorialActive.containsKey(uuid)) {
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
        int stap = tutorialActive.getOrDefault(uuid, 1);

        String base = "quitDuringTutorial." + uuid;
        config.set(base + ".naam", player.getName());
        config.set(base + ".locatie", locString);
        config.set(base + ".tijd", tijd);
        config.set(base + ".stap", stap);

        try {
            config.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void restorePlayerData(Player player) {
        File file = new File(NightMTTut.getInstance().getDataFolder(), "tutorialData.yml");
        if (!file.exists()) return;

        FileConfiguration config = YamlConfiguration.loadConfiguration(file);
        UUID uuid = player.getUniqueId();
        FileConfiguration messages = NightMTTut.getMessagesConfig();

        if (config.contains("quitDuringTutorial." + uuid)) {
            tutorialActive.remove(uuid);
            Location spawnLocatie = new Location(Bukkit.getWorld("world"), 374, 51, 297);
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

            config.set("quitDuringTutorial." + uuid, null);
            try {
                config.save(file);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static void removeTutorialCompleted(UUID uuid) {
        FileConfiguration gedaan = NightMTTut.getTutorialGedaanConfig();
        gedaan.set("done." + uuid.toString(), null);
        NightMTTut.getInstance().saveTutorialGedaanConfig();
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();
        if (tutorialActive.containsKey(uuid)) {
            savePlayerData(uuid, player);
            Bukkit.getLogger().info("[NightMT Tutorial] " + player.getName() + " verliet de server tijdens de tutorial.");
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        restorePlayerData(event.getPlayer());
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String s, String[] args) {
        return false;
    }
}
