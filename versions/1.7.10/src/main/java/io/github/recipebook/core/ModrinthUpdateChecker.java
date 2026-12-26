package io.github.recipebook.core;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public final class ModrinthUpdateChecker {
    public static final String PROJECT_SLUG = "backported-recipe-book";
    public static final String MODRINTH_URL = "https://modrinth.com/mod/" + PROJECT_SLUG;

    private static final AtomicBoolean STARTED = new AtomicBoolean(false);
    private static final AtomicBoolean NOTIFIED = new AtomicBoolean(false);
    private static final AtomicReference<String> LATEST_VERSION = new AtomicReference<String>(null);

    private ModrinthUpdateChecker() {
    }

    public static void startCheck(final String mcVersion, final String currentVersion) {
        if (!STARTED.compareAndSet(false, true)) {
            return;
        }
        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    String latest = fetchLatestVersion(mcVersion, currentVersion);
                    if (latest != null && isNewer(latest, currentVersion)) {
                        LATEST_VERSION.set(latest);
                    }
                } catch (Throwable ignored) {
                }
            }
        }, "BackportedRecipeBook-UpdateChecker");
        thread.setDaemon(true);
        thread.start();
    }

    public static String pollUpdateVersion() {
        String latest = LATEST_VERSION.get();
        if (latest == null || !NOTIFIED.compareAndSet(false, true)) {
            return null;
        }
        return latest;
    }

    private static String fetchLatestVersion(String mcVersion, String currentVersion) throws Exception {
        String loaders = URLEncoder.encode("[\"forge\"]", "UTF-8");
        String games = URLEncoder.encode("[\"" + mcVersion + "\"]", "UTF-8");
        String urlStr = "https://api.modrinth.com/v2/project/" + PROJECT_SLUG
                + "/version?loaders=" + loaders + "&game_versions=" + games;

        HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(4000);
        conn.setReadTimeout(4000);
        conn.setRequestProperty("User-Agent", "BD-9430/" + PROJECT_SLUG + "/" + currentVersion);

        if (conn.getResponseCode() != 200) {
            conn.disconnect();
            return null;
        }

        InputStreamReader reader = new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8);
        try {
            JsonElement root = new JsonParser().parse(reader);
            if (!root.isJsonArray()) {
                return null;
            }
            JsonArray arr = root.getAsJsonArray();
            String best = null;
            for (JsonElement el : arr) {
                if (!el.isJsonObject()) {
                    continue;
                }
                JsonObject obj = el.getAsJsonObject();
                if (!obj.has("version_number")) {
                    continue;
                }
                String v = obj.get("version_number").getAsString();
                if (best == null || isNewer(v, best)) {
                    best = v;
                }
            }
            return best;
        } finally {
            reader.close();
            conn.disconnect();
        }
    }

    public static boolean isNewer(String candidate, String current) {
        int[] a = parseVersion(candidate);
        int[] b = parseVersion(current);
        int len = Math.max(a.length, b.length);
        for (int i = 0; i < len; i++) {
            int va = i < a.length ? a[i] : 0;
            int vb = i < b.length ? b[i] : 0;
            if (va != vb) {
                return va > vb;
            }
        }
        return false;
    }

    private static int[] parseVersion(String raw) {
        if (raw == null) {
            return new int[0];
        }
        String s = raw.trim();
        if (s.startsWith("v") || s.startsWith("V")) {
            s = s.substring(1);
        }
        int dash = s.indexOf('-');
        if (dash >= 0) {
            s = s.substring(0, dash);
        }
        String[] parts = s.split("\\.");
        int[] nums = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            try {
                nums[i] = Integer.parseInt(parts[i].replaceAll("[^0-9]", ""));
            } catch (NumberFormatException ignored) {
                nums[i] = 0;
            }
        }
        return nums;
    }
}
