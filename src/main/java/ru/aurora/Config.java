package ru.aurora;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

public class Config {
    public Set<Feature> enabled = new HashSet<>(Set.of(Feature.INFO, Feature.ARMOR, Feature.TARGET,
            Feature.CROSSHAIR, Feature.JUMP_CIRCLE, Feature.HIT_PARTICLES, Feature.KEYS, Feature.EFFECTS));
    public int theme;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("aurora2.json");
    private static final int[] COLORS = {0xFF8C7BFF, 0xFF36D6C3, 0xFFFF6FA5, 0xFFFFB13B};
    static final String[] THEMES = {"Фиолетовая", "Бирюзовая", "Розовая", "Янтарная"};

    boolean on(Feature f) { return enabled.contains(f); }
    int color() { return COLORS[Math.floorMod(theme, COLORS.length)]; }

    static Config load() {
        try {
            Config c = new Gson().fromJson(Files.readString(FILE), Config.class);
            return c != null ? c : new Config();
        } catch (Exception e) {
            return new Config();
        }
    }

    void save() {
        try { Files.writeString(FILE, new Gson().toJson(this)); }
        catch (Exception e) { e.printStackTrace(); }
    }
}
