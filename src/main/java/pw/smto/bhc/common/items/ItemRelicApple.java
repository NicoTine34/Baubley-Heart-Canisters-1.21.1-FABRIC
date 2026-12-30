package pw.smto.bhc.common.items;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ItemRelicApple extends BaseItem {
   public ItemRelicApple() {
      super(20, 0.8F);
   }

   public ItemStack finishUsing(ItemStack stack, World worldIn, LivingEntity entityLiving) {
      if (!worldIn.isClient() && entityLiving instanceof PlayerEntity player) {
         ItemStack result = super.finishUsing(stack, worldIn, entityLiving);
         player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 1200, 1));
         player.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 1200, 1));
         player.addStatusEffect(new StatusEffectInstance(StatusEffects.HASTE, 1200, 1));
         player.heal(20.0F);
         return result;
      } else {
         return super.finishUsing(stack, worldIn, entityLiving);
      }
   }
}
