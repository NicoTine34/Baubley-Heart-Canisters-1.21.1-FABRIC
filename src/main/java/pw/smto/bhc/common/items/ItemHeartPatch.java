package pw.smto.bhc.common.items;

import java.util.List;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.util.TypedActionResult;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.world.World;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.sound.SoundCategory;
import net.minecraft.item.Item.Settings;
import net.minecraft.item.Item.TooltipContext;

public class ItemHeartPatch extends Item {
   protected final int amount;
   protected final int cooldown;
   protected final int durability;

   public ItemHeartPatch(int healAmount, int cooldown, int durability) {
      super(new Settings().maxDamage(durability));
      this.amount = healAmount;
      this.cooldown = cooldown;
      this.durability = durability;
   }

   public TypedActionResult<ItemStack> use(World worldIn, PlayerEntity playerIn, Hand handIn) {
      if (!worldIn.isClient()) {
         ItemStack stack = playerIn.getStackInHand(handIn);
         worldIn.playSound(
            (PlayerEntity)null,
            playerIn.getX(),
            playerIn.getY(),
            playerIn.getZ(),
            (SoundEvent)SoundEvents.ITEM_ARMOR_EQUIP_LEATHER.value(),
            SoundCategory.NEUTRAL,
            0.5F,
            0.4F / (worldIn.getRandom().nextFloat() * 0.4F + 0.8F)
         );
         playerIn.heal(this.amount);
         if (!playerIn.isCreative()) {
            playerIn.getItemCooldownManager().set(stack.getItem(), this.cooldown);
            stack.damage(1, playerIn, LivingEntity.getSlotForHand(handIn));
         }

         return new TypedActionResult(ActionResult.SUCCESS, playerIn.getStackInHand(handIn));
      } else {
         return new TypedActionResult(ActionResult.FAIL, playerIn.getStackInHand(handIn));
      }
   }

   public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
      super.appendTooltip(stack, context, tooltip, type);
      tooltip.add(
         Text.translatable("tooltip.bhc.patch_amount")
            .append(Text.literal(this.amount + ""))
            .setStyle(Style.EMPTY.withFormatting(Formatting.RED))
      );
      tooltip.add(
         Text.translatable("tooltip.bhc.patch_durability")
            .append(
               Text.literal(this.durability - stack.getDamage() + "").setStyle(Style.EMPTY.withFormatting(Formatting.BLUE))
            )
      );
   }
}
