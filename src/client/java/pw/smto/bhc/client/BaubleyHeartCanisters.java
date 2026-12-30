package pw.smto.bhc.client;

import java.util.Locale;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.component.DataComponentTypes;
import pw.smto.bhc.client.screens.BladeOfVitalityScreen;
import pw.smto.bhc.client.screens.HeartAmuletScreen;
import pw.smto.bhc.client.screens.SoulHeartAmuletScreen;
import pw.smto.bhc.common.Registry;

@Environment(EnvType.CLIENT)
public class BaubleyHeartCanisters implements ClientModInitializer {
   public void onInitializeClient() {
      HandledScreens.register(Registry.ScreenHandlers.HEART_AMUlET_CONTAINER, HeartAmuletScreen::new);
      HandledScreens.register(Registry.ScreenHandlers.SOUL_HEART_AMUlET_CONTAINER, SoulHeartAmuletScreen::new);
      HandledScreens.register(Registry.ScreenHandlers.BLADE_OF_VITALITY_CONTAINER, BladeOfVitalityScreen::new);
      ModelPredicateProviderRegistry.register(Registry.Items.BLADE_OF_VITALITY, Identifier.of("bhc", "easter_egg"), (itemStack, clientWorld, livingEntity, i) -> {
         String hoverName = itemStack.getComponents().contains(DataComponentTypes.CUSTOM_NAME) ? itemStack.getName().getString().toLowerCase(Locale.ROOT) : "";
         float result = 0.0F;
         if (hoverName.contains("beautiful eyes")) {
            result = 0.1F;
         } else if (hoverName.contains("traverse")) {
            result = 0.2F;
         } else if (hoverName.contains("jamiscus")) {
            result = 0.3F;
         }

         return result;
      });
   }
}
