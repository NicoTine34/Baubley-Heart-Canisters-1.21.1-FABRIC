package pw.smto.bhc.client.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.registration.IRecipeRegistration;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import pw.smto.bhc.client.compat.DropInfo;

@Environment(EnvType.CLIENT)
public class BHCJeiPlugin implements IModPlugin {
   public Identifier getPluginUid() {
      return Identifier.of("bhc", "jei_plugin");
   }

   public void registerRecipes(IRecipeRegistration registration) {
      DropInfo.all().forEach((item, lines) -> registration.addIngredientInfo(item, lines.toArray(new Text[0])));
   }
}
