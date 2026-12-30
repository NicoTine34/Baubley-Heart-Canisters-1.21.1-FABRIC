package pw.smto.bhc.client.compat;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.registry.Registries;
import pw.smto.bhc.common.BaubleyHeartCanisters;
import pw.smto.bhc.common.Registry;
import pw.smto.bhc.common.config.ConfigHandler;

@Environment(EnvType.CLIENT)
public class DropInfo {
   public static Map<Item, List<Text>> all() {
      Map<Item, List<Text>> result = new LinkedHashMap<>();
      addHeart(result, "red", Registry.Items.RED_HEART);
      addHeart(result, "yellow", Registry.Items.YELLOW_HEART);
      addHeart(result, "green", Registry.Items.GREEN_HEART);
      addHeart(result, "blue", Registry.Items.BLUE_HEART);
      if (!FabricLoader.getInstance().isModLoaded("tconstruct")) {
         result.put(
            Registry.Items.WITHER_BONE,
            List.of(
               Text.translatable(
                  "jei.bhc.drops_from",
                  new Object[]{Text.translatable("entity.minecraft.wither_skeleton"), percent((Double)ConfigHandler.general.boneDropRate.get())}
               ),
               Text.translatable("jei.bhc.looting")
            )
         );
      }

      return result;
   }

   private static void addHeart(Map<Item, List<Text>> result, String category, Item item) {
      if (BaubleyHeartCanisters.config != null) {
         Map<String, Double> entries = BaubleyHeartCanisters.config.getHeartTypeEntries(category);
         if (entries != null && !entries.isEmpty()) {
            List<Text> lines = new ArrayList<>();
            entries.forEach((key, chance) -> lines.add(Text.translatable("jei.bhc.drops_from", new Object[]{sourceName(key), percent(chance)})));
            lines.add(Text.translatable("jei.bhc.looting"));
            result.put(item, lines);
         }
      }
   }

   private static Text sourceName(String key) {
      return (Text)(switch (key) {
         case "passive" -> Text.translatable("jei.bhc.source.passive");
         case "hostile" -> Text.translatable("jei.bhc.source.hostile");
         case "boss" -> Text.translatable("jei.bhc.source.boss");
         case "dragon" -> Text.translatable("entity.minecraft.ender_dragon");
         default -> {
            Identifier id = Identifier.tryParse(key);
            if (id != null && Registries.ENTITY_TYPE.containsId(id)) {
               EntityType<?> type = (EntityType<?>)Registries.ENTITY_TYPE.get(id);
               yield type.getName();
            } else {
               yield Text.literal(key);
            }
         }
      });
   }

   private static String percent(double chance) {
      double value = chance * 100.0;
      return (value == Math.rint(value) ? String.valueOf((long)value) : String.format(Locale.ROOT, "%.1f", value)) + "%";
   }
}
