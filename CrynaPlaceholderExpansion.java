package com.cryna.tags.hook;

import com.cryna.tags.CrynaTags;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

public final class CrynaPlaceholderExpansion extends PlaceholderExpansion {
    private final CrynaTags plugin;
    public CrynaPlaceholderExpansion(CrynaTags plugin) { this.plugin=plugin; }
    @Override public String getIdentifier() { return "crynatags"; }
    @Override public String getAuthor() { return "Cryna"; }
    @Override public String getVersion() { return plugin.getDescription().getVersion(); }
    @Override public boolean persist() { return true; }
    @Override public String onRequest(OfflinePlayer player, String params) {
        if (params.equalsIgnoreCase("tag")) return player == null ? "" : plugin.tags().getAppliedDisplay(player.getUniqueId());
        if (params.equalsIgnoreCase("tag_id")) return player == null ? "" : plugin.tags().getAppliedId(player.getUniqueId());
        if (params.toLowerCase().startsWith("tag_")) {
            String name=params.substring(4); OfflinePlayer target=Bukkit.getOfflinePlayer(name);
            return plugin.tags().getAppliedDisplay(target.getUniqueId());
        }
        return null;
    }
}
