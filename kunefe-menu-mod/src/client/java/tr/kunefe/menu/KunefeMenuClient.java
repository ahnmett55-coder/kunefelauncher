package tr.kunefe.menu;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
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
    private static KeyBinding menuKey;

    private static boolean isLobby(String addr) {
        if (addr == null) return false;
        String a = addr.trim();
        String lob = KunefeApi.LOGIN_SERVER;
        if (a.equals(lob)) return true;
        return false;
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

    @Override
    public void onInitializeClient() {
        KunefeConfig.load();
        HudConfig.load();

        HudModules.zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("Künefe: Yakınlaştır",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "KünefeCraft"));
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("Künefe: Menüyü aç",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "KünefeCraft"));

        HudRenderCallback.EVENT.register((ctx, tc) -> HudModules.renderAll(ctx));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            try { HudModules.tick(mc); Presence.tick(mc); Cosmetics.tick(mc); } catch (Throwable ignored) {}
            try {
                if (menuKey != null && menuKey.wasPressed() && mc.currentScreen == null && mc.player != null) {
                    mc.setScreen(new ModulesScreen(null, 0));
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
                if (pendingIp != null && mc.getOverlay() == null
                        && (pendingForce || (mc.world == null && mc.currentScreen != null))) {
                    String ip = pendingIp;
                    pendingIp = null;
                    pendingForce = false;
                    KunefeJoin.connect(mc, ip);
                }
            } catch (Throwable ignored) {}
        });
        AttackEntityCallback.EVENT.register((p, w, h, e, hit) -> {
            if (w.isClient) HudModules.onAttack();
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
                        if (client.world != null) client.world.disconnect();
                        client.disconnect();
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
                    ScreenEvents.afterRender(screen).register((s, ctx, mx, my, d) ->
                            ctx.drawCenteredTextWithShadow(client.textRenderer, Text.literal("KÜNEFECRAFT"), w / 2, 26, ORANGE));
                } else if (screen instanceof GameMenuScreen && client.player != null) {
                    client.execute(() -> {
                        if (client.currentScreen instanceof GameMenuScreen) client.setScreen(new KunefePauseScreen());
                    });
                }
            } catch (Throwable ignored) {}
        });
    }
}
