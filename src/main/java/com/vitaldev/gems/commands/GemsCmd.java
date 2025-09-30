package com.vitaldev.gems.commands;

import com.vitaldev.gems.Gems;
import com.vitaldev.gems.inventories.ShopInv;
import com.vitaldev.vitallibs.commands.CommandBuilder;
import com.vitaldev.vitallibs.commands.CommandUtil;
import com.vitaldev.vitallibs.config.ConfigHandler;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.text.NumberFormat;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class GemsCmd extends CommandBuilder {

    private final Gems plugin;

    public GemsCmd(Gems plugin, String command, String[] aliases, String description, String basePerm) {
        super(command, aliases, description, basePerm, "");
        this.plugin = plugin;
    }

    @Override
    protected void execute(CommandSender sender, String[] args) {

        final ConfigHandler langHandler = this.plugin.getLangFile();
        final NumberFormat format = NumberFormat.getInstance();

        if (!CommandUtil.validateArgsLength(sender,
                args,
                1,
                langHandler.getString("messages.invalid-args"))) {
            return;
        }

        if (args[0].equalsIgnoreCase("set")) {

            if (!CommandUtil.validateArgsLength(sender,
                    args,
                    3,
                    langHandler.getString("messages.invalid-args"))) {
                return;
            }

            if (!CommandUtil.checkPermission(sender,
                    "gems.admin.*",
                    langHandler.getString("messages.no-permission"))) {
                return;
            }

            Player target = CommandUtil.getValidPlayerArgument(sender,
                    args,
                    1,
                    langHandler.getString("messages.offline-player"));

            int newBalance = CommandUtil.parseIntArg(sender,
                    args,
                    2,
                    0,
                    langHandler.getString("messages.invalid-number"));

            this.plugin.getDatabaseHandler().setValue(target.getUniqueId(),
                    "gems", newBalance);
            sender.sendMessage(langHandler.getMessage("messages.gems-set")
                    .replace("{AMOUNT}", format.format(newBalance))
                    .replace("{PLAYER}", target.getName()));
            this.plugin.getDatabaseHandler().savePlayer(target);
        }

        if (args[0].equalsIgnoreCase("add")) {

            if (!CommandUtil.validateArgsLength(sender,
                    args,
                    3,
                    langHandler.getString("messages.invalid-args"))) {
                return;
            }

            if (!CommandUtil.checkPermission(sender,
                    "gems.admin.*",
                    langHandler.getString("messages.no-permission"))) {
                return;
            }

            Player target = CommandUtil.getValidPlayerArgument(sender,
                    args,
                    1,
                    langHandler.getString("messages.offline-player"));

            int addedGems = CommandUtil.parseIntArg(sender,
                    args,
                    2,
                    0,
                    langHandler.getString("messages.invalid-number"));

            this.plugin.getDatabaseHandler().addValue(target.getUniqueId(),
                    "gems", addedGems);
            sender.sendMessage(langHandler.getMessage("messages.gems-add-sender")
                    .replace("{AMOUNT}", format.format(addedGems))
                    .replace("{PLAYER}", target.getName()));
            target.sendMessage(langHandler.getMessage("messages.gems-add-recipient")
                    .replace("{AMOUNT}", format.format(addedGems)));
            this.plugin.getDatabaseHandler().savePlayer(target);
        }

        if (Arrays.asList("remove", "take").contains(args[0])) {

            if (!CommandUtil.validateArgsLength(sender,
                    args,
                    3,
                    langHandler.getString("messages.invalid-args"))) {
                return;
            }

            if (!CommandUtil.checkPermission(sender,
                    "gems.admin.*",
                    langHandler.getString("messages.no-permission"))) {
                return;
            }

            Player target = CommandUtil.getValidPlayerArgument(sender,
                    args,
                    1,
                    langHandler.getString("messages.offline-player"));

            int removedGems = CommandUtil.parseIntArg(sender,
                    args,
                    2,
                    0,
                    langHandler.getString("messages.invalid-number"));

            this.plugin.getDatabaseHandler().removeValue(target.getUniqueId(),
                    "gems",
                    removedGems);
            sender.sendMessage(langHandler.getMessage("messages.gems-remove-sender")
                    .replace("{AMOUNT}", format.format(removedGems))
                    .replace("{PLAYER}", target.getName()));
            this.plugin.getDatabaseHandler().savePlayer(target);
        }

        if (Arrays.asList("add").contains(args[0])) {

            if (!CommandUtil.validateArgsLength(sender,
                    args,
                    3,
                    langHandler.getString("messages.invalid-args"))) {
                return;
            }

            if (!CommandUtil.checkPermission(sender,
                    "gems.admin.*",
                    langHandler.getString("messages.no-permission"))) {
                return;
            }

            Player target = CommandUtil.getValidPlayerArgument(sender,
                    args,
                    1,
                    langHandler.getString("messages.offline-player"));

            Player player = (Player) sender;

            int givenGems = CommandUtil.parseIntArg(sender,
                    args,
                    2,
                    0,
                    langHandler.getString("messages.invalid-number"));

            this.plugin.getDatabaseHandler().addValue(target.getUniqueId(),
                    "gems",
                    givenGems);
            this.plugin.getDatabaseHandler().removeValue(player.getUniqueId(),
                    "gems",
                    givenGems);
            target.sendMessage(langHandler.getMessage("messages.gems-give-recipient")
                    .replace("{PLAYER}", player.getName())
                    .replace("{AMOUNT}", format.format(givenGems)));
            this.plugin.getDatabaseHandler().savePlayer(target);
            this.plugin.getDatabaseHandler().savePlayer(player);
        }

        if (Arrays.asList("send", "give").contains(args[0])) {

            if (!CommandUtil.validateArgsLength(sender,
                    args,
                    3,
                    langHandler.getString("messages.invalid-args"))) {
                return;
            }

            Player target = CommandUtil.getValidPlayerArgument(sender,
                    args,
                    1,
                    langHandler.getString("messages.offline-player"));

            Player player = (Player) sender;

            int givenGems = CommandUtil.parseIntArg(sender,
                    args,
                    2,
                    0,
                    langHandler.getString("messages.invalid-number"));

            if (this.plugin.getDatabaseHandler().getValue(player.getUniqueId(), "gems") < givenGems) {
                player.sendMessage(langHandler.getMessage("messages.not-enough"));
                return;
            }

            this.plugin.getDatabaseHandler().addValue(target.getUniqueId(),
                    "gems",
                    givenGems);
            this.plugin.getDatabaseHandler().removeValue(player.getUniqueId(),
                    "gems",
                    givenGems);
            sender.sendMessage(langHandler.getMessage("messages.gems-give-sender")
                    .replace("{AMOUNT}", format.format(givenGems))
                    .replace("{PLAYER}", target.getName()));
            target.sendMessage(langHandler.getMessage("messages.gems-give-recipient")
                            .replace("{PLAYER}", player.getName())
                    .replace("{AMOUNT}", format.format(givenGems)));
            this.plugin.getDatabaseHandler().savePlayer(target);
            this.plugin.getDatabaseHandler().savePlayer(player);
        }

        if (args[0].equalsIgnoreCase("shop")) {

            if (CommandUtil.checkPlayerOnly(sender, langHandler.getString("messages.only-players"))) {
                new ShopInv(this.plugin, this.plugin.getDatabaseHandler()).openMenuInventory((Player) sender);
                return;
            }
        }

        if (Arrays.asList("balance", "bal", "amount").contains(args[0])) {
            if (CommandUtil.checkPlayerOnly(sender, langHandler.getString("messages.only-players"))) {
                Player player = (Player) sender;

                sender.sendMessage(langHandler.getMessage("messages.gems-balance").
                        replace("{GEMS-BALANCE}", format.format(this.plugin.getDatabaseHandler().getValue(player.getUniqueId(),  "gems"))));
                return;
            }
        }

        if (Arrays.asList("leaderboard", "lb", "top", "leaderboards").contains(args[0])) {
            sender.sendMessage(langHandler.getMessage("messages.leaderboard-header"));
            int position = 1;
            for (Map.Entry<UUID, Integer> entry : this.plugin.getGemsLeaderboard().entrySet()) {
                if (position > 9) break;

                if (Bukkit.getOfflinePlayer(entry.getKey()).getName() == null) {
                    return;
                }

                sender.sendMessage(langHandler.getMessage("messages.leaderboard-line")
                        .replace("{AMOUNT}", format.format(entry.getValue()))
                        .replace("{PLAYER}", Objects.requireNonNull(Bukkit.getOfflinePlayer(entry.getKey()).getName()))
                        .replace("{POSITION}", format.format(position)));
                position++;
            }
        }
    }
}
