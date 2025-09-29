package com.vitaldev.gems;

import com.vitaldev.gems.commands.GemsCmd;
import com.vitaldev.gems.hooks.PlaceholderAPI;
import com.vitaldev.gems.listeners.PlayerEventListener;
import com.vitaldev.gems.database.Database;
import com.vitaldev.vitallibs.VitalLibs;
import com.vitaldev.vitallibs.config.ConfigHandler;
import com.vitaldev.vitallibs.database.SQLHandler;
import com.vitaldev.vitallibs.util.ConsoleUtil;
import com.vitaldev.vitallibs.util.FileUtil;
import dev.respark.licensegate.LicenseGate;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.*;
import java.util.stream.Collectors;

public final class Gems extends JavaPlugin {

    private Database database;
    private final FileUtil fileUtil = new FileUtil();
    private SQLHandler databaseHandler;
    private ConfigHandler lang;
    private HashMap<UUID, Integer> gemsLeaderboard = new HashMap<>();

    private final String host = this.getConfig().getString("gems.mysql.host");
    private final int port = this.getConfig().getInt("gems.mysql.port");
    private final String databaseName = this.getConfig().getString("gems.mysql.database");
    private final String username = this.getConfig().getString("gems.mysql.username");
    private final String password = this.getConfig().getString("gems.mysql.password");

    @Override
    public void onEnable() {

        initiateLib();

        initiateFiles();

        initiateLicense();

        initiateDatabase();

        initiateCommands();

        getServer().getPluginManager().registerEvents(new PlayerEventListener(this), this);

        initiatePAPI();

        initiateRewardsTask();

        initiateSaveTask();

        initiateLeaderboard();

    }

    @Override
    public void onDisable() {

        Bukkit.getScheduler().cancelTasks(this);
        Bukkit.getScheduler().cancelTasks(VitalLibs.getPlugin(VitalLibs.class));

        if (database != null && database.isConnected()) {
            database.disconnect();
            ConsoleUtil.sendMessage("  &f| Successfully disconnected database!");
        }
    }

    private void initiateDatabase() {
        try {
            databaseHandler = new SQLHandler(
                    this,
                    host,
                    port,
                    databaseName,
                    username,
                    password,
                    "gems_balance",
                    "uuid",
                    Map.of("gems", 0));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        database = new Database(
                host,
                port,
                databaseName,
                username,
                password);
        try {
            database.connect();
            ConsoleUtil.sendMessage("  &f| Successfully connected to database!");
        } catch (SQLException exception) {
            ConsoleUtil.sendMessage("  &f| An error occurred while accessing the database: " + exception.getMessage());
        }

        for (Player player : Bukkit.getOnlinePlayers()) {
            getDatabaseHandler().loadPlayer(player);
        }

    }

    private void initiateLicense() {
        if (new LicenseGate("a1d82")
                .verify(fileUtil.getTextFromFile(this, "license").trim(), "vitalgems")
                .isValid()) {
            ConsoleUtil.sendMessage("  &f|");
            ConsoleUtil.sendMessage("  &f| VitalGems - Successfully verified license!");
            ConsoleUtil.sendMessage("  &f| Version - 1.0.0");
            ConsoleUtil.sendMessage("  &f| Vital Development - https://discord.gg/eqyXAH7T2k");
            ConsoleUtil.sendMessage("  &f|");
        } else {
            ConsoleUtil.sendMessage("  &f|");
            ConsoleUtil.sendMessage("  &f| VitalGems - Failed to verify license!");
            ConsoleUtil.sendMessage("  &f| Need your license? Join the discord below!");
            ConsoleUtil.sendMessage("  &f| Vital Development - https://discord.gg/eqyXAH7T2k");
            ConsoleUtil.sendMessage("  &f|");
            getServer().getPluginManager().disablePlugin(this);
        }
    }

    private void initiateFiles() {
        fileUtil.createTxtFile(this, "license");
        fileUtil.createYmlFile(this, "lang.yml");
        lang = new ConfigHandler(this, fileUtil.getYmlFile(this, "lang.yml"));
        getConfig().options().copyDefaults();
        saveDefaultConfig();
    }

    private void initiatePAPI() {
        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new PlaceholderAPI(this).register();
        }
    }

    private void initiateLib() {
        if (getServer().getPluginManager().isPluginEnabled("VitalLibs")) {
            ConsoleUtil.sendMessage("  &f|");
            ConsoleUtil.sendMessage("  &f| VitalGems - Successfully detected VitalLibs");
            ConsoleUtil.sendMessage("  &f|");
        } else {
            ConsoleUtil.sendMessage("  &f|");
            ConsoleUtil.sendMessage("  &f| VitalGems - Failed to detected VitalLibs");
            ConsoleUtil.sendMessage("  &f| Vital Development - https://discord.gg/eqyXAH7T2k");
            ConsoleUtil.sendMessage("  &f|");
            getServer().getPluginManager().disablePlugin(this);
        }
    }

    private void initiateCommands() {
        new GemsCmd(this,
                "gems",
                new String[]{"gem", "points", "gm", "g", "coins"},
                "Main command for gems",
                "vitalgems.base");
    }


    private void initiateLeaderboard() {
        JavaPlugin plugin = this;
        new BukkitRunnable() {
            @Override
            public void run() {
                Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
                    gemsLeaderboard = getDatabaseHandler().getAllPlayerValues("gems").entrySet()
                            .stream()
                            .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                            .limit(15)
                            .collect(Collectors.toMap(
                                    Map.Entry::getKey,
                                    Map.Entry::getValue,
                                    (e1, e2) -> e1,
                                    LinkedHashMap::new));

                });
            }
        }.runTaskTimer(plugin, 0L, 10 * 60 * 20L);
    }

    private void initiateSaveTask() {
        JavaPlugin plugin = this;
        new BukkitRunnable() {
            @Override
            public void run() {
                Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
                    for (Player player : Bukkit.getOnlinePlayers()) {
                        getDatabaseHandler().savePlayer(player);
                    }
                });
            }
        }.runTaskTimer(plugin, 0L, 15 * 60 * 20L);
    }

    private void initiateRewardsTask() {
        ConfigHandler langHandler = new ConfigHandler(this, new FileUtil().getYmlFile(this, "lang.yml"));
        ConfigHandler configHandler = new ConfigHandler(this, new FileUtil().getYmlFile(this, "config.yml"));
        String playtimePath = "gems.playtime-rewards.automatic";
        int amount = configHandler.getInt(playtimePath + ".amount");
        JavaPlugin plugin = this;
        new BukkitRunnable() {
            @Override
            public void run() {
                Bukkit.getScheduler().runTask(plugin, () -> {
                    for (Player player : Bukkit.getOnlinePlayers()) {
                        player.sendMessage(langHandler.getMessage("messages.gems-add-recipient")
                                .replace("{AMOUNT}", NumberFormat.getInstance().format(amount)));
                    }
                });
                Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
                    for (Player player : Bukkit.getOnlinePlayers()) {
                        getDatabaseHandler().addValue(player.getUniqueId(), "gems", amount);
                    }
                });
            }
        }.runTaskTimer(plugin, 0L, configHandler.getInt(playtimePath + ".time") * 60 * 20L);
    }

    public Database getDatabase() {
        return database;
    }

    public SQLHandler getDatabaseHandler() {
        return databaseHandler;
    }

    public ConfigHandler getLangFile() {
        return lang;
    }

    public HashMap<UUID, Integer> getGemsLeaderboard() {
        return gemsLeaderboard;
    }
}
