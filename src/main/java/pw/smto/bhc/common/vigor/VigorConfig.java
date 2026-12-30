package pw.smto.bhc.common.vigor;
import com.google.gson.*;
import java.io.Reader;
import java.nio.file.*;
import net.fabricmc.loader.api.FabricLoader;
import pw.smto.bhc.common.BaubleyHeartCanisters;
/** config/bhc/bow.json */
public final class VigorConfig {
    public static int durability = 0;
    public static double damagePerHeart = 0.5;
    static void load() {
        try {
            Path dir = FabricLoader.getInstance().getConfigDir().resolve("bhc");
            Path file = dir.resolve("bow.json");
            Files.createDirectories(dir);
            if (!Files.exists(file)) Files.writeString(file, "{\n  \"durability\": 0,\n  \"damage_per_heart\": 0.5\n}\n");
            try (Reader r = Files.newBufferedReader(file)) {
                JsonObject o = JsonParser.parseReader(r).getAsJsonObject();
                if (o.has("durability")) durability = (int) o.get("durability").getAsDouble();
                if (o.has("damage_per_heart")) damagePerHeart = o.get("damage_per_heart").getAsDouble();
            }
        } catch (Exception e) {
            BaubleyHeartCanisters.LOGGER.warn("Invalid bow.json, using defaults", e);
        }
    }
}
