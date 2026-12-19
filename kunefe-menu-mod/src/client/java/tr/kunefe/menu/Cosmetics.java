package tr.kunefe.menu;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Künefe model kozmetikleri (assets/kunefemenu/cosmetics.json içinden okunur). */
public final class Cosmetics {
    public static final Identifier TEX = Identifier.of("kunefemenu", "textures/cosmetic.png");

    public static final class Spec {
        public String name;
        public boolean head, back, glow;
        public ModelPart model;
    }

    public static final List<Spec> SPECS = new ArrayList<>();
    /** NAMES[0] = "Yok", NAMES[i] = i. kozmetik */
    public static String[] NAMES = {"Yok"};
    /** Menüde önizleme: > 0 ise oyuncu bu kozmetikle çizilir. */
    public static int forceId;
    public static boolean previewFlip;

    static {
        load();
    }

    private Cosmetics() {}

    private static float f(JsonObject o, String k) {
        return o.get(k).getAsFloat();
    }

    private static void load() {
        try {
            JsonObject root = JsonParser.parseReader(new InputStreamReader(
                    Cosmetics.class.getResourceAsStream("/assets/kunefemenu/cosmetics.json"), StandardCharsets.UTF_8)).getAsJsonObject();
            int tex = root.get("texture").getAsInt();
            JsonArray items = root.getAsJsonArray("items");
            List<String> names = new ArrayList<>();
            names.add("Yok");
            for (JsonElement e : items) {
                JsonObject it = e.getAsJsonObject();
                Spec sp = new Spec();
                sp.name = it.get("name").getAsString();
                sp.head = it.get("attach").getAsString().equals("head");
                sp.back = it.get("back").getAsBoolean();
                sp.glow = it.get("glow").getAsBoolean();
                ModelData md = new ModelData();
                int n = 0;
                for (JsonElement pe : it.getAsJsonArray("parts")) {
                    JsonObject p = pe.getAsJsonObject();
                    JsonArray pv = p.getAsJsonArray("pivot");
                    JsonArray rt = p.getAsJsonArray("rot");
                    md.getRoot().addChild("p" + (n++),
                            ModelPartBuilder.create().uv(p.get("u").getAsInt(), p.get("v").getAsInt())
                                    .cuboid(f(p, "x"), f(p, "y"), f(p, "z"), f(p, "w"), f(p, "h"), f(p, "d")),
                            ModelTransform.of(pv.get(0).getAsFloat(), pv.get(1).getAsFloat(), pv.get(2).getAsFloat(),
                                    (float) Math.toRadians(rt.get(0).getAsFloat()), (float) Math.toRadians(rt.get(1).getAsFloat()),
                                    (float) Math.toRadians(rt.get(2).getAsFloat())));
                }
                sp.model = TexturedModelData.of(md, tex, tex).createModel();
                SPECS.add(sp);
                names.add(sp.name);
            }
            NAMES = names.toArray(new String[0]);
        } catch (Throwable t) {
            SPECS.clear();
            NAMES = new String[]{"Yok"};
        }
    }

    public static Spec spec(int id) {
        return id >= 1 && id <= SPECS.size() ? SPECS.get(id - 1) : null;
    }

    /** 1-3 ücretsiz, 4+ ücretli. */
    public static boolean free(int id) {
        return !Cloud.premium("c", id);
    }

    /** Seçili ve sahip olunan kozmetik (yoksa 0). */
    public static int selected() {
        int c = KunefeConfig.d.cosmetic;
        if (c <= 0 || c >= NAMES.length) return 0;
        return Cloud.owns("c", c) ? c : 0;
    }

    /** Verilen oyuncu için giyilecek kozmetik. */
    public static int idFor(net.minecraft.entity.player.PlayerEntity p) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (p == mc.player) return forceId > 0 ? forceId : selected();
        Integer c = Cloud.COS.get(p.getName().getString().toLowerCase(java.util.Locale.ROOT));
        return c == null ? 0 : c;
    }

    public static void tick(MinecraftClient mc) {
        // model tabanlı: her kare çizimde yapılır, burada iş yok
    }
}
