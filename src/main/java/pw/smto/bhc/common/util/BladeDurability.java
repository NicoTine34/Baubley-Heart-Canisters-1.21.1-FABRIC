package pw.smto.bhc.common.util;

import com.google.gson.JsonParser;
import java.io.Reader;
import java.nio.file.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.component.DataComponentTypes;
import pw.smto.bhc.common.BaubleyHeartCanisters;
import pw.smto.bhc.common.Registry;

/** config/bhc/blade.json : durabilité (0 = incassable) et dégâts par coeur de la Blade of Vitality. */
public class BladeDurability implements ModInitializer {
    public static double damagePerHeart = 1.0;

    public static double damage(int base, int hearts) { return base + hearts * damagePerHeart; }

    public static double bonus(int hearts) { return hearts * damagePerHeart; }

    public void onInitialize() {
        int value = 0; // 0 = incassable
        try {
            Path dir = FabricLoader.getInstance().getConfigDir().resolve("bhc");
            Path file = dir.resolve("blade.json");
            Files.createDirectories(dir);
            if (!Files.exists(file)) Files.writeString(file, "{\n  \"durability\": 0,\n  \"damage_per_heart\": 1.0\n}\n");
            try (Reader r = Files.newBufferedReader(file)) {
                var json = JsonParser.parseReader(r).getAsJsonObject();
                if (json.has("durability")) value = (int) json.get("durability").getAsDouble();
                if (json.has("damage_per_heart")) damagePerHeart = json.get("damage_per_heart").getAsDouble();
            }
        } catch (Exception e) {
            BaubleyHeartCanisters.LOGGER.warn("Invalid blade.json, using defaults", e);
        }
        Integer max = value > 0 ? Integer.valueOf(value) : null;
        DefaultItemComponentEvents.MODIFY.register(context -> context.modify(Registry.Items.BLADE_OF_VITALITY,
                builder -> builder.add(DataComponentTypes.MAX_DAMAGE, max)));
    }
}
