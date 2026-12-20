package tr.kunefe.menu;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Künefe Menü ayarları (config/kunefemenu.json). */
public final class KunefeConfig {
    public static final int VER = 22;

    public static final class Data {
        public int ver = 0;
        // nişangah
        public boolean crossOn = true;
        public int crossStyle = 0;      // 0 artı, 1 nokta, 2 kare, 3 T
        public int crossColor = 0;      // CROSS_COLORS indeksi
        public int crossSize = 5;
        public int crossGap = 3;
        public int crossThick = 1;
        public boolean crossRedOnTarget = true;
        // el eşyası konumu (0.01 blok birimi), handScale yüzde
        public boolean handOn = false;
        public int handX = -8;
        public int handY = -6;
        public int handZ = 30;
        public int handScale = 150;
        public boolean fullbright = false;
        // yeni modüller
        public boolean sprintLock = false;
        public boolean zoom = true;
        public boolean hitboxes = false;
        public boolean clearWeather = false;
        public int timeMode = 0;        // 0 kapalı, 1 gündüz, 2 gün batımı, 3 gece
        public int cosmetic = 0;        // Cosmetics.NAMES indeksi
        public boolean cosmeticSmart = true;
        public boolean noCrystalFx = false;
        public int trail = 0;           // 0 kapalı, 1 alev, 2 kalp, 3 büyü, 4 kıvılcım
        public boolean noCrystalSmoke = false;
    }

    public static final int[] CROSS_COLORS = {0xFFFF8C00, 0xFFFFFFFF, 0xFF55FF55, 0xFFFF5555, 0xFF55AAFF, 0xFFFFFF55};
    public static final String[] CROSS_COLOR_NAMES = {"Turuncu", "Beyaz", "Yeşil", "Kırmızı", "Mavi", "Sarı"};
    public static final String[] CROSS_STYLES = {"Artı", "Nokta", "Kare", "T"};

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static Data d = new Data();

    private KunefeConfig() {}

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("kunefemenu.json");
    }

    public static void load() {
        try {
            Path p = file();
            if (Files.exists(p)) {
                Data x = GSON.fromJson(Files.readString(p, StandardCharsets.UTF_8), Data.class);
                if (x != null) d = x;
            }
        } catch (Exception ignored) {
            // bozuk dosya: varsayılanlar
        }
        if (d.ver < VER) {
            // v2.1: nişangah ve el konumu otomatik aktif
            Data n = new Data();
            n.fullbright = d.fullbright;
            n.crossStyle = d.crossStyle;
            n.crossColor = d.crossColor;
            n.crossSize = d.crossSize;
            n.crossGap = d.crossGap;
            n.crossThick = d.crossThick;
            n.ver = VER;
            d = n;
            save();
        }
    }

    public static void save() {
        try {
            Files.writeString(file(), GSON.toJson(d), StandardCharsets.UTF_8);
        } catch (Exception ignored) {
        }
    }
}
