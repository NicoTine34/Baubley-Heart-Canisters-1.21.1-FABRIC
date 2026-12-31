package pw.smto.bhc.common;

import io.wispforest.owo.registration.reflect.AutoRegistryContainer;
import io.wispforest.owo.registration.reflect.FieldRegistrationHandler;
import io.wispforest.owo.registration.reflect.ItemRegistryContainer;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.registry.Registries;
import net.minecraft.item.ItemGroup.Builder;
import pw.smto.bhc.common.container.BladeOfVitalityContainer;
import pw.smto.bhc.common.container.HeartAmuletContainer;
import pw.smto.bhc.common.container.SoulHeartAmuletContainer;
import pw.smto.bhc.common.items.BaseHeartCanister;
import pw.smto.bhc.common.items.BaseItem;
import pw.smto.bhc.common.items.ItemHeart;
import pw.smto.bhc.common.items.ItemHeartAmulet;
import pw.smto.bhc.common.items.ItemHeartPatch;
import pw.smto.bhc.common.items.ItemRelicApple;
import pw.smto.bhc.common.items.ItemSoulHeartAmulet;
import pw.smto.bhc.common.items.tools.ItemBladeOfVitality;
import pw.smto.bhc.common.recipes.HeartAmuletRecipe;
import pw.smto.bhc.common.util.HeartType;

public class Registry {
   private static final List<Item> ITEM_GROUP = new ArrayList<>();
   private static ItemStack ITEM_GROUP_ICON = net.minecraft.item.Items.GLASS.getDefaultStack();

   public static void registerAll() {
      FieldRegistrationHandler.register(Registry.Items.class, "bhc", false);
      FieldRegistrationHandler.register(Registry.ScreenHandlers.class, "bhc", false);
      FieldRegistrationHandler.register(Registry.RecipeSerializers.class, "bhc", false);
      Builder tabBuilder = FabricItemGroup.builder();
      tabBuilder.displayName(Text.translatable("itemGroup.bhcTab"));
      tabBuilder.icon(() -> ITEM_GROUP_ICON);
      tabBuilder.entries((displayContext, entries) -> ITEM_GROUP.forEach(entries::add));
      net.minecraft.registry.Registry.register(Registries.ITEM_GROUP, Identifier.of("bhc", "items"), tabBuilder.build());
   }

   @Retention(RetentionPolicy.RUNTIME)
   @Target({ElementType.FIELD})
   @interface HiddenFromItemGroup {
   }

   @Retention(RetentionPolicy.RUNTIME)
   @Target({ElementType.FIELD})
   @interface ItemGroupIcon {
   }

   public static class Items implements ItemRegistryContainer {
      public static final Item RED_HEART_CANISTER = new BaseHeartCanister(HeartType.RED);
      public static final Item YELLOW_HEART_CANISTER = new BaseHeartCanister(HeartType.YELLOW);
      public static final Item GREEN_HEART_CANISTER = new BaseHeartCanister(HeartType.GREEN);
      public static final Item BLUE_HEART_CANISTER = new BaseHeartCanister(HeartType.BLUE);
      public static final Item SOUL_HEART_CANISTER = new BaseHeartCanister(HeartType.SOUL);
      public static final Item RED_HEART_MELTED = new BaseItem();
      public static final Item YELLOW_HEART_MELTED = new BaseItem();
      public static final Item GREEN_HEART_MELTED = new BaseItem();
      public static final Item BLUE_HEART_MELTED = new BaseItem();
      public static final Item RED_HEART_PATCH = new ItemHeartPatch(2, 100, 20);
      public static final Item YELLOW_HEART_PATCH = new ItemHeartPatch(6, 200, 25);
      public static final Item GREEN_HEART_PATCH = new ItemHeartPatch(10, 400, 30);
      public static final Item BLUE_HEART_PATCH = new ItemHeartPatch(20, 600, 50);
      public static final Item RED_HEART = new ItemHeart(HeartType.RED);
      public static final Item YELLOW_HEART = new ItemHeart(HeartType.YELLOW);
      public static final Item GREEN_HEART = new ItemHeart(HeartType.GREEN);
      public static final Item BLUE_HEART = new ItemHeart(HeartType.BLUE);
      public static final Item CANISTER = new BaseItem();
      public static final Item BLADE_OF_VITALITY = new ItemBladeOfVitality();
      public static final Item WITHER_BONE = new BaseItem();
      public static final Item RELIC_APPLE = new ItemRelicApple();
      @Registry.ItemGroupIcon
      public static final Item HEART_AMULET = new ItemHeartAmulet();
      public static final Item SOUL_HEART_AMULET = new ItemSoulHeartAmulet();
      public static final Item SOUL_HEART_CRYSTAL = new BaseItem();

      public void postProcessField(String namespace, Item value, String identifier, Field field) {
         if (!field.isAnnotationPresent(Registry.HiddenFromItemGroup.class)) {
            Registry.ITEM_GROUP.add(value);
         }

         if (field.isAnnotationPresent(Registry.ItemGroupIcon.class)) {
            Registry.ITEM_GROUP_ICON = value.getDefaultStack();
         }
      }
   }

   public static class RecipeSerializers implements AutoRegistryContainer<RecipeSerializer<?>> {
      public static final RecipeSerializer<HeartAmuletRecipe> AMULET_SHAPELESS = new HeartAmuletRecipe.BHCSerializer();

      public net.minecraft.registry.Registry<RecipeSerializer<?>> getRegistry() {
         return Registries.RECIPE_SERIALIZER;
      }

      public Class<RecipeSerializer<?>> getTargetFieldType() {
         return (Class<RecipeSerializer<?>>) (Object) RecipeSerializer.class;
      }
   }

   public static class ScreenHandlers implements AutoRegistryContainer<ScreenHandlerType<?>> {
      public static final ScreenHandlerType<BladeOfVitalityContainer> BLADE_OF_VITALITY_CONTAINER = new ExtendedScreenHandlerType<BladeOfVitalityContainer, ItemBladeOfVitality.BladeOfVitalityData>(
         BladeOfVitalityContainer::new, ItemBladeOfVitality.BladeOfVitalityData.PACKET_CODEC
      );
      public static final ScreenHandlerType<HeartAmuletContainer> HEART_AMUlET_CONTAINER = new ExtendedScreenHandlerType<HeartAmuletContainer, ItemHeartAmulet.HeartAmuletData>(
         HeartAmuletContainer::new, ItemHeartAmulet.HeartAmuletData.PACKET_CODEC
      );
      public static final ScreenHandlerType<SoulHeartAmuletContainer> SOUL_HEART_AMUlET_CONTAINER = new ExtendedScreenHandlerType<SoulHeartAmuletContainer, ItemSoulHeartAmulet.SoulHeartAmuletData>(
         SoulHeartAmuletContainer::new, ItemSoulHeartAmulet.SoulHeartAmuletData.PACKET_CODEC
      );

      public net.minecraft.registry.Registry<ScreenHandlerType<?>> getRegistry() {
         return Registries.SCREEN_HANDLER;
      }

      public Class<ScreenHandlerType<?>> getTargetFieldType() {
         return (Class<ScreenHandlerType<?>>) (Object) ScreenHandlerType.class;
      }
   }
}