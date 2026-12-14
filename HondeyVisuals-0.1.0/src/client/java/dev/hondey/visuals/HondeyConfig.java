package dev.hondey.visuals;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class HondeyConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("hondey-visuals.json");
    private static HondeyConfig INSTANCE = new HondeyConfig();

    public boolean hitboxEnabled = false;
    public boolean hitboxEyeLine = true;
    public int hitboxColor = 0xFF9B5CFF;
    public float hitboxOpacity = 0.85f;
    public float hitboxThickness = 1.5f;
    public boolean hitboxFullFrame = true;

    public boolean handsEnabled = false;
    public String handsPattern = "gradient";
    public int handsPrimary = 0xFF9B5CFF;
    public int handsSecondary = 0xFF35D6FF;
    public float handsOpacity = 1.0f;
    public float handsScale = 1.0f;
    public boolean handsAffectItems = true;

    public boolean worldEnabled = false;
    public String worldPreset = "default";
    public int skyColor = 0xFF6D42B8;
    public int fogColor = 0xFF302044;
    public float fogDensity = 0.5f;
    public boolean worldStars = true;
    public boolean worldAurora = false;
    public int worldStarCount = 100;

    private HondeyConfig() {}

    public static HondeyConfig get() {
        return INSTANCE;
    }

    public static synchronized void load() {
        if (Files.exists(FILE)) {
            try {
                HondeyConfig loaded = GSON.fromJson(Files.readString(FILE), HondeyConfig.class);
                if (loaded != null) {
                    INSTANCE = loaded;
                }
            } catch (Exception exception) {
                System.err.println("[Hondey Visuals] Config could not be read; defaults loaded: "
                        + exception.getMessage());
                INSTANCE = new HondeyConfig();
            }
        }
        save();
    }

    public static synchronized void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(INSTANCE));
        } catch (IOException exception) {
            System.err.println("[Hondey Visuals] Config could not be saved: "
                    + exception.getMessage());
        }
    }
}
