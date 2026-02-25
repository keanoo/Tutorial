package me.keano.nightmttut;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

public class rewards {

    public void geefBeloning(Player player) {
        FileConfiguration config = NightMTTut.getInstance().getConfig();
        FileConfiguration messages = NightMTTut.getMessagesConfig();

        String crateKey = config.getString("reward-crate", "Avonturier").replace("§", "").replace("&", "");
        int amount = Math.max(1, config.getInt("reward-amount", 2));

        String command = "crate givekey " + player.getName() + " " + crateKey + " " + amount;
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);

        String message = messages.getString("berichten.beloning", "Je hebt een sleutel ontvangen voor crate: %crate%");
        message = message.replace("%crate%", crateKey);
        player.sendMessage("§7[§9§lNight§7§lMT§7] §a" + message);
    }
}
