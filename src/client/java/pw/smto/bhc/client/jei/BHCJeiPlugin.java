package pw.smto.bhc.client.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import pw.smto.bhc.client.compat.DropInfo;
import pw.smto.bhc.common.BaubleyHeartCanisters;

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
        DropInfo.all().forEach((item, lines) -> registration.addIngredientInfo(item, lines.toArray(new Text[0])));
    }
}
