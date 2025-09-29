package com.vitaldev.gems.hooks;

import com.vitaldev.gems.Gems;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;

import java.text.NumberFormat;

public class PlaceholderAPI extends PlaceholderExpansion {

    public final Gems plugin;

    public PlaceholderAPI(Gems plugin) {
        this.plugin = plugin;
    }

    NumberFormat format = NumberFormat.getInstance();

    @Override
    public @NotNull String getAuthor() {
        return "Cuprize";
    }

    @Override
    public @NotNull String getIdentifier() {
        return "vitalgems";
    }

    @Override
    public @NotNull String getVersion() {
        return "0.1.0";
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onRequest(OfflinePlayer player, String params) {
        if (params.equalsIgnoreCase("balance")) {
            return format.format(this.plugin.getDatabaseHandler().getValue(player.getUniqueId(),  "gems"));
        }
        return null;
    }
}
