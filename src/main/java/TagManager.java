package com.cryna.tags.manager;

import com.cryna.tags.CrynaTags;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.io.File;
import java.io.IOException;
import java.util.*;

public final class TagManager implements Listener {
    private final CrynaTags plugin;
    private final File dataFile;
    private YamlConfiguration data;
    public TagManager(CrynaTags plugin) {
        this.plugin = plugin; this.dataFile = new File(plugin.getDataFolder(), "players.yml");
        if (!plugin.getDataFolder().exists()) plugin.getDataFolder().mkdirs();
        data = YamlConfiguration.loadConfiguration(dataFile);
    }
    public Set<String> getTags() {
        ConfigurationSection section = plugin.getConfig().getConfigurationSection("tags");
        return section == null ? new LinkedHashSet<>() : section.getKeys(false);
    }
    public boolean create(String id, String display) {
        if (id == null || !id.matches("[a-zA-Z0-9_-]{1,24}") || plugin.getConfig().contains("tags." + id)) return false;
        plugin.getConfig().set("tags." + id + ".display", display); plugin.saveConfig(); return true;
    }
    public boolean delete(String id) {
        if (!plugin.getConfig().contains("tags." + id)) return false;
        plugin.getConfig().set("tags." + id, null);
        for (String uuid : data.getKeys(false)) if (id.equalsIgnoreCase(data.getString(uuid))) data.set(uuid, null);
        save(); plugin.saveConfig();
        Bukkit.getOnlinePlayers().forEach(plugin::refreshPlayerTag); return true;
    }
    public boolean apply(UUID uuid, String id) {
        if (!plugin.getConfig().contains("tags." + id)) return false;
        Player player = Bukkit.getPlayer(uuid);
        if (plugin.getConfig().getBoolean("settings.require-tag-permission", false) && player != null) {
            String node = plugin.getConfig().getString("settings.permission-format", "crynatags.tag.{tag}").replace("{tag}", id);
            if (!player.hasPermission(node)) return false;
        }
        data.set(uuid.toString(), id); save(); if (player != null) plugin.refreshPlayerTag(player); return true;
    }
    public void remove(UUID uuid) { data.set(uuid.toString(), null); save(); Player p = Bukkit.getPlayer(uuid); if (p != null) plugin.refreshPlayerTag(p); }
    public String getAppliedId(UUID uuid) { return data.getString(uuid.toString(), ""); }
    public String getAppliedDisplay(UUID uuid) {
        String id = getAppliedId(uuid); if (id.isBlank()) return "";
        return plugin.getConfig().getString("tags." + id + ".display", "");
    }
    public void save() { try { data.save(dataFile); } catch (IOException e) { plugin.getLogger().severe("Could not save players.yml: " + e.getMessage()); } }
    @EventHandler public void onJoin(PlayerJoinEvent event) { Bukkit.getScheduler().runTask(plugin, () -> plugin.refreshPlayerTag(event.getPlayer())); }
    @EventHandler public void onQuit(PlayerQuitEvent event) { /* scoreboard entry is cleaned up with the player */ }
}
