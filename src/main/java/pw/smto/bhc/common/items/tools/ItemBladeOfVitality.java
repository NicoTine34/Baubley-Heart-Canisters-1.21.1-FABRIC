package pw.smto.bhc.common.items.tools;

import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;
import pw.smto.bhc.common.util.BladeDurability;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.entity.Entity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterials;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.world.World;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
import net.minecraft.item.Item.Settings;
import net.minecraft.item.Item.TooltipContext;
import pw.smto.bhc.common.container.BladeOfVitalityContainer;
import pw.smto.bhc.common.util.HeartType;

public class ItemBladeOfVitality extends SwordItem implements ExtendedScreenHandlerFactory<ItemBladeOfVitality.BladeOfVitalityData> {
   public ItemBladeOfVitality() {
      super(ToolMaterials.NETHERITE, new Settings().attributeModifiers(createAttributeModifiers(7.0)));
   }

   public TypedActionResult<ItemStack> use(World level, PlayerEntity player, Hand hand) {
      if (hand != Hand.MAIN_HAND) {
         return TypedActionResult.fail(player.getStackInHand(hand));
      } else {
         if (!level.isClient() && player.isSneaking()) {
            player.openHandledScreen(this);
         }

         return super.use(level, player, hand);
      }
   }

   public boolean canRepair(ItemStack stack, ItemStack ingredient) {
      return false;
   }

   private static AttributeModifiersComponent createAttributeModifiers(double damage) {
      return AttributeModifiersComponent.builder()
         .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, new EntityAttributeModifier(BASE_ATTACK_DAMAGE_MODIFIER_ID, damage, Operation.ADD_VALUE), AttributeModifierSlot.MAINHAND)
         .add(EntityAttributes.GENERIC_ATTACK_SPEED, new EntityAttributeModifier(BASE_ATTACK_SPEED_MODIFIER_ID, -2.4, Operation.ADD_VALUE), AttributeModifierSlot.MAINHAND)
         .build()
         .withShowInTooltip(false);
   }

   public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
      if (selected && !world.isClient) {
         int heartTotal = IntStream.of(this.getHeartCount(stack)).sum();
         stack.set(DataComponentTypes.ATTRIBUTE_MODIFIERS, createAttributeModifiers(BladeDurability.damage(8, heartTotal)));
      }
   }

   public int[] getHeartCount(ItemStack stack) {
      if (stack.getComponents().contains(DataComponentTypes.CUSTOM_DATA)) {
         NbtCompound nbt = ((NbtComponent)Objects.requireNonNull((NbtComponent)stack.get(DataComponentTypes.CUSTOM_DATA))).copyNbt();
         if (nbt.contains("heart_amount")) {
            return nbt.getIntArray("heart_amount");
         }
      }

      return new int[HeartType.values().length];
   }

   public Text getDisplayName() {
      return Text.translatable("container.bhc.blade_of_vitality");
   }

   public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
      super.appendTooltip(stack, context, tooltip, type);
      tooltip.add(Text.translatable("tooltip.bhc.vitality_blade").setStyle(Style.EMPTY.withFormatting(Formatting.GOLD)));
      tooltip.add(Text.literal(" "));
      tooltip.add(Text.literal("When in Main Hand:").setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)));
      tooltip.add(Text.literal(" 8 Attack Damage").setStyle(Style.EMPTY.withFormatting(Formatting.DARK_GREEN)));
      tooltip.add(Text.literal(" 1.6 Attack Speed").setStyle(Style.EMPTY.withFormatting(Formatting.DARK_GREEN)));
      tooltip.add(
         Text.literal(" +" + BladeDurability.bonus(IntStream.of(this.getHeartCount(stack)).sum()) + " Attack Damage")
            .setStyle(Style.EMPTY.withFormatting(Formatting.BLUE))
      );
   }

   public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
      return new BladeOfVitalityContainer(syncId, playerInventory, player.getMainHandStack());
   }

   public ItemBladeOfVitality.BladeOfVitalityData getScreenOpeningData(ServerPlayerEntity player) {
      return new ItemBladeOfVitality.BladeOfVitalityData(player.getMainHandStack());
   }

   public boolean isEnchantable(ItemStack stack) {
      return true;
   }

   public record BladeOfVitalityData(ItemStack stack) {
      public static final PacketCodec<RegistryByteBuf, ItemBladeOfVitality.BladeOfVitalityData> PACKET_CODEC = PacketCodec.tuple(
         ItemStack.PACKET_CODEC, ItemBladeOfVitality.BladeOfVitalityData::stack, ItemBladeOfVitality.BladeOfVitalityData::new
      );
   }
}
