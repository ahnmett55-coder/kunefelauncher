package tr.kunefe.menu;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.MinecraftClient;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Künefe bulutu (Cloudflare Worker): sahip olunan eşyalar ve diğer launcher oyuncularının kozmetikleri. */
public final class Cloud {
    public static final String BASE = "https://kunefe-online.mahmut-ulu-27.workers.dev";
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();

    /** Ücretli eşyalar: "c4" kozmetik 4, "e5" emote 5. Diğerleri herkese açık. */
    public static final int[] PREMIUM_COS = {4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16};
    public static final int[] PREMIUM_EMO = {5, 6, 7, 8, 9, 10, 11, 12};
    private static final int[] PRICE_C = {0, 0, 0, 0, 150, 120, 180, 400, 200, 250, 220, 90, 130, 100, 300, 450, 500};
    private static final int[] PRICE_E = {0, 0, 0, 0, 0, 150, 120, 180, 100, 100, 200, 150, 120};

    /** Site Kredisi cinsinden fiyat; 0 = ücretsiz. */
    public static int price(String kind, int id) {
        int[] p = kind.equals("c") ? PRICE_C : PRICE_E;
        if (kind.equals("c") && id >= p.length) return 90 + (id % 5) * 30;
        return id >= 0 && id < p.length ? p[id] : 0;
    }

    // VIP seviyeleri
    public static final String[] TIER_NAMES = {"Üyelik yok", "VIP", "VIP+", "MVIP", "KünefeVIP"};
    public static final int[] TIER_PRICE = {0, 100, 150, 200, 250};
    // 3 aylık: aylığın %10 indirimli hali
    public static int price3(int tier) { return (int) Math.round(TIER_PRICE[tier] * 3 * 0.9); }
    private static final int[] TIER_C = {0, 0, 0, 0, 1, 1, 1, 2, 2, 3, 3, 1, 1, 1, 2, 2, 3};
    private static final int[] TIER_E = {0, 0, 0, 0, 0, 1, 1, 1, 2, 2, 3, 3, 4};
    public static volatile int tier;
    public static volatile long tierExp;

    public static int needTier(String kind, int id) {
        int[] t = kind.equals("c") ? TIER_C : TIER_E;
        if (kind.equals("c") && id >= t.length) return 1 + (id % 3);
        return id >= 0 && id < t.length ? t[id] : 0;
    }

    public static final Set<String> OWN = ConcurrentHashMap.newKeySet();
    public static final Map<String, Integer> COS = new ConcurrentHashMap<>();
    private static long lastOwn, lastCos, lastSet;
    private static int lastSent = -1;

    private Cloud() {}

    public static boolean premium(String kind, int id) {
        if (kind.equals("c") && id > 16) return true;
        int[] l = kind.equals("c") ? PREMIUM_COS : PREMIUM_EMO;
        for (int x : l) if (x == id) return true;
        return false;
    }

    public static boolean owns(String kind, int id) {
        return !premium(kind, id) || OWN.contains(kind + id) || tier >= Math.max(1, needTier(kind, id));
    }

    private static String q(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    private static String send(String method, String path, String body) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(BASE + path)).timeout(Duration.ofSeconds(8))
                .header("User-Agent", "KunefeMenu/2.2");
        if (body != null) b.header("Content-Type", "application/json").method(method, HttpRequest.BodyPublishers.ofString(body));
        else b.method(method, HttpRequest.BodyPublishers.noBody());
        HttpResponse<String> r = HTTP.send(b.build(), HttpResponse.BodyHandlers.ofString());
        return r.body();
    }

    public static void async(Runnable r) {
        Thread t = new Thread(r, "kunefe-cloud");
        t.setDaemon(true);
        t.start();
    }

    /** Launcher'ın yazdığı kunefe_cloud.txt: "ad|token". Yönetici doğrulaması bununla yapılır. */
    public static String[] identity() {
        try {
            java.nio.file.Path f = MinecraftClient.getInstance().runDirectory.toPath().resolve("kunefe_cloud.txt");
            if (!java.nio.file.Files.exists(f)) return null;
            String[] a = java.nio.file.Files.readString(f, java.nio.charset.StandardCharsets.UTF_8).trim().split("\\|");
            return a.length == 2 ? a : null;
        } catch (Exception e) { return null; }
    }

    /** Kimlikli istek (ad+token launcher dosyasından). */
    public static String authPost(String path, JsonObject extra) throws Exception {
        String[] id = identity();
        if (id == null) throw new IllegalStateException("kimlik");
        extra.addProperty("name", id[0]);
        extra.addProperty("token", id[1]);
        return send("POST", path, extra.toString());
    }

    public static void refresh() { lastOwn = 0; }

    public static String adminPost(String path, String json) throws Exception {
        return send("POST", path, json);
    }

    public static void tick(MinecraftClient mc) {
        if (mc.player == null) return;
        long now = System.currentTimeMillis();
        final String me = mc.player.getName().getString().toLowerCase(Locale.ROOT);
        if (now - lastOwn > 60_000) {
            lastOwn = now;
            async(() -> {
                try {
                    JsonObject o = JsonParser.parseString(send("GET", "/own?name=" + q(me), null)).getAsJsonObject();
                    JsonArray a = o.getAsJsonArray("own");
                    tier = o.has("tier") ? o.get("tier").getAsInt() : 0;
                    tierExp = o.has("exp") ? o.get("exp").getAsLong() : 0;
                    OWN.clear();
                    if (a != null) for (JsonElement e : a) OWN.add(e.getAsString());
                } catch (Exception ignored) {}
            });
        }
        if (now - lastCos > 10_000) {
            lastCos = now;
            async(() -> {
                try {
                    JsonObject o = JsonParser.parseString(send("GET", "/cos/all", null)).getAsJsonObject().getAsJsonObject("map");
                    COS.clear();
                    if (o != null) for (Map.Entry<String, JsonElement> e : o.entrySet()) COS.put(e.getKey(), e.getValue().getAsInt());
                } catch (Exception ignored) {}
            });
        }
        int mine = Cosmetics.selected();
        if (now - lastSet > 30_000 || mine != lastSent) {
            lastSet = now;
            lastSent = mine;
            async(() -> {
                try { send("POST", "/cos/set?name=" + q(me) + "&c=" + mine, null); } catch (Exception ignored) {}
            });
        }
    }
}
