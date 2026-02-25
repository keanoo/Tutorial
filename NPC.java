package me.keano.nightmttut;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class NPC implements Listener {

    private final Set<UUID> cooldown = new HashSet<>();

    @EventHandler
    public void onPlayerInteract(PlayerInteractEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        Entity clickedEntity = event.getRightClicked();
        if (!(clickedEntity instanceof Player)) {
            return;
        }

        Player clickedNpc = (Player) clickedEntity;
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();

        FileConfiguration config = NightMTTut.getInstance().getConfig();
        String expectedName = ChatColor.translateAlternateColorCodes('&', config.getString("npc-name", "&9&lTutorial"));

        String clickedName = clickedNpc.getCustomName() != null ? clickedNpc.getCustomName() : clickedNpc.getName();
        if (!expectedName.equalsIgnoreCase(clickedName)) {
            return;
        }

        if (!cooldown.add(uuid)) {
            return;
        }

        try {
            if (TutorialManager.hasCompleted(uuid)) {
                player.sendMessage("§7[§9§lNight§7§lMT§7] §c" + NightMTTut.getMessagesConfig().getString("berichten.voltooid"));
                return;
            }

            if (TutorialStartCommand.retryUsed.contains(uuid)) {
                player.sendMessage("§7[§9§lNight§7§lMT§7] §c" + NightMTTut.getMessagesConfig().getString("berichten.vroegtijdigAfgebroken"));
                return;
            }

            player.sendMessage("§7[§9§lNight§7§lMT§7] §d" + NightMTTut.getMessagesConfig().getString("berichten.welkom"));
            player.sendMessage("§7[§9§lNight§7§lMT§7] §e" + NightMTTut.getMessagesConfig().getString("berichten.uitleg"));
            player.sendMessage("§7[§9§lNight§7§lMT§7] §c§l" + NightMTTut.getMessagesConfig().getString("berichten.waarschuwing1"));
            player.sendMessage("§7[§9§lNight§7§lMT§7] §4§l" + NightMTTut.getMessagesConfig().getString("berichten.waarschuwing2"));

            player.sendTitle("§c§lLET OP!", "§6Deze tutorial is éénmalig! §4Verlaat de server niet!", 10, 80, 10);

            Bukkit.getScheduler().runTaskLater(NightMTTut.getInstance(), () -> {
                Bukkit.dispatchCommand(player, "nightmttut start");
                cooldown.remove(uuid);
            }, 100L);
        } finally {
            Bukkit.getScheduler().runTaskLater(NightMTTut.getInstance(), () -> cooldown.remove(uuid), 120L);
        }
    }
}
