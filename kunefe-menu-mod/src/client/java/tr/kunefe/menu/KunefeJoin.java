package tr.kunefe.menu;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Sunucuya bağlanma ve launcher'dan gelen arkadaş listesi. */
public final class KunefeJoin {
    public static final class Friend {
        public String name, game, addr;
    }

    private static List<Friend> cache = new ArrayList<>();
    private static long cacheAt;

    private KunefeJoin() {}

    public static void connect(MinecraftClient client, String ip) {
        if (!IpLock.allowed(IpLock.hostOf(ip))) return;
        try {
            ServerAddress addr = ServerAddress.parse(ip);
            ServerInfo si = new ServerInfo("KünefeCraft", ip, ServerInfo.ServerType.OTHER);
            TitleScreen ts = new TitleScreen();
            if (client.world != null) {
                client.world.disconnect(net.minecraft.text.Text.empty());
                client.disconnect(net.minecraft.text.Text.empty());
            }
            ConnectScreen.connect(ts, client, addr, si, false, null);
        } catch (Throwable ignored) {}
    }

    public static Path dir() {
        return FabricLoader.getInstance().getGameDir();
    }

    /** kunefe_friends.txt: her satır "isim|oyun|adres". */
    public static List<Friend> friends() {
        long now = System.currentTimeMillis();
        if (now - cacheAt < 4000) return cache;
        cacheAt = now;
        List<Friend> out = new ArrayList<>();
        try {
            Path f = dir().resolve("kunefe_friends.txt");
            if (Files.exists(f)) {
                for (String l : Files.readAllLines(f, StandardCharsets.UTF_8)) {
                    String[] p = l.split("\\|", -1);
                    if (p.length < 1 || p[0].isBlank()) continue;
                    Friend fr = new Friend();
                    fr.name = p[0].trim();
                    fr.game = p.length > 1 ? p[1].trim() : "";
                    fr.addr = p.length > 2 ? p[2].trim() : "";
                    out.add(fr);
                }
            }
        } catch (Exception ignored) {}
        cache = out;
        return out;
    }

    public static void writeState(String address) {
        try {
            Files.writeString(dir().resolve("kunefe_state.txt"), address == null ? "" : address, StandardCharsets.UTF_8);
        } catch (Exception ignored) {}
    }
}
