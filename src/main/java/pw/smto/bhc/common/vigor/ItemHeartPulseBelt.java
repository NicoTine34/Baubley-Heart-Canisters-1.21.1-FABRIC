package pw.smto.bhc.common.vigor;
import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.TrinketItem;
import java.util.List;
import net.minecraft.util.Formatting;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.registry.entry.RegistryEntry;

public class ItemHeartPulseBelt extends TrinketItem {
    private final int level;
    public ItemHeartPulseBelt(Item.Settings settings, int level) { super(settings); this.level = level; }

    @Override
    public void onEquip(ItemStack stack, SlotReference slot, LivingEntity entity) {
        set(entity, EntityAttributes.GENERIC_MOVEMENT_SPEED, "heartpulse_speed", 0.12 * level, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        set(entity, EntityAttributes.GENERIC_STEP_HEIGHT, "heartpulse_step", 0.4, EntityAttributeModifier.Operation.ADD_VALUE);
        set(entity, EntityAttributes.GENERIC_JUMP_STRENGTH, "heartpulse_jump", 0.08 * level, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    @Override
    public void onUnequip(ItemStack stack, SlotReference slot, LivingEntity entity) {
        set(entity, EntityAttributes.GENERIC_MOVEMENT_SPEED, "heartpulse_speed", 0, null);
        set(entity, EntityAttributes.GENERIC_STEP_HEIGHT, "heartpulse_step", 0, null);
        set(entity, EntityAttributes.GENERIC_JUMP_STRENGTH, "heartpulse_jump", 0, null);
    }

    private static void set(LivingEntity entity, RegistryEntry<EntityAttribute> attribute, String name, double value, EntityAttributeModifier.Operation operation) {
        EntityAttributeInstance instance = entity.getAttributeInstance(attribute);
        if (instance == null) return;
        Identifier id = Identifier.of("bhc", name);
        instance.removeModifier(id);
        if (operation != null) instance.addPersistentModifier(new EntityAttributeModifier(id, value, operation));
    }

    @Override
    public void appendTooltip(ItemStack stack, Item.TooltipContext context, List<Text> lines, TooltipType type) {
        lines.add(Text.translatable("tooltip.bhc.heartpulse_belt").formatted(Formatting.GRAY));
    }
}
