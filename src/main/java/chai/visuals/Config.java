package chai.visuals;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Config {
    public boolean hud = true, info = true, armor = true, cooldown = true,
            cps = true, keys = true, fullbright = false, marksList = true,
            watermark = true, effects = true, triggerbot = false, freecam = false;
    public int theme = 0, crosshair = 1;
    public List<Mark> marks = new ArrayList<>();

    public static class Mark {
        public String world;
        public int x, y, z;
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("chaivisuals.json");

    public static Config load() {
        try {
            if (Files.exists(FILE)) {
                Config c = GSON.fromJson(Files.readString(FILE), Config.class);
                if (c != null) return c;
            }
        } catch (Exception e) {
            System.err.println("[Chai Visuals] config load failed: " + e);
        }
        return new Config();
    }

    public void save() {
        try {
            Files.writeString(FILE, GSON.toJson(this));
        } catch (Exception e) {
            System.err.println("[Chai Visuals] config save failed: " + e);
        }
    }
}
