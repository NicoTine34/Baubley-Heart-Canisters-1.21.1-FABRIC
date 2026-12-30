package pw.smto.bhc.common.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.Entity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.WitherSkeletonEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.world.World;
import net.minecraft.entity.mob.WardenEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry.Reference;
import pw.smto.bhc.common.BaubleyHeartCanisters;
import pw.smto.bhc.common.Registry;
import pw.smto.bhc.common.config.ConfigHandler;

public class DropHandler {
   public static void onEntityDrop(Entity entity, PlayerEntity player, World world) {
      if (!world.isClient && !(entity instanceof PlayerEntity)) {
         double dropRateModifier = 0.0;
         Reference<Enchantment> looting = world.getRegistryManager().getWrapperOrThrow(RegistryKeys.ENCHANTMENT).getOrThrow(Enchantments.LOOTING);
         dropRateModifier += 0.1 * EnchantmentHelper.getLevel(looting, player.getMainHandStack());
         if (!FabricLoader.getInstance().isModLoaded("tconstruct")
            && entity instanceof WitherSkeletonEntity
            && world.random.nextDouble() < (Double)ConfigHandler.general.boneDropRate.get() + dropRateModifier) {
            world.spawnEntity(
               new ItemEntity(world, entity.getX(), entity.getY(), entity.getZ(), new ItemStack(Registry.Items.WITHER_BONE, 1))
            );
         }

         if (entity instanceof WardenEntity && world.random.nextDouble() < (Double)ConfigHandler.general.echoShardDropRate.get() + dropRateModifier) {
            world.spawnEntity(
               new ItemEntity(world, entity.getX(), entity.getY(), entity.getZ(), new ItemStack(Items.ECHO_SHARD, 1))
            );
         }

         for (ItemStack stack : getEntityDrops(entity, dropRateModifier)) {
            world.spawnEntity(new ItemEntity(world, entity.getX(), entity.getY(), entity.getZ(), stack));
         }
      }
   }

   public static List<ItemStack> getEntityDrops(Entity entity, double dropRateModifier) {
      CobblemonDrops.reloadVanilla();
      if (CobblemonDrops.isPokemon(entity)) {
         return new ArrayList<>();
      } else {
         List<ItemStack> list = new ArrayList<>();
         handleEntry("red", entity, list, dropRateModifier);
         handleEntry("yellow", entity, list, dropRateModifier);
         handleEntry("green", entity, list, dropRateModifier);
         handleEntry("blue", entity, list, dropRateModifier);
         return list;
      }
   }

   public static void handleEntry(String category, Entity entity, List<ItemStack> items, double dropRateModifier) {
      for (Entry<String, Double> entry : BaubleyHeartCanisters.config.getHeartTypeEntries(category).entrySet()) {
         ItemStack stack = ItemStack.EMPTY;
         switch (category) {
            case "red":
               stack = new ItemStack(Registry.Items.RED_HEART);
               break;
            case "yellow":
               stack = new ItemStack(Registry.Items.YELLOW_HEART);
               break;
            case "green":
               stack = new ItemStack(Registry.Items.GREEN_HEART);
               break;
            case "blue":
               stack = new ItemStack(Registry.Items.BLUE_HEART);
         }

         if (entry.getKey().equals(Registries.ENTITY_TYPE.getId(entity.getType()).toString())) {
            addWithPercent(items, stack, entry.getValue() + dropRateModifier);
         } else {
            String var8 = entry.getKey();
            switch (var8) {
               case "passive":
                  if (!(entity instanceof HostileEntity) && !(entity instanceof PlayerEntity)) {
                     addWithPercent(items, stack, entry.getValue() + dropRateModifier);
                  }
                  break;
               case "hostile":
                  if (entity instanceof HostileEntity && (!isBoss(entity) || entity instanceof WardenEntity)) {
                     addWithPercent(items, stack, entry.getValue() + dropRateModifier);
                  }
                  break;
               case "boss":
                  if (isBoss(entity) && !(entity instanceof EnderDragonEntity)) {
                     addWithPercent(items, stack, entry.getValue() + dropRateModifier);
                  }
                  break;
               case "dragon":
                  if (entity instanceof EnderDragonEntity) {
                     addWithPercent(items, stack, entry.getValue() + dropRateModifier);
                  }
            }
         }
      }
   }

   public static void addWithPercent(List<ItemStack> list, ItemStack stack, double percentage) {
      if (ThreadLocalRandom.current().nextDouble() < percentage) {
         list.add(stack);
      }
   }

   private static boolean isBoss(Entity entity) {
      return entity == null ? false : entity instanceof WardenEntity || entity instanceof WitherEntity;
   }
}
