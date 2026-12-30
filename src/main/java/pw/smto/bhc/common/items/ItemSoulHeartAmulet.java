package pw.smto.bhc.common.items;

import com.google.common.collect.Multimap;
import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.TrinketItem;
import java.util.List;
import java.util.Objects;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.world.World;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.util.Identifier;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
import net.minecraft.item.Item.Settings;
import net.minecraft.item.Item.TooltipContext;
import pw.smto.bhc.common.Registry;
import pw.smto.bhc.common.container.SoulHeartAmuletContainer;

public class ItemSoulHeartAmulet extends TrinketItem implements ExtendedScreenHandlerFactory<ItemSoulHeartAmulet.SoulHeartAmuletData> {
   public ItemSoulHeartAmulet() {
      super(new Settings().maxCount(1));
   }

   public TypedActionResult<ItemStack> use(World level, PlayerEntity player, Hand hand) {
      if (hand != Hand.MAIN_HAND) {
         return TypedActionResult.fail(player.getStackInHand(hand));
      } else if (!level.isClient() && !player.isSneaking()) {
         player.openHandledScreen(this);
         return TypedActionResult.pass(player.getStackInHand(hand));
      } else {
         return TypedActionResult.fail(player.getStackInHand(hand));
      }
   }

   public Multimap<RegistryEntry<EntityAttribute>, EntityAttributeModifier> getModifiers(ItemStack stack, SlotReference slot, LivingEntity entity, Identifier slotIdentifier) {
      Multimap<RegistryEntry<EntityAttribute>, EntityAttributeModifier> modifiers = super.getModifiers(stack, slot, entity, slotIdentifier);
      int extraHearts = 0;

      for (int i : this.getHeartCount(stack)) {
         extraHearts += i;
      }

      modifiers.put(
         EntityAttributes.GENERIC_MAX_HEALTH,
         new EntityAttributeModifier(Identifier.of("bhc", "extra_health/" + slotIdentifier.getPath()), extraHearts, Operation.ADD_VALUE)
      );
      return modifiers;
   }

   public int[] getHeartCount(ItemStack stack) {
      int[] array = new int[4];
      if (stack.getComponents().contains(DataComponentTypes.CUSTOM_DATA)) {
         NbtCompound nbt = ((NbtComponent)Objects.requireNonNull((NbtComponent)stack.get(DataComponentTypes.CUSTOM_DATA))).copyNbt();
         if (nbt.contains("heart_amount")) {
            int[] t = nbt.getIntArray("heart_amount");
            array[0] = t[0];
            array[1] = t[1];
            array[2] = t[2];
            array[3] = t[3];
         }
      }

      return array;
   }

   public Text getDisplayName() {
      return Text.translatable("container.bhc.soul_heart_amulet");
   }

   public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
      Hand hand = getHandForAmulet(player);
      return new SoulHeartAmuletContainer(syncId, playerInventory, hand != null ? player.getStackInHand(hand) : ItemStack.EMPTY);
   }

   public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
      super.appendTooltip(stack, context, tooltip, type);
      tooltip.add(Text.translatable("tooltip.bhc.heartamulet").setStyle(Style.EMPTY.withFormatting(Formatting.GOLD)));
   }

   public static Hand getHandForAmulet(PlayerEntity player) {
      if (player.getMainHandStack().getItem() == Registry.Items.SOUL_HEART_AMULET) {
         return Hand.MAIN_HAND;
      } else {
         return player.getOffHandStack().getItem() == Registry.Items.SOUL_HEART_AMULET ? Hand.OFF_HAND : null;
      }
   }

   public ItemSoulHeartAmulet.SoulHeartAmuletData getScreenOpeningData(ServerPlayerEntity player) {
      return new ItemSoulHeartAmulet.SoulHeartAmuletData(player.getMainHandStack());
   }

   public record SoulHeartAmuletData(ItemStack stack) {
      public static final PacketCodec<RegistryByteBuf, ItemSoulHeartAmulet.SoulHeartAmuletData> PACKET_CODEC = PacketCodec.tuple(
         ItemStack.PACKET_CODEC, ItemSoulHeartAmulet.SoulHeartAmuletData::stack, ItemSoulHeartAmulet.SoulHeartAmuletData::new
      );
   }
}
