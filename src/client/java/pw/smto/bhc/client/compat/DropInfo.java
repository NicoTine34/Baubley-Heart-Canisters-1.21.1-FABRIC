package pw.smto.bhc.client.compat;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import pw.smto.bhc.common.BaubleyHeartCanisters;
import pw.smto.bhc.common.Registry;
import pw.smto.bhc.common.config.ConfigHandler;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Builds the "dropped by ..." description lines shared by the JEI and REI integrations. */
public class DropInfo {
    /** Item -> description lines, only for items that actually have a drop source. */
    public static Map<Item, List<Text>> all() {
        Map<Item, List<Text>> result = new LinkedHashMap<>();
        addHeart(result, "red", Registry.Items.RED_HEART);
        addHeart(result, "yellow", Registry.Items.YELLOW_HEART);
        addHeart(result, "green", Registry.Items.GREEN_HEART);
        addHeart(result, "blue", Registry.Items.BLUE_HEART);

        if (!FabricLoader.getInstance().isModLoaded("tconstruct")) {
            result.put(Registry.Items.WITHER_BONE, List.of(
                    Text.translatable("jei.bhc.drops_from", Text.translatable("entity.minecraft.wither_skeleton"), percent(ConfigHandler.general.boneDropRate.get())),
                    Text.translatable("jei.bhc.looting")));
        }
        return result;
    }

    private static void addHeart(Map<Item, List<Text>> result, String category, Item item) {
        if (BaubleyHeartCanisters.config == null) return;
        Map<String, Double> entries = BaubleyHeartCanisters.config.getHeartTypeEntries(category);
        if (entries == null || entries.isEmpty()) return;

        List<Text> lines = new ArrayList<>();
        entries.forEach((key, chance) -> lines.add(Text.translatable("jei.bhc.drops_from", sourceName(key), percent(chance))));
        lines.add(Text.translatable("jei.bhc.looting"));
        result.put(item, lines);
    }

    private static Text sourceName(String key) {
        return switch (key) {
            case "passive" -> Text.translatable("jei.bhc.source.passive");
            case "hostile" -> Text.translatable("jei.bhc.source.hostile");
            case "boss" -> Text.translatable("jei.bhc.source.boss");
            case "dragon" -> Text.translatable("entity.minecraft.ender_dragon");
            default -> {
                Identifier id = Identifier.tryParse(key);
                if (id != null && Registries.ENTITY_TYPE.containsId(id)) {
                    EntityType<?> type = Registries.ENTITY_TYPE.get(id);
                    yield type.getName();
                }
                yield Text.literal(key);
            }
        };
    }

    private static String percent(double chance) {
        double value = chance * 100;
        return (value == Math.rint(value) ? String.valueOf((long) value) : String.format(java.util.Locale.ROOT, "%.1f", value)) + "%";
    }
}
