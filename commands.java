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
        Player player = sender instanceof Player ? (Player) sender : null;

        if (args.length == 0) {
            if (player != null && (player.hasPermission("nightmttut.admin") || player.hasPermission("nightmttut.reload"))) {
                sender.sendMessage("§cGebruik: /nightmttut <start|reload|create|delete|reset|setloc|setdesc|list|save|remove|stop>");
            } else if (player != null) {
                sender.sendMessage("§cGebruik: /nightmttut start");
            } else {
                sender.sendMessage("Gebruik: /nightmttut <start <speler>|reload|reset <speler>|stop <speler>>");
            }
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "start":
                return handleStart(sender, player, args);
            case "reload":
                if (!sender.hasPermission("nightmttut.reload")) {
                    sender.sendMessage("§cJe hebt geen permissie om dit te doen.");
                    return true;
                }
                NightMTTut.getInstance().reloadAllConfigs();
                sender.sendMessage("§aAlle configuraties opnieuw geladen.");
                return true;
            case "create":
                if (player == null || !player.hasPermission("nightmttut.admin")) {
                    sender.sendMessage("§cJe hebt geen permissie om dit te doen.");
                    return true;
                }
                TutorialManager.createTutorial(player);
                return true;
            case "delete":
                if (player == null || !player.hasPermission("nightmttut.admin")) {
                    sender.sendMessage("§cJe hebt geen permissie om dit te doen.");
                    return true;
                }
                TutorialManager.deleteTutorial(player);
                return true;
            case "reset":
                if (!sender.hasPermission("nightmttut.admin")) {
                    sender.sendMessage("§cJe hebt geen permissie om dit te doen.");
                    return true;
                }
                if (args.length < 2) {
                    sender.sendMessage("§cGebruik: /nightmttut reset <speler>");
                    return true;
                }
                OfflinePlayer targetPlayer = Bukkit.getOfflinePlayer(args[1]);
                UUID targetUUID = targetPlayer.getUniqueId();

                TutorialStartCommand.removeTutorialCompleted(targetUUID);
                TutorialManager.resetTutorialState(targetUUID);

                sender.sendMessage("§aSpeler " + targetPlayer.getName() + " mag de tutorial opnieuw doen.");
                return true;
            case "setloc":
                if (player == null || !player.hasPermission("nightmttut.admin")) {
                    sender.sendMessage("§cJe hebt geen permissie om dit te doen.");
                    return true;
                }
                if (args.length < 2) {
                    sender.sendMessage("§cGebruik: /nightmttut setloc <naam>");
                    return true;
                }
                TutorialManager.setLocation(player, args[1]);
                return true;
            case "setdesc":
                if (player == null || !player.hasPermission("nightmttut.admin")) {
                    sender.sendMessage("§cJe hebt geen permissie om dit te doen.");
                    return true;
                }
                if (args.length < 3) {
                    sender.sendMessage("§cGebruik: /nightmttut setdesc <naam> <beschrijving>");
                    return true;
                }
                StringBuilder desc = new StringBuilder();
                for (int i = 2; i < args.length; i++) {
                    desc.append(args[i]).append(" ");
                }
                TutorialManager.setDescription(player, args[1], desc.toString().trim());
                return true;
            case "list":
                if (player == null || !player.hasPermission("nightmttut.admin")) {
                    sender.sendMessage("§cJe hebt geen permissie om dit te doen.");
                    return true;
                }
                TutorialManager.listSteps(player);
                return true;
            case "save":
                if (player == null || !player.hasPermission("nightmttut.admin")) {
                    sender.sendMessage("§cJe hebt geen permissie om dit te doen.");
                    return true;
                }
                TutorialManager.saveConfig(player);
                return true;
            case "remove":
                if (player == null || !player.hasPermission("nightmttut.admin")) {
                    sender.sendMessage("§cJe hebt geen permissie om dit te doen.");
                    return true;
                }
                if (args.length < 2) {
                    sender.sendMessage("§cGebruik: /nightmttut remove <stapnaam>");
                    return true;
                }
                TutorialManager.removeStep(player, args[1]);
                return true;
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
                if (target == null) {
                    sender.sendMessage("§cSpeler niet gevonden of niet online.");
                    return true;
                }
                TutorialManager.stopTutorial(target.getUniqueId());
                target.sendMessage("§cDe tutorial is handmatig beëindigd.");
                sender.sendMessage("§aTutorial gestopt voor " + target.getName());
                return true;
            default:
                sender.sendMessage("§cOngeldige subcommand.");
                return true;
        }
    }

    private boolean handleStart(CommandSender sender, Player player, String[] args) {
        if (player != null) {
            TutorialStartCommand.startTutorial(player);
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage("Gebruik: /nightmttut start <speler>");
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            sender.sendMessage("§cSpeler niet gevonden of niet online.");
            return true;
        }

        TutorialStartCommand.startTutorial(target);
        sender.sendMessage("§aTutorial gestart voor " + target.getName());
        return true;
    }
}
