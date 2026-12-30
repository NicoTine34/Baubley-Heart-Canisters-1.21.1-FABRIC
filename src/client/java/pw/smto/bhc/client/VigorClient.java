package pw.smto.bhc.client;

import pw.smto.bhc.common.vigor.ItemVigorBow;
import pw.smto.bhc.common.vigor.VigorContent;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.util.Identifier;
import net.minecraft.client.item.ModelPredicateProviderRegistry;

public class VigorClient implements ClientModInitializer {
    public void onInitializeClient() {
        ModelPredicateProviderRegistry.register(VigorContent.BOW, Identifier.of("minecraft", "pulling"),
                (stack, world, entity, seed) -> entity != null && entity.isUsingItem() && entity.getActiveItem() == stack ? 1.0f : 0.0f);
        ModelPredicateProviderRegistry.register(VigorContent.BOW, Identifier.of("minecraft", "pull"),
                (stack, world, entity, seed) -> entity == null || entity.getActiveItem() != stack ? 0.0f
                        : (VigorContent.BOW.getMaxUseTime(stack, entity) - entity.getItemUseTimeLeft()) * ItemVigorBow.speed(stack) / 20.0f);
    }
}
