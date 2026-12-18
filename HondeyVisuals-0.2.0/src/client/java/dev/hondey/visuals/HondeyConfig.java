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
    public int hitboxColor = 0xFFFF4FCB;
    public int hitboxFillColor = 0x884A27C8;
    public int hitboxHoverColor = 0xFFFFB347;
    public int hitboxHoverFillColor = 0x887A4A16;
    public float hitboxOpacity = 0.38f;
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

    public boolean hudEnabled = true;
    public boolean hudPotionStatus = true;
    public boolean hudWatermark = true;
    public int watermarkX = 8;
    public int watermarkY = 8;
    public int potionX = 8;
    public int potionY = 34;

    private HondeyConfig() {}

    public static HondeyConfig get() { return INSTANCE; }
    public static Path getFile() { return FILE; }

    public static synchronized void load() {
        if (Files.exists(FILE)) {
            try {
                HondeyConfig loaded = GSON.fromJson(Files.readString(FILE), HondeyConfig.class);
                if (loaded != null) INSTANCE = loaded;
            } catch (Exception exception) {
                System.err.println("[Hondey Visuals] Config could not be read; defaults loaded: " + exception.getMessage());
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
            System.err.println("[Hondey Visuals] Config could not be saved: " + exception.getMessage());
        }
    }
}
