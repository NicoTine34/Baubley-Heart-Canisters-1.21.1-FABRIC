package pw.smto.bhc.common.items;

import net.minecraft.item.Item;
import net.minecraft.item.Item.Settings;
import net.minecraft.component.type.FoodComponent.Builder;

public class BaseItem extends Item {
   public BaseItem() {
      super(new Settings());
   }

   public BaseItem(int maxCount) {
      super(new Settings().maxCount(maxCount));
   }

   public BaseItem(int hunger, float saturation) {
      super(new Settings().food(new Builder().saturationModifier(saturation).alwaysEdible().nutrition(hunger).build()));
   }
}
