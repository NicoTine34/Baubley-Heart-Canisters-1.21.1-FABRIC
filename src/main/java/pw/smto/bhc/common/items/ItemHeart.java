package pw.smto.bhc.common.items;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.UseAction;
import net.minecraft.world.World;
import net.minecraft.item.Item.Settings;
import net.minecraft.component.type.FoodComponent.Builder;
import pw.smto.bhc.common.util.HeartType;

public class ItemHeart extends Item {
   protected final HeartType type;

   public ItemHeart(HeartType type) {
      super(new Settings().food(new Builder().saturationModifier(0.0F).alwaysEdible().nutrition(0).build()));
      this.type = type;
   }

   public UseAction getUseAction(ItemStack stack) {
      return UseAction.EAT;
   }

   public int getMaxUseTime(ItemStack stack, LivingEntity user) {
      return 30;
   }

   public ItemStack finishUsing(ItemStack stack, World worldIn, LivingEntity entityLiving) {
      if (!worldIn.isClient() && entityLiving instanceof PlayerEntity player) {
         player.heal(this.type.healAmount);
         if (!player.isCreative()) {
            stack.decrement(1);
         }
      }

      return stack;
   }
}
