package com.cryna.tags.command;

import com.cryna.tags.CrynaTags;
import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import java.util.*;
import java.util.stream.Collectors;

public final class TagCommand implements TabExecutor {
    private final CrynaTags plugin;
    public TagCommand(CrynaTags plugin) { this.plugin = plugin; }
    private void msg(CommandSender s, String key, String... replacements) {
        String value = plugin.getConfig().getString("messages." + key, "<red>Missing message: " + key);
        for (int i=0;i<replacements.length;i+=2) value=value.replace("{"+replacements[i]+"}", replacements[i+1]);
        plugin.send(s, value);
    }
    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] a) {
        if (command.getName().equalsIgnoreCase("tags")) {
            if (a.length == 0) { msg(sender,"list","tags",String.join(", ",plugin.tags().getTags())); return true; }
            if (a.length == 2 && a[0].equalsIgnoreCase("apply")) {
                if (!(sender instanceof Player p)) { msg(sender,"player-only"); return true; }
                boolean ok=plugin.tags().apply(p.getUniqueId(),a[1]); msg(sender,ok?"applied":"not-found","tag",a[1],"player",p.getName()); return true;
            }
            msg(sender,"usage"); return true;
        }
        if (!sender.hasPermission("crynatags.admin")) { msg(sender,"no-permission"); return true; }
        if (a.length == 0) { msg(sender,"usage"); return true; }
        switch (a[0].toLowerCase(Locale.ROOT)) {
            case "create" -> { if (a.length < 3) { msg(sender,"usage"); break; } String display=String.join(" ",Arrays.copyOfRange(a,2,a.length)); boolean ok=plugin.tags().create(a[1],display); if(ok) msg(sender,"created","tag",a[1]); else msg(sender,"not-found","tag",a[1]); }
            case "delete" -> { if(a.length<2){msg(sender,"usage");break;} boolean ok=plugin.tags().delete(a[1]); msg(sender,ok?"deleted":"not-found","tag",a[1]); }
            case "set", "apply" -> { if(a.length<3){msg(sender,"usage");break;} Player target=Bukkit.getPlayerExact(a[1]); if(target==null){plugin.send(sender,"<red>Player is not online.");break;} boolean ok=plugin.tags().apply(target.getUniqueId(),a[2]); msg(sender,ok?"applied":"not-found","tag",a[2],"player",target.getName()); }
            case "remove" -> { if(a.length<2){msg(sender,"usage");break;} Player target=Bukkit.getPlayerExact(a[1]); if(target==null){plugin.send(sender,"<red>Player is not online.");break;} plugin.tags().remove(target.getUniqueId()); msg(sender,"removed","player",target.getName()); }
            case "list" -> msg(sender,"list","tags",String.join(", ",plugin.tags().getTags()));
            case "reload" -> { plugin.reloadConfig(); plugin.send(sender,plugin.getConfig().getString("messages.reloaded","<green>Reloaded.")); Bukkit.getOnlinePlayers().forEach(plugin::refreshPlayerTag); }
            default -> msg(sender,"usage");
        }
        return true;
    }
    @Override public List<String> onTabComplete(CommandSender s, Command c, String alias, String[] a) {
        if(c.getName().equalsIgnoreCase("tags")) return a.length==1?List.of("apply").stream().filter(x->x.startsWith(a[0].toLowerCase())).toList():a.length==2?plugin.tags().getTags().stream().filter(x->x.startsWith(a[1].toLowerCase())).toList():List.of();
        if(a.length==1) return Arrays.asList("create","delete","set","apply","remove","list","reload").stream().filter(x->x.startsWith(a[0].toLowerCase())).toList();
        if(a.length==2 && List.of("delete").contains(a[0].toLowerCase())) return plugin.tags().getTags().stream().filter(x->x.startsWith(a[1].toLowerCase())).toList();
        if(a.length==2 && List.of("set","apply","remove").contains(a[0].toLowerCase())) return Bukkit.getOnlinePlayers().stream().map(Player::getName).filter(x->x.toLowerCase().startsWith(a[1].toLowerCase())).collect(Collectors.toList());
        if(a.length==3 && List.of("set","apply").contains(a[0].toLowerCase())) return plugin.tags().getTags().stream().filter(x->x.startsWith(a[2].toLowerCase())).toList();
        return List.of();
    }
}
