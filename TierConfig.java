package id.tierdisplay;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public class TierConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("tierdisplay.json");

    private static TierConfig instance = new TierConfig();

    public boolean enabled = true;
    public String shownMode = "auto";
    public Map<String, String> self = new LinkedHashMap<>();
    public Map<String, String> all = new LinkedHashMap<>();
    public Map<String, Map<String, String>> players = new LinkedHashMap<>();

    public static TierConfig get() {
        return instance;
    }

    /** false kalau file rusak; data di memori tetap dipakai. */
    public static boolean load() {
        if (!Files.exists(FILE)) return true;
        try {
            TierConfig c = GSON.fromJson(Files.readString(FILE), TierConfig.class);
            if (c == null) return true;
            if (c.shownMode == null) c.shownMode = "auto";
            if (c.self == null) c.self = new LinkedHashMap<>();
            if (c.all == null) c.all = new LinkedHashMap<>();
            if (c.players == null) c.players = new LinkedHashMap<>();
            instance = c;
            return true;
        } catch (Exception e) {
            System.err.println("[TierDisplay] Config rusak: " + e.getMessage());
            return false;
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(instance));
        } catch (IOException e) {
            System.err.println("[TierDisplay] Gagal menyimpan: " + e.getMessage());
        }
    }
}
