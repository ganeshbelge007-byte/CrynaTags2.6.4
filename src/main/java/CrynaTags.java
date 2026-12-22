package com.cryna.tags;

import com.cryna.tags.command.TagCommand;
import com.cryna.tags.hook.CrynaPlaceholderExpansion;
import com.cryna.tags.manager.TagManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

public final class CrynaTags extends JavaPlugin {
    private final MiniMessage miniMessage = MiniMessage.miniMessage();
    private TagManager tagManager;

    @Override public void onEnable() {
        saveDefaultConfig();
        tagManager = new TagManager(this);
        TagCommand command = new TagCommand(this);
        getCommand("crynatags").setExecutor(command);
        getCommand("crynatags").setTabCompleter(command);
        getCommand("tags").setExecutor(command);
        getCommand("tags").setTabCompleter(command);
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) new CrynaPlaceholderExpansion(this).register();
        Bukkit.getPluginManager().registerEvents(tagManager, this);
        Bukkit.getOnlinePlayers().forEach(this::refreshPlayerTag);
        getLogger().info("CrynaTags enabled. LuckPerms=" + (Bukkit.getPluginManager().getPlugin("LuckPerms") != null)
                + ", PlaceholderAPI=" + (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null)
                + ", PacketEvents=" + (Bukkit.getPluginManager().getPlugin("packetevents") != null));
    }

    public TagManager tags() { return tagManager; }
    public MiniMessage mini() { return miniMessage; }
    public Component component(String text) { return miniMessage.deserialize(text == null ? "" : text); }
    public void send(org.bukkit.command.CommandSender sender, String message) {
        sender.sendMessage(component(getConfig().getString("messages.prefix", "") + message));
    }
    public void refreshPlayerTag(Player target) {
        if (!getConfig().getBoolean("settings.tag-after-player-name", true)) return;
        String tag = tagManager.getAppliedDisplay(target.getUniqueId());
        String teamName = "ct_" + target.getUniqueId().toString().replace("-", "").substring(0, 12);
        // A scoreboard is viewer-specific, so update every online viewer's board.
        for (Player viewer : Bukkit.getOnlinePlayers()) {
            Scoreboard board = viewer.getScoreboard();
            if (board == Bukkit.getScoreboardManager().getMainScoreboard()) {
                board = Bukkit.getScoreboardManager().getNewScoreboard();
                viewer.setScoreboard(board);
            }
            Team team = board.getTeam(teamName);
            if (team == null) team = board.registerNewTeam(teamName);
            team.addEntry(target.getName());
            team.suffix(tag.isBlank() ? Component.empty() : component(" " + tag));
        }
    }
    @Override public void onDisable() { if (tagManager != null) tagManager.save(); }
}
