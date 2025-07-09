package me.keano.nightmttut;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.UUID;

public class commands implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player) && args.length < 1) {
            sender.sendMessage("Gebruik: /nightmttut stop <speler>");
            return true;
        }

        Player player = sender instanceof Player ? (Player) sender : null;

        if (args.length == 0) {
            if (player != null && (player.hasPermission("nightmttut.admin") || player.hasPermission("nightmttut.reload"))) {
                player.sendMessage("§cGebruik: /nightmttut <start|reload|create|delete|reset|setloc|setdesc|list|save|remove|stop>");
            } else if (player != null) {
                player.sendMessage("§cGebruik: /nightmttut start");
            }
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "start":
                if (player != null) TutorialStartCommand.startTutorial(player);
                break;
            case "reload":
                if (player == null || !player.hasPermission("nightmttut.reload")) {
                    sender.sendMessage("§cJe hebt geen permissie om dit te doen.");
                    return true;
                }
                NightMTTut.getInstance().reloadAllConfigs();
                sender.sendMessage("§aAlle configuraties opnieuw geladen.");
                break;
            case "create":
                if (player == null || !player.hasPermission("nightmttut.admin")) {
                    sender.sendMessage("§cJe hebt geen permissie om dit te doen.");
                    return true;
                }
                TutorialManager.createTutorial(player);
                break;
            case "delete":
                if (player == null || !player.hasPermission("nightmttut.admin")) {
                    sender.sendMessage("§cJe hebt geen permissie om dit te doen.");
                    return true;
                }
                TutorialManager.deleteTutorial(player);
                break;
            case "reset":
                if (player == null || !player.hasPermission("nightmttut.admin")) {
                    sender.sendMessage("§cJe hebt geen permissie om dit te doen.");
                    return true;
                }
                if (args.length < 2) {
                    player.sendMessage("§cGebruik: /nightmttut reset <speler>");
                    return true;
                }
                OfflinePlayer targetPlayer = Bukkit.getOfflinePlayer(args[1]);
                UUID targetUUID = targetPlayer.getUniqueId();


                TutorialStartCommand.removeTutorialCompleted(targetUUID);


                TutorialManager.resetTutorial(player, args[1]);

                player.sendMessage("§aSpeler " + targetPlayer.getName() + " mag de tutorial opnieuw doen.");
                break;
            case "setloc":
                if (player == null || !player.hasPermission("nightmttut.admin")) {
                    sender.sendMessage("§cJe hebt geen permissie om dit te doen.");
                    return true;
                }
                if (args.length < 2) {
                    player.sendMessage("§cGebruik: /nightmttut setloc <naam>");
                    return true;
                }
                TutorialManager.setLocation(player, args[1]);
                break;
            case "setdesc":
                if (player == null || !player.hasPermission("nightmttut.admin")) {
                    sender.sendMessage("§cJe hebt geen permissie om dit te doen.");
                    return true;
                }
                if (args.length < 3) {
                    player.sendMessage("§cGebruik: /nightmttut setdesc <naam> <beschrijving>");
                    return true;
                }
                StringBuilder desc = new StringBuilder();
                for (int i = 2; i < args.length; i++) {
                    desc.append(args[i]).append(" ");
                }
                TutorialManager.setDescription(player, args[1], desc.toString().trim());
                break;
            case "list":
                if (player == null || !player.hasPermission("nightmttut.admin")) {
                    sender.sendMessage("§cJe hebt geen permissie om dit te doen.");
                    return true;
                }
                TutorialManager.listSteps(player);
                break;
            case "save":
                if (player == null || !player.hasPermission("nightmttut.admin")) {
                    sender.sendMessage("§cJe hebt geen permissie om dit te doen.");
                    return true;
                }
                TutorialManager.saveConfig(player);
                break;
            case "remove":
                if (player == null || !player.hasPermission("nightmttut.admin")) {
                    sender.sendMessage("§cJe hebt geen permissie om dit te doen.");
                    return true;
                }
                if (args.length < 2) {
                    player.sendMessage("§cGebruik: /nightmttut remove <stapnaam>");
                    return true;
                }
                TutorialManager.removeStep(player, args[1]);
                break;
            case "stop":
                if (!sender.hasPermission("nightmttut.admin")) {
                    sender.sendMessage("§cJe hebt geen permissie om dit te doen.");
                    return true;
                }
                if (args.length < 2) {
                    sender.sendMessage("§cGebruik: /nightmttut stop <speler>");
                    return true;
                }
                Player target = Bukkit.getPlayerExact(args[1]);
                if (target != null) {
                    TutorialStartCommand.tutorialActive.remove(target.getUniqueId());
                    TutorialStartCommand.oneTimeRetryAllowed.add(target.getUniqueId());
                    if (TutorialStartCommand.origineleLocaties.containsKey(target.getUniqueId())) {
                        target.teleport(TutorialStartCommand.origineleLocaties.remove(target.getUniqueId()));
                    }
                    target.setGameMode(org.bukkit.GameMode.SURVIVAL);
                    target.setWalkSpeed(0.2f);
                    target.setFlySpeed(0.1f);
                    target.sendMessage("§cDe tutorial is handmatig beëindigd.");
                    sender.sendMessage("§aTutorial gestopt voor " + target.getName());
                } else {
                    sender.sendMessage("§cSpeler niet gevonden.");
                }
                break;
            default:
                sender.sendMessage("§cOngeldige subcommand.");
                break;
        }
        return true;
    }
}
