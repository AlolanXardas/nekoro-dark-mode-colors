package dev.xardas.nekorodarkmodecolors;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * config/Nekoro/DarkModeColors/colors.json:
 * {"enabled": true, "theme": "NDMC:000000.160a1f....", "saved": ["NDMC:...", "", "", "", ""]}
 */
public final class ColorsConfig {
    public static final int SLOTS = 5;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static boolean loaded;
    private static boolean enabled = true;
    private static Theme theme;
    private static final Theme[] saved = new Theme[SLOTS];

    private static Path file() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("config/Nekoro/DarkModeColors/colors.json");
    }

    public static boolean enabled() {
        load();
        return enabled;
    }

    public static Theme theme() {
        load();
        return theme;
    }

    public static Theme saved(int slot) {
        load();
        return saved[slot];
    }

    /** What the pack is built from: "off" or the theme code. */
    public static String key() {
        return enabled() ? theme().code() : "off";
    }

    public static void set(boolean on, Theme value, Theme[] slots) {
        load();
        enabled = on;
        theme = value;
        System.arraycopy(slots, 0, saved, 0, SLOTS);
        save();
    }

    /** Saved slots are kept even when the screen is cancelled. */
    public static void saveSlot(int slot, Theme value) {
        load();
        saved[slot] = value;
        save();
    }

    private static void save() {
        JsonObject json = new JsonObject();
        json.addProperty("enabled", enabled);
        json.addProperty("theme", theme.code());
        JsonArray slots = new JsonArray();
        for (Theme t : saved) slots.add(t == null ? "" : t.code());
        json.add("saved", slots);
        try {
            Files.createDirectories(file().getParent());
            Files.writeString(file(), GSON.toJson(json) + "\n", StandardCharsets.UTF_8);
        } catch (IOException e) {
            NekoroDarkModeColors.LOG.warn("Could not save {}", file(), e);
        }
    }

    private static void load() {
        if (loaded) return;
        loaded = true;
        theme = Palette.PRESETS[0].theme;
        try {
            if (!Files.exists(file())) {
                save();
                return;
            }
            JsonObject json = GSON.fromJson(Files.readString(file(), StandardCharsets.UTF_8), JsonObject.class);
            if (json == null) return;
            if (json.has("enabled")) enabled = json.get("enabled").getAsBoolean();
            if (json.has("theme")) {
                Theme t = Theme.parse(json.get("theme").getAsString());
                if (t != null) theme = t;
            }
            if (json.has("saved")) {
                JsonArray slots = json.getAsJsonArray("saved");
                for (int i = 0; i < Math.min(SLOTS, slots.size()); i++) {
                    JsonElement e = slots.get(i);
                    saved[i] = e.isJsonPrimitive() ? Theme.parse(e.getAsString()) : null;
                }
            }
        } catch (Exception e) {
            NekoroDarkModeColors.LOG.warn("Could not read {}, using gray", file(), e);
        }
    }
}
