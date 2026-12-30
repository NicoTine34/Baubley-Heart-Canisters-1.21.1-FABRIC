package pw.smto.bhc.client.rei;

import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import me.shedaniel.rei.plugin.client.BuiltinClientPlugin;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import pw.smto.bhc.client.compat.DropInfo;

@Environment(EnvType.CLIENT)
public class BHCReiPlugin implements REIClientPlugin {
   public void registerDisplays(DisplayRegistry registry) {
      DropInfo.all().forEach((item, lines) -> BuiltinClientPlugin.getInstance().registerInformation(EntryIngredients.of(item), item.getName(), list -> {
         list.addAll(lines);
         return list;
      }));
   }
}
