package pw.smto.bhc.common.vigor;
import java.util.List;
import net.fabricmc.api.ModInitializer;
import net.minecraft.item.Item;
import net.minecraft.util.Identifier;
import net.minecraft.registry.Registries;
import pw.smto.bhc.common.BaubleyHeartCanisters;
import pw.smto.bhc.common.Registry;

public class VigorContent implements ModInitializer {
    public static Item BOW;

    public void onInitialize() {
        VigorConfig.load();
        Item.Settings settings = new Item.Settings();
        if (VigorConfig.durability > 0) settings.maxDamage(VigorConfig.durability);
        else settings.maxCount(1);
        BOW = register("vigor_bow", new ItemVigorBow(settings));
        String[] colors = {"red", "yellow", "green", "blue"};
        for (int i = 0; i < colors.length; i++)
            register(colors[i] + "_heartpulse_belt", new ItemHeartPulseBelt(new Item.Settings().maxCount(1), i + 1));
    }

    @SuppressWarnings("unchecked")
    private static Item register(String name, Item item) {
        net.minecraft.registry.Registry.register(Registries.ITEM, Identifier.of("bhc", name), item);
        try {
            java.lang.reflect.Field field = Registry.class.getDeclaredField("ITEM_GROUP");
            field.setAccessible(true);
            ((List<Item>) field.get(null)).add(item);
        } catch (Exception e) {
            BaubleyHeartCanisters.LOGGER.warn("Cannot add item to the BHC tab", e);
        }
        return item;
    }
}
