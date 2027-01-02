package tr.kunefe.menu;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class KunefeMenuClient implements ClientModInitializer {
    private static final int ORANGE = 0xFFFF8C00;
    private static int loginIn = -1;
    private static String loginPw;
    private static String pendingIp;
    private static boolean pendingForce;
    private static int scanCd;
    private static int titleTicks;
    private static KeyBinding menuKey;
    private static KeyBinding emoteKey;

    private static boolean isLobby(String addr) {
        if (addr == null) return false;
        String h = IpLock.hostOf(addr.trim());
        String ours = IpLock.hostOf(KunefeApi.SERVER_IP);
        return h != null && h.equals(ours);
    }

    private static void scanFiles(MinecraftClient mc) {
        try {
            Path dir = KunefeJoin.dir();
            Path j = dir.resolve("kunefe_join.txt");
            Path a = dir.resolve("kunefe_autojoin.txt");
            Path f = Files.exists(j) ? j : (Files.exists(a) ? a : null);
            if (f == null) return;
            String ip = Files.readString(f, StandardCharsets.UTF_8).trim();
            Files.deleteIfExists(f);
            if (!ip.isEmpty() && IpLock.allowed(IpLock.hostOf(ip))) {
                pendingIp = ip;
                pendingForce = (f == j);
            }
        } catch (Throwable ignored) {}
    }

    private static void say(String m) {
        MinecraftClient mc = MinecraftClient.getInstance();
        mc.execute(() -> { if (mc.player != null) mc.player.sendMessage(Text.literal("§6[Künefe] §f" + m), false); });
    }

    private static void admin(String path, String player, String item) {
        Cloud.async(() -> {
            try {
                String[] id = Cloud.identity();
                if (id == null) { say("Bunun için oyunu KünefeLauncher ile açmalısın."); return; }
                com.google.gson.JsonObject o = new com.google.gson.JsonObject();
                o.addProperty("admin", id[0]);
                o.addProperty("token", id[1]);
                o.addProperty("name", player.toLowerCase(java.util.Locale.ROOT));
                o.addProperty("item", item);
                String r = Cloud.adminPost(path, o.toString());
                com.google.gson.JsonObject j = com.google.gson.JsonParser.parseString(r).getAsJsonObject();
                say(j.has("ok") && j.get("ok").getAsBoolean() ? "Tamam: " + player + " / " + item : "Hata: " + (j.has("err") ? j.get("err").getAsString() : r));
            } catch (Exception e) {
                say("Buluta ulaşılamadı.");
            }
        });
    }

    private static void vip(String player, int tier, int days) {
        Cloud.async(() -> {
            try {
                String[] id = Cloud.identity();
                if (id == null) { say("Bunun için oyunu KünefeLauncher ile açmalısın."); return; }
                com.google.gson.JsonObject o = new com.google.gson.JsonObject();
                o.addProperty("admin", id[0]);
                o.addProperty("token", id[1]);
                o.addProperty("name", player.toLowerCase(java.util.Locale.ROOT));
                o.addProperty("tier", tier);
                o.addProperty("days", days);
                com.google.gson.JsonObject j = com.google.gson.JsonParser.parseString(Cloud.adminPost("/admin/vip", o.toString())).getAsJsonObject();
                say(j.get("ok").getAsBoolean() ? "VIP tanımlandı: " + player + " seviye " + tier + " / " + days + " gün" : "Hata: " + (j.has("err") ? j.get("err").getAsString() : ""));
            } catch (Exception e) { say("Buluta ulaşılamadı."); }
        });
    }

    private static void registerCommands() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(
                ClientCommandManager.literal("kunefe")
                        .requires(src -> src.getPlayer() != null && src.getPlayer().getPermissions().hasPermission(new net.minecraft.command.permission.Permission.Level(net.minecraft.command.permission.PermissionLevel.GAMEMASTERS)))
                        .then(ClientCommandManager.literal("vip")
                                .then(ClientCommandManager.argument("oyuncu", StringArgumentType.word())
                                        .then(ClientCommandManager.argument("seviye", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 4))
                                                .then(ClientCommandManager.argument("gun", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 3650)).executes(c -> {
                                                    vip(StringArgumentType.getString(c, "oyuncu"),
                                                            com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "seviye"),
                                                            com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "gun"));
                                                    return 1;
                                                })))))
                        .then(ClientCommandManager.literal("ver")
                                .then(ClientCommandManager.argument("oyuncu", StringArgumentType.word())
                                        .then(ClientCommandManager.argument("esya", StringArgumentType.word()).executes(c -> {
                                            admin("/admin/grant", StringArgumentType.getString(c, "oyuncu"), StringArgumentType.getString(c, "esya"));
                                            return 1;
                                        }))))
                        .then(ClientCommandManager.literal("al")
                                .then(ClientCommandManager.argument("oyuncu", StringArgumentType.word())
                                        .then(ClientCommandManager.argument("esya", StringArgumentType.word()).executes(c -> {
                                            admin("/admin/revoke", StringArgumentType.getString(c, "oyuncu"), StringArgumentType.getString(c, "esya"));
                                            return 1;
                                        }))))
                        .then(ClientCommandManager.literal("yardim").executes(c -> {
                            say("/kunefe ver <oyuncu> <c4|e5>  (c=kozmetik, e=emote)  |  /kunefe al <oyuncu> <eşya>  |  /kunefe vip <oyuncu> <0-4> <gün>");
                            return 1;
                        }))));
    }

    @Override
    public void onInitializeClient() {
        KunefeConfig.load();
        HudConfig.load();

        HudModules.zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("Künefe: Yakınlaştır",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, KeyBinding.Category.MISC));
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("Künefe: Menüyü aç",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, KeyBinding.Category.MISC));

        emoteKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("Künefe: Emote menüsü",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_Y, KeyBinding.Category.MISC));
        registerCommands();
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, ctx) -> {
            if (renderer instanceof net.minecraft.client.render.entity.PlayerEntityRenderer) {
                helper.register(new CosmeticFeature((net.minecraft.client.render.entity.PlayerEntityRenderer) renderer));
            }
        });

        HudRenderCallback.EVENT.register((ctx, tc) -> HudModules.renderAll(ctx));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            try { HudModules.tick(mc); Presence.tick(mc); Cosmetics.tick(mc); Emotes.tick(mc); Cloud.tick(mc); Effects.tick(mc); } catch (Throwable ignored) {}
            try {
                if (menuKey != null && menuKey.wasPressed() && mc.currentScreen == null && mc.player != null) {
                    mc.setScreen(new ModulesScreen(null, 0));
                }
            } catch (Throwable ignored) {}
            try {
                if (emoteKey != null && emoteKey.wasPressed() && mc.currentScreen == null && mc.player != null) {
                    mc.setScreen(new ModulesScreen(null, 3));
                }
            } catch (Throwable ignored) {}
            try {
                if (loginIn > 0 && --loginIn == 0 && loginPw != null && mc.getNetworkHandler() != null) {
                    mc.getNetworkHandler().sendChatCommand("login " + loginPw);
                    loginPw = null;
                }
            } catch (Throwable ignored) {}
            try {
                if (--scanCd <= 0) { scanCd = 20; scanFiles(mc); }
                // yükleme ekranı bitip ana menü ~5 sn sabit kalmadan bağlanma (siyah ekranı önler)
                if (mc.getOverlay() == null && mc.world == null && mc.currentScreen != null) titleTicks++; else if (mc.world == null) titleTicks = 0;
                if (pendingIp != null && mc.getOverlay() == null
                        && (pendingForce ? mc.world != null || titleTicks > 100 : (mc.world == null && titleTicks > 100))) {
                    String ip = pendingIp;
                    pendingIp = null;
                    pendingForce = false;
                    KunefeJoin.connect(mc, ip);
                }
            } catch (Throwable ignored) {}
        });
        AttackEntityCallback.EVENT.register((p, w, h, e, hit) -> {
            if (w.isClient()) HudModules.onAttack();
            return ActionResult.PASS;
        });

        // Lobi (AuthMe) otomatik giriş: sunucu "/login" isteyince şifreyi gönder.
        ClientReceiveMessageEvents.GAME.register((msg, overlay) -> {
            try {
                if (loginPw == null || overlay) return;
                String s = msg.getString().toLowerCase(java.util.Locale.ROOT);
                MinecraftClient mc = MinecraftClient.getInstance();
                if (s.contains("/login") && mc.getNetworkHandler() != null) {
                    String pw = loginPw;
                    loginPw = null;
                    loginIn = -1;
                    mc.execute(() -> mc.getNetworkHandler().sendChatCommand("login " + pw));
                }
            } catch (Throwable ignored) {}
        });

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            try {
                ServerInfo si = client.getCurrentServerEntry();
                if (si == null || client.isInSingleplayer()) { KunefeJoin.writeState(""); return; }
                KunefeJoin.writeState(si.address);
                if (isLobby(si.address)) {
                    Path lf = KunefeJoin.dir().resolve("kunefe_login.txt");
                    if (Files.exists(lf)) {
                        String pw = Files.readString(lf, StandardCharsets.UTF_8).trim();
                        if (!pw.isEmpty()) { loginPw = pw; loginIn = 80; }
                    }
                }
                if (!IpLock.allowed(IpLock.hostOf(si.address))) {
                    client.execute(() -> {
                        if (client.world != null) client.world.disconnect(net.minecraft.text.Text.empty());
                        client.disconnect(net.minecraft.text.Text.empty());
                        client.setScreen(new net.minecraft.client.gui.screen.DisconnectedScreen(new TitleScreen(),
                                Text.translatable("connect.failed"), Text.literal("Connection refused: getsockopt")));
                    });
                }
            } catch (Throwable ignored) {}
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> KunefeJoin.writeState(""));

        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            try {
                if (screen instanceof TitleScreen) {
                    Screens.getButtons(screen).add(new KUi.KButton(w / 2 - 100, 40, 200, 20, Text.literal("KünefeCraft'a Katıl"),
                            b -> KunefeJoin.connect(client, KunefeApi.SERVER_IP)).primary());
                    ScreenEvents.afterRender(screen).register((s, ctx, mx, my, d) -> {
                        ctx.drawCenteredTextWithShadow(client.textRenderer, Text.literal("KÜNEFECRAFT"), w / 2, 26, ORANGE);
                        ctx.drawCenteredTextWithShadow(client.textRenderer, Text.literal("Künefe Menü v2.2 • Emoteler (Y) • Menü (Sağ Shift)"), w / 2, h - 12, 0xFFFFD27F);
                    });
                } else if (screen instanceof GameMenuScreen && client.player != null) {
                    client.execute(() -> {
                        if (client.currentScreen instanceof GameMenuScreen) client.setScreen(new KunefePauseScreen());
                    });
                }
            } catch (Throwable ignored) {}
        });
    }
}
