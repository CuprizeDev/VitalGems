package com.vitaldev.gems.inventories;

import com.vitaldev.gems.Gems;
import com.vitaldev.vitallibs.config.ConfigHandler;
import com.vitaldev.vitallibs.database.SQLHandler;
import com.vitaldev.vitallibs.inventory.InventoryBuilder;
import com.vitaldev.vitallibs.items.ItemHandler;
import com.vitaldev.vitallibs.util.*;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.text.NumberFormat;
import java.util.Objects;
import java.util.UUID;

public class ShopInv {

    private final SQLHandler databaseHandler;
    public Gems plugin;
    public ShopInv(Gems plugin, SQLHandler databaseHandler) {
        this.plugin = plugin;
        this.databaseHandler = databaseHandler;
    }

    public void openMenuInventory(Player player) {

        String closePath = "gems.shop.close";
        String fillerPath = "gems.shop.filler";
        String infoPath = "gems.shop.info";

        ConfigHandler configHandler = new ConfigHandler(this.plugin, new FileUtil().getYmlFile(this.plugin, "config.yml"));

        InventoryBuilder builder = new InventoryBuilder(configHandler.getInt("gems.shop.size"),
                configHandler.getMessage("gems.shop.title"));

        ItemStack filler = ItemHandler.buildItem(Objects.requireNonNull(Material.getMaterial(configHandler.getString(fillerPath + ".material"))),
                configHandler.getString(fillerPath + ".name"),
                configHandler.getInt(fillerPath + ".amount"),
                configHandler.getStringList(fillerPath + ".lore"),
                configHandler.getBoolean(fillerPath + ".glow"),
                true);

        builder.addItem(configHandler.getInt(infoPath + ".slot"),
                ItemHandler.buildItem(Objects.requireNonNull(Material.getMaterial(configHandler.getString(infoPath + ".material"))),
                        configHandler.getString(infoPath + ".name"),
                        configHandler.getInt(infoPath + ".amount"),
                        configHandler.getStringList(infoPath + ".lore"),
                        configHandler.getBoolean(infoPath + ".glow"),
                        true),
                event -> event.setCancelled(true));

        builder.setCloseButton(ItemHandler.buildItem(Objects.requireNonNull(Material.getMaterial(configHandler.getString(closePath + ".material"))),
                        configHandler.getString(closePath + ".name"),
                        configHandler.getInt(closePath + ".amount"),
                        configHandler.getStringList(closePath + ".lore"),
                        configHandler.getBoolean(closePath + ".glow"),
                        true),
                event -> {
            event.setCancelled(true);
            player.closeInventory();
        });

        builder.fillWithBorderItem(filler);

        for (String category : configHandler.getConfigurationSection("gems.shop.categories").getKeys(false)) {

            String categoriesPath = "gems.shop.categories." + category;

            builder.addItem(configHandler.getInt(categoriesPath + ".slot"),
                    ItemHandler.buildItem(Objects.requireNonNull(Material.getMaterial(configHandler.getString(categoriesPath + ".material"))),
                            configHandler.getString(categoriesPath + ".name"),
                            configHandler.getInt(categoriesPath + ".amount"),
                            configHandler.getStringList(categoriesPath + ".lore"),
                            configHandler.getBoolean(categoriesPath + ".glow"),
                            true),
                    event -> openCategoryInventory(player, category));
        }

        builder.open(player);
    }

    public void openCategoryInventory(Player player, String category) {

        String closePath = "gems.shop.close";
        String fillerPath = "gems.shop.filler";
        String previousPath = "gems.shop.previous";
        UUID playerUUID = player.getUniqueId();
        int balance = databaseHandler.getValue(playerUUID,  "gems");
        NumberFormat format = NumberFormat.getInstance();

        ConfigHandler configHandler = new ConfigHandler(this.plugin, new FileUtil().getYmlFile(this.plugin, "config.yml"));
        ConfigHandler langHandler = new ConfigHandler(this.plugin, new FileUtil().getYmlFile(this.plugin, "lang.yml"));
        InventoryBuilder builder = new InventoryBuilder(configHandler.getInt("gems.shop.size"), configHandler.getMessage("gems.shop.title"));
        ItemStack filler = ItemHandler.buildItem(Objects.requireNonNull(Material.getMaterial(configHandler.getString(fillerPath + ".material"))),
                configHandler.getString(fillerPath + ".name"),
                configHandler.getInt(fillerPath + ".amount"),
                configHandler.getStringList(fillerPath + ".lore"),
                configHandler.getBoolean(fillerPath + ".glow"),
                true);

        builder.fillWithBorderItem(filler)
                .setBackButton(ItemHandler.buildItem(Objects.requireNonNull(Material.getMaterial(configHandler.getString(previousPath + ".material"))),
                                configHandler.getString(previousPath + ".name"),
                                configHandler.getInt(previousPath + ".amount"),
                                configHandler.getStringList(previousPath + ".lore"),
                                configHandler.getBoolean(previousPath + ".glow"),
                                true),
                        event -> {
                            event.setCancelled(true);
                            openMenuInventory(player);
                        })
                .setCloseButton(ItemHandler.buildItem(Objects.requireNonNull(Material.getMaterial(configHandler.getString(closePath + ".material"))),
                                configHandler.getString(closePath + ".name"),
                                configHandler.getInt(closePath + ".amount"),
                                configHandler.getStringList(closePath + ".lore"),
                                configHandler.getBoolean(closePath + ".glow"),
                                true),
                        event -> {
                            event.setCancelled(true);
                            player.closeInventory();
                        });

        for (String item : configHandler.getConfigurationSection("gems.shop.shops." + category + ".").getKeys(false)) {

            String itemPath = "gems.shop.shops." + category + "." + item;
            int price = configHandler.getInt(itemPath + ".price");

            builder.addItem(configHandler.getInt(itemPath + ".slot"),
                    ItemHandler.buildItem(Objects.requireNonNull(Material.getMaterial(configHandler.getString(itemPath + ".material"))),
                            configHandler.getString(itemPath + ".name"),
                            configHandler.getInt(itemPath + ".amount"),
                            configHandler.getStringList(itemPath + ".lore"),
                            configHandler.getBoolean(itemPath + ".glow"),
                            true),
                    event -> {


                if (!player.hasPermission(configHandler.getString(itemPath + ".requirements.has-permission")) &&
                        configHandler.getConfigurationSection(itemPath).contains(".requirements.has-permission")) {
                    player.sendMessage(langHandler.getMessage("messages.cant-buy"));
                    return;
                }

                if (player.hasPermission(configHandler.getString(itemPath + ".requirements.no-permission")) &&
                        configHandler.getConfigurationSection(itemPath).contains(".requirements.has-permission")) {
                    player.sendMessage(langHandler.getMessage("messages.already-owned"));
                    return;
                }

                if (!(databaseHandler.getValue(playerUUID, "gems") >= price)) {
                    player.sendMessage(langHandler.getMessage("messages.shop-not-enough")
                            .replace("{AMOUNT}", format.format(price-balance)));
                } else {
                    ConsoleUtil.sendCommand(configHandler.getString(itemPath + ".command").replace("{PLAYER}", player.getName()));
                    player.sendMessage(langHandler.getMessage("messages.shop-purchased")
                            .replace("{AMOUNT}", format.format(price)));
                    databaseHandler.removeValue(playerUUID, "gems", price);
                    this.plugin.getDatabaseHandler().savePlayer(player);
                }
                event.setCancelled(true);
                player.closeInventory();
            });
        }
        builder.open(player);
    }
}
