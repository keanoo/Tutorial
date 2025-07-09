package me.keano.nightmttut;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class NPC implements Listener {

    private final Set<UUID> cooldown = new HashSet<>();
    private static final Set<UUID> bypassList = new HashSet<>();

    public static boolean isBypassed(Player player) {
        return bypassList.contains(player.getUniqueId());
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (!(event.getRightClicked() instanceof Player)) return;

        Player clicked = (Player) event.getRightClicked();
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();

        FileConfiguration config = NightMTTut.getInstance().getConfig();
        String expectedName = config.getString("npc-name", "&9&lTutorial").replace("&", "§");

        if (!clicked.getName().equalsIgnoreCase(expectedName)) return;
        if (cooldown.contains(uuid)) return;

        cooldown.add(uuid);

        if (TutorialManager.hasCompleted(uuid)) {
            player.sendMessage("§7[§9§lNight§7§lMT§7] §c" + NightMTTut.getMessagesConfig().getString("berichten.voltooid"));
            cooldown.remove(uuid);
            return;
        }

        if (TutorialStartCommand.retryUsed.contains(uuid)) {
            player.sendMessage("§7[§9§lNight§7§lMT§7] §c" + NightMTTut.getMessagesConfig().getString("berichten.vroegtijdigAfgebroken"));
            cooldown.remove(uuid);
            return;
        }

        player.sendMessage("§7[§9§lNight§7§lMT§7] §d" + NightMTTut.getMessagesConfig().getString("berichten.welkom"));
        player.sendMessage("§7[§9§lNight§7§lMT§7] §e" + NightMTTut.getMessagesConfig().getString("berichten.uitleg"));
        player.sendMessage("§7[§9§lNight§7§lMT§7] §c§l" + NightMTTut.getMessagesConfig().getString("berichten.waarschuwing1"));
        player.sendMessage("§7[§9§lNight§7§lMT§7] §4§l" + NightMTTut.getMessagesConfig().getString("berichten.waarschuwing2"));

        player.sendTitle("§c§lLET OP!", "§6Deze tutorial is éénmalig! §4Verlaat de server niet!", 10, 80, 10);
        bypassList.add(uuid);

        Bukkit.getScheduler().runTaskLater(NightMTTut.getInstance(), () -> {
            Bukkit.dispatchCommand(player, "nightmttut start");
            bypassList.remove(uuid);
            cooldown.remove(uuid);
        }, 100L);
    }
}
