package pw.smto.bhc.client.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.registration.IRecipeRegistration;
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
import java.util.List;
import java.util.Map;

/**
 * Adds an "Information" page in JEI to the hearts and the wither bone,
 * listing which mobs drop them and with which chance (read from the config).
 */
public class BHCJeiPlugin implements IModPlugin {
    @Override
    public Identifier getPluginUid() {
        return Identifier.of(BaubleyHeartCanisters.MOD_ID, "jei_plugin");
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        addHeart(registration, "red", Registry.Items.RED_HEART);
        addHeart(registration, "yellow", Registry.Items.YELLOW_HEART);
        addHeart(registration, "green", Registry.Items.GREEN_HEART);
        addHeart(registration, "blue", Registry.Items.BLUE_HEART);

        if (!FabricLoader.getInstance().isModLoaded("tconstruct")) {
            registration.addIngredientInfo(Registry.Items.WITHER_BONE,
                    Text.translatable("jei.bhc.drops_from", Text.translatable("entity.minecraft.wither_skeleton"), percent(ConfigHandler.general.boneDropRate.get())),
                    Text.translatable("jei.bhc.looting"));
        }
    }

    private static void addHeart(IRecipeRegistration registration, String category, Item item) {
        if (BaubleyHeartCanisters.config == null) return;
        Map<String, Double> entries = BaubleyHeartCanisters.config.getHeartTypeEntries(category);
        if (entries == null || entries.isEmpty()) return;

        List<Text> lines = new ArrayList<>();
        entries.forEach((key, chance) -> lines.add(Text.translatable("jei.bhc.drops_from", sourceName(key), percent(chance))));
        lines.add(Text.translatable("jei.bhc.looting"));
        registration.addIngredientInfo(item, lines.toArray(new Text[0]));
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
