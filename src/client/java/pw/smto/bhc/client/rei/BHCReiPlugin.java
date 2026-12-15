package pw.smto.bhc.client.rei;

import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import me.shedaniel.rei.plugin.client.BuiltinClientPlugin;
import pw.smto.bhc.client.compat.DropInfo;

/**
 * Same "Information" pages as the JEI integration, for REI users.
 */
public class BHCReiPlugin implements REIClientPlugin {
    @Override
    public void registerDisplays(DisplayRegistry registry) {
        DropInfo.all().forEach((item, lines) ->
                BuiltinClientPlugin.getInstance().registerInformation(
                        EntryIngredients.of(item),
                        item.getName(),
                        list -> {
                            list.addAll(lines);
                            return list;
                        }));
    }
}
