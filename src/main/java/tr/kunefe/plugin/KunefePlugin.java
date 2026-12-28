package tr.kunefe.plugin;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public class KunefePlugin extends JavaPlugin implements org.bukkit.event.Listener {
    private static final Pattern NAME = Pattern.compile("^\\w{1,16}$");
    private static final Pattern ITEM = Pattern.compile("^[ce]\\d{1,2}$");
    static { System.setProperty("java.net.preferIPv4Stack", "true"); }
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    /** Yeni oyuncu: konsoldan LuckPerms VIP + bulutta 7 gün VIP + Discord duyurusu. */
    @org.bukkit.event.EventHandler
    public void onJoin(org.bukkit.event.player.PlayerJoinEvent e) {
        org.bukkit.entity.Player p = e.getPlayer();
        if (p.hasPlayedBefore() || !getConfig().getBoolean("welcome.enabled", true)) return;
        String name = p.getName();
        String cmd = getConfig().getString("welcome.console-command", "lp user %player% parent addtemp vip 7d");
        getServer().getScheduler().runTaskLater(this, () -> {
            getServer().dispatchCommand(getServer().getConsoleSender(), cmd.replace("%player%", name));
            for (String line : getConfig().getStringList("welcome.messages"))
                p.sendMessage(org.bukkit.ChatColor.translateAlternateColorCodes('&', line.replace("%player%", name)));
        }, 40L);
        String key = getConfig().getString("key", "");
        if (!key.isEmpty() && !key.startsWith("BURAYA") && getConfig().getBoolean("welcome.cloud-vip", true)) {
            post(getServer().getConsoleSender(), "/admin/vip", "{\"key\":\"" + esc(key) + "\",\"name\":\"" + name.toLowerCase(Locale.ROOT) + "\",\"tier\":1,\"days\":7}");
        }
    }

    private static String esc(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private void post(CommandSender who, String path, String json) {
        String url = getConfig().getString("worker-url", "");
        getServer().getScheduler().runTaskAsynchronously(this, () -> {
            String msg;
            try {
                HttpRequest r = HttpRequest.newBuilder(URI.create(url + path)).timeout(Duration.ofSeconds(10))
                        .header("Content-Type", "application/json").header("User-Agent", "KunefeConsole/1.0")
                        .POST(HttpRequest.BodyPublishers.ofString(json)).build();
                HttpResponse<String> res = http.send(r, HttpResponse.BodyHandlers.ofString());
                msg = res.body().contains("\"ok\":true") ? "Tamam." : "Hata: " + res.body();
            } catch (Exception e) {
                msg = "Buluta ulasilamadi: " + e.getMessage();
            }
            final String m = msg;
            getServer().getScheduler().runTask(this, () -> who.sendMessage("[Kunefe] " + m));
        });
    }

    @Override
    public boolean onCommand(CommandSender s, Command c, String l, String[] a) {
        if (!s.hasPermission("kunefe.admin")) { s.sendMessage("Yetkin yok."); return true; }
        String key = getConfig().getString("key", "");
        if (key.isEmpty() || key.startsWith("BURAYA")) { s.sendMessage("config.yml icindeki key ayarlanmamis."); return true; }
        if (a.length >= 3 && (a[0].equalsIgnoreCase("ver") || a[0].equalsIgnoreCase("al"))) {
            String item = a[2].toLowerCase(Locale.ROOT);
            if (!NAME.matcher(a[1]).matches() || !ITEM.matcher(item).matches()) { s.sendMessage("Ornek: /kunefe ver Ali c4  (c=kozmetik, e=emote)"); return true; }
            post(s, a[0].equalsIgnoreCase("ver") ? "/admin/grant" : "/admin/revoke",
                    "{\"key\":\"" + esc(key) + "\",\"name\":\"" + a[1].toLowerCase(Locale.ROOT) + "\",\"item\":\"" + item + "\"}");
            return true;
        }
        if (a.length >= 4 && a[0].equalsIgnoreCase("vip")) {
            try {
                int tier = Integer.parseInt(a[2]), days = Integer.parseInt(a[3]);
                if (!NAME.matcher(a[1]).matches() || tier < 0 || tier > 4 || days < 1) throw new NumberFormatException();
                post(s, "/admin/vip", "{\"key\":\"" + esc(key) + "\",\"name\":\"" + a[1].toLowerCase(Locale.ROOT) + "\",\"tier\":" + tier + ",\"days\":" + days + "}");
            } catch (NumberFormatException e) {
                s.sendMessage("Ornek: /kunefe vip Ali 2 30  (seviye 0-4, gun)");
            }
            return true;
        }
        s.sendMessage("/kunefe ver <oyuncu> <c4|e5>  |  /kunefe al <oyuncu> <esya>  |  /kunefe vip <oyuncu> <0-4> <gun>");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender s, Command c, String l, String[] a) {
        if (a.length == 1) return List.of("ver", "al", "vip");
        return List.of();
    }
}
