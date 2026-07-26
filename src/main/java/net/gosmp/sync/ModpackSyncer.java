package net.gosmp.sync;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;

import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;

public class ModpackSyncer {

    private static final String MANIFEST_URL = "https://gosmp.net/modpack.json";

    public static volatile boolean syncing = false;
    public static volatile int total = 0;
    public static volatile int done = 0;
    public static volatile String currentFile = "";

    public static void syncOnStartup() {
        GoSmpSync.LOGGER.info("[GoSMP Sync] syncOnStartup() called, starting thread");
        Thread t = new Thread(() -> {
            try {
                GoSmpSync.LOGGER.info("[GoSMP Sync] Thread started, sleeping 4s...");
                Thread.sleep(4000);
                GoSmpSync.LOGGER.info("[GoSMP Sync] Starting download...");
                syncing = true;
                List<String> installed = download();
                syncing = false;
                currentFile = "";
                GoSmpSync.LOGGER.info("[GoSMP Sync] Download complete — {} new mod(s)", installed.size());
                if (!installed.isEmpty()) {
                    Minecraft mc = Minecraft.getInstance();
                    mc.execute(() -> {
                        GoSmpSync.LOGGER.info("[GoSMP Sync] Showing toast...");
                        SystemToast.add(
                            mc.gui.toastManager(),
                            SystemToast.SystemToastId.PERIODIC_NOTIFICATION,
                            Component.literal("GoSMP Sync"),
                            Component.literal(installed.size() + " mod(s) downloaded — restart Minecraft!")
                        );
                    });
                }
            } catch (Exception e) {
                syncing = false;
                GoSmpSync.LOGGER.warn("[GoSMP Sync] syncOnStartup failed: {}", e.getMessage());
                e.printStackTrace();
            }
        }, "gosmp-sync-startup");
        t.setDaemon(true);
        t.start();
    }

    public static void syncAsync(Minecraft client) {
        Thread t = new Thread(() -> {
            try {
                List<String> installed = download();
                if (!installed.isEmpty()) {
                    client.execute(() -> {
                        if (client.player != null) {
                            client.player.sendSystemMessage(Component.literal(
                                "§a[GoSMP] §f" + installed.size() + " new mod(s) downloaded — restart Minecraft!"));
                        }
                    });
                }
            } catch (Exception e) {
                GoSmpSync.LOGGER.warn("[GoSMP Sync] syncAsync failed: {}", e.getMessage());
            }
        }, "gosmp-sync-async");
        t.setDaemon(true);
        t.start();
    }

    private static List<String> download() throws Exception {
        GoSmpSync.LOGGER.info("[GoSMP Sync] Fetching manifest from {}", MANIFEST_URL);
        String json = fetch(MANIFEST_URL);
        JsonObject manifest = JsonParser.parseString(json).getAsJsonObject();
        JsonArray mods = manifest.getAsJsonArray("mods");
        Path modsDir = FabricLoader.getInstance().getGameDir().resolve("mods");
        GoSmpSync.LOGGER.info("[GoSMP Sync] Mods dir: {}", modsDir);

        List<JsonObject> toDownload = new ArrayList<>();
        for (JsonElement el : mods) {
            JsonObject mod = el.getAsJsonObject();
            String filename = mod.get("filename").getAsString();
            String hash = mod.has("sha256") ? mod.get("sha256").getAsString() : null;
            Path dest = modsDir.resolve(filename);
            if (!Files.exists(dest) || (hash != null && !sha256(dest).equalsIgnoreCase(hash))) {
                toDownload.add(mod);
            }
        }

        total = toDownload.size();
        done = 0;
        GoSmpSync.LOGGER.info("[GoSMP Sync] {} mods need downloading", total);

        List<String> installed = new ArrayList<>();
        for (JsonObject mod : toDownload) {
            String filename = mod.get("filename").getAsString();
            String url      = mod.get("url").getAsString();
            currentFile = filename;
            GoSmpSync.LOGGER.info("[GoSMP Sync] Downloading {}", filename);
            downloadFile(url, modsDir.resolve(filename));
            done++;
            installed.add(filename);
        }
        return installed;
    }

    private static String fetch(String url) throws Exception {
        HttpURLConnection c = open(url, 30_000);
        try (BufferedReader br = new BufferedReader(new InputStreamReader(c.getInputStream()))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line).append('\n');
            return sb.toString();
        } finally { c.disconnect(); }
    }

    private static void downloadFile(String url, Path dest) throws Exception {
        HttpURLConnection c = open(url, 120_000);
        try (InputStream is = c.getInputStream()) {
            Files.copy(is, dest, StandardCopyOption.REPLACE_EXISTING);
        } finally { c.disconnect(); }
    }

    private static HttpURLConnection open(String url, int readTimeout) throws Exception {
        HttpURLConnection c = (HttpURLConnection) URI.create(url).toURL().openConnection();
        c.setConnectTimeout(10_000);
        c.setReadTimeout(readTimeout);
        c.setRequestProperty("User-Agent", "GoSMP-Sync/1.0");
        return c;
    }

    private static String sha256(Path file) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] hash = md.digest(Files.readAllBytes(file));
        StringBuilder sb = new StringBuilder();
        for (byte b : hash) sb.append(String.format("%02x", b));
        return sb.toString();
    }
}
