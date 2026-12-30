package pw.smto.bhc.common.util;

import java.util.Objects;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.component.DataComponentTypes;
import pw.smto.bhc.common.Registry;

public class InventoryUtil {
   private static final String ITEMLIST = "bhc_itemlist";
   private static final NbtCompound PLACEHOLDER = getPlaceholder();

   private static NbtCompound getPlaceholder() {
      NbtCompound n = new NbtCompound();
      n.putInt("count", 0);
      n.putString("id", "minecraft:air");
      return n;
   }

   public static SimpleInventory createVirtualInventory(int slots, ItemStack stack) {
      SimpleInventory handler = new SimpleInventory(slots);
      NbtCompound nbt = stack.getComponents().contains(DataComponentTypes.CUSTOM_DATA)
         ? ((NbtComponent)stack.get(DataComponentTypes.CUSTOM_DATA)).copyNbt()
         : new NbtCompound();
      handler.clear();
      NbtList nbtList = nbt.getList("bhc_itemlist", 10);

      for (int i = 0; i < nbtList.size(); i++) {
         if (nbtList.getCompound(i).equals(PLACEHOLDER)) {
            handler.setStack(i, ItemStack.EMPTY);
         } else {
            try {
               handler.setStack(i, (ItemStack)ItemStack.fromNbt(DynamicRegistryManager.EMPTY, nbtList.getCompound(i)).get());
            } catch (Exception var7) {
            }
         }
      }

      return handler;
   }

   public static void serializeInventory(SimpleInventory itemHandler, ItemStack stack) {
      NbtCompound nbt = stack.getComponents().contains(DataComponentTypes.CUSTOM_DATA)
         ? ((NbtComponent)Objects.requireNonNull((NbtComponent)stack.get(DataComponentTypes.CUSTOM_DATA))).copyNbt()
         : new NbtCompound();
      NbtList nbtList = new NbtList();

      for (int i = 0; i < itemHandler.size(); i++) {
         if (itemHandler.getStack(i).isEmpty()) {
            nbtList.add(PLACEHOLDER);
         } else {
            nbtList.add(itemHandler.getStack(i).encode(DynamicRegistryManager.EMPTY));
         }
      }

      nbt.put("bhc_itemlist", nbtList);
      stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));
   }

   public static boolean hasAmulet(PlayerEntity player) {
      for (int i = 0; player.getInventory().size() > i; i++) {
         ItemStack stack = player.getInventory().getStack(i);
         if (stack.getItem() != Registry.Items.HEART_AMULET) {
         }
      }

      return true;
   }
}
