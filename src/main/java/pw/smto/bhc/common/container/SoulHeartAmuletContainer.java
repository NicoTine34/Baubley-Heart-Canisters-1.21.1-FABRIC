package pw.smto.bhc.common.container;

import java.util.Objects;
import net.minecraft.inventory.Inventory;
import net.minecraft.util.Hand;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.component.DataComponentTypes;
import pw.smto.bhc.common.Registry;
import pw.smto.bhc.common.config.ConfigHandler;
import pw.smto.bhc.common.items.BaseHeartCanister;
import pw.smto.bhc.common.items.ItemSoulHeartAmulet;
import pw.smto.bhc.common.util.InventoryUtil;

public class SoulHeartAmuletContainer extends ScreenHandler {
   public static final String HEART_AMOUNT = "heart_amount";
   public SimpleInventory itemStackHandler;

   public SoulHeartAmuletContainer(int windowId, Inventory playerInventory, ItemStack stack) {
      super(Registry.ScreenHandlers.SOUL_HEART_AMUlET_CONTAINER, windowId);
      this.itemStackHandler = InventoryUtil.createVirtualInventory(5, stack);
      this.addSlot(new SoulHeartAmuletContainer.SlotPendant(this.itemStackHandler, 0, 80, 7));
      this.addSlot(new SoulHeartAmuletContainer.SlotPendant(this.itemStackHandler, 1, 53, 33));
      this.addSlot(new SoulHeartAmuletContainer.SlotPendant(this.itemStackHandler, 2, 107, 33));
      this.addSlot(new SoulHeartAmuletContainer.SlotPendant(this.itemStackHandler, 3, 80, 59));
      this.addSlot(new SoulHeartAmuletContainer.SlotPendant(this.itemStackHandler, 4, 80, 33));

      for (int row = 0; row < 9; row++) {
         int x = 8 + row * 18;
         int y = 142;
         if (row == this.getSlotFor(playerInventory, stack)) {
            this.addSlot(new SoulHeartAmuletContainer.LockedSlot(playerInventory, row, x, y));
         } else {
            this.addSlot(new Slot(playerInventory, row, x, y));
         }
      }

      for (int rowx = 1; rowx < 4; rowx++) {
         for (int col = 0; col < 9; col++) {
            int x = 8 + col * 18;
            int y = rowx * 18 + 66;
            this.addSlot(new Slot(playerInventory, col + rowx * 9, x, y));
         }
      }
   }

   public SoulHeartAmuletContainer(int windowId, Inventory playerInventory, ItemSoulHeartAmulet.SoulHeartAmuletData b) {
      super(Registry.ScreenHandlers.SOUL_HEART_AMUlET_CONTAINER, windowId);
      ItemStack stack = b.stack();
      this.itemStackHandler = InventoryUtil.createVirtualInventory(5, stack);
      this.addSlot(new SoulHeartAmuletContainer.SlotPendant(this.itemStackHandler, 0, 80, 7));
      this.addSlot(new SoulHeartAmuletContainer.SlotPendant(this.itemStackHandler, 1, 53, 33));
      this.addSlot(new SoulHeartAmuletContainer.SlotPendant(this.itemStackHandler, 2, 107, 33));
      this.addSlot(new SoulHeartAmuletContainer.SlotPendant(this.itemStackHandler, 3, 80, 59));
      this.addSlot(new SoulHeartAmuletContainer.SlotPendant(this.itemStackHandler, 4, 80, 33));

      for (int row = 0; row < 9; row++) {
         int x = 8 + row * 18;
         int y = 142;
         if (row == this.getSlotFor(playerInventory, stack)) {
            this.addSlot(new SoulHeartAmuletContainer.LockedSlot(playerInventory, row, x, y));
         } else {
            this.addSlot(new Slot(playerInventory, row, x, y));
         }
      }

      for (int rowx = 1; rowx < 4; rowx++) {
         for (int col = 0; col < 9; col++) {
            int x = 8 + col * 18;
            int y = rowx * 18 + 66;
            this.addSlot(new Slot(playerInventory, col + rowx * 9, x, y));
         }
      }
   }

   public void onClosed(PlayerEntity playerIn) {
      Hand hand = ItemSoulHeartAmulet.getHandForAmulet(playerIn);
      if (hand != null) {
         InventoryUtil.serializeInventory(this.itemStackHandler, playerIn.getStackInHand(hand));
         NbtCompound nbt = ((NbtComponent)Objects.requireNonNull((NbtComponent)playerIn.getStackInHand(hand).get(DataComponentTypes.CUSTOM_DATA))).copyNbt();
         int[] hearts = new int[this.itemStackHandler.size()];

         for (int i = 0; i < hearts.length; i++) {
            ItemStack stack = this.itemStackHandler.getStack(i);
            if (!stack.isEmpty()) {
               hearts[i] = stack.getCount() * 2;
            }
         }

         nbt.putIntArray("heart_amount", hearts);
         playerIn.getStackInHand(hand).set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));
         super.onClosed(playerIn);
      }
   }

   public boolean canUse(PlayerEntity player) {
      return true;
   }

   public ItemStack quickMove(PlayerEntity playerIn, int index) {
      ItemStack stack = ItemStack.EMPTY;
      Slot slot = (Slot)this.slots.get(index);
      if (slot != null && slot.hasStack()) {
         ItemStack slotStack = slot.getStack();
         stack = slotStack.copy();
         if (index < this.itemStackHandler.size()) {
            if (!this.insertItem(slotStack, this.itemStackHandler.size(), this.slots.size(), true)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.insertItem(slotStack, 0, this.itemStackHandler.size(), false)) {
            return ItemStack.EMPTY;
         }

         if (slotStack.isEmpty()) {
            slot.setStack(ItemStack.EMPTY);
         } else {
            slot.markDirty();
         }
      }

      return stack;
   }

   public int getSlotFor(Inventory inventory, ItemStack stack) {
      for (int i = 0; i < inventory.size(); i++) {
         if (!inventory.getStack(i).isEmpty() && this.stackEqualExact(stack, inventory.getStack(i))) {
            return i;
         }
      }

      return -1;
   }

   private boolean stackEqualExact(ItemStack stack1, ItemStack stack2) {
      return stack1.getItem() == stack2.getItem() && ItemStack.areEqual(stack1, stack2);
   }

   private static class LockedSlot extends Slot {
      public LockedSlot(Inventory inventoryIn, int index, int xPosition, int yPosition) {
         super(inventoryIn, index, xPosition, yPosition);
      }

      public boolean canInsert(ItemStack stack) {
         return false;
      }

      public boolean canTakeItems(PlayerEntity playerIn) {
         return false;
      }
   }

   private static class SlotPendant extends Slot {
      public SlotPendant(Inventory inv, int index, int xPosition, int yPosition) {
         super(inv, index, xPosition, yPosition);
      }

      public boolean canInsert(ItemStack stack) {
         return super.canInsert(stack)
            && stack.getItem() instanceof BaseHeartCanister
            && ((BaseHeartCanister)stack.getItem()).type.ordinal() == this.getIndex();
      }

      public int getMaxItemCount() {
         return (Integer)ConfigHandler.general.heartStackSize.get();
      }
   }
}
