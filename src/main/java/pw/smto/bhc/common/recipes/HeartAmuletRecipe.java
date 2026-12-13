package pw.smto.bhc.common.recipes;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.ShapelessRecipe;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.collection.DefaultedList;
import pw.smto.bhc.common.Registry;
import pw.smto.bhc.common.container.SoulHeartAmuletContainer;
import pw.smto.bhc.common.util.InventoryUtil;

public class HeartAmuletRecipe extends ShapelessRecipe {
    private final ItemStack output;

    public HeartAmuletRecipe(String group, ItemStack result, DefaultedList<Ingredient> ingredients) {
        super(group, CraftingRecipeCategory.EQUIPMENT, result, ingredients);
        this.output = result;
    }

    @Override
    public ItemStack craft(CraftingRecipeInput input, RegistryWrapper.WrapperLookup lookup) {
        ItemStack oldAmulet = ItemStack.EMPTY;
        for (int i = 0; i < input.getSize(); i++) {
            if (input.getStackInSlot(i).getItem() == Registry.Items.HEART_AMULET) {
                oldAmulet = input.getStackInSlot(i);
                break;
            }
        }
        ItemStack stack = super.craft(input, lookup);
        SimpleInventory oldInv = InventoryUtil.createVirtualInventory(4, oldAmulet);
        SimpleInventory newInv = InventoryUtil.createVirtualInventory(5, stack);
        int[] hearts = new int[5];
        for (int i = 0; i < oldInv.size(); i++) {
            newInv.setStack(i, oldInv.getStack(i));
            hearts[i] = oldInv.getStack(i).getCount() * 2;
        }
        InventoryUtil.serializeInventory(newInv, stack);
        // Keep the health bonus without having to reopen the new amulet
        NbtCompound nbt = stack.get(DataComponentTypes.CUSTOM_DATA).copyNbt();
        nbt.putIntArray(SoulHeartAmuletContainer.HEART_AMOUNT, hearts);
        stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));
        return stack;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Registry.RecipeSerializers.AMULET_SHAPELESS;
    }

    public static class BHCSerializer implements RecipeSerializer<HeartAmuletRecipe> {
        private static final MapCodec<HeartAmuletRecipe> CODEC = RecordCodecBuilder.mapCodec(
                instance -> instance.group(
                                com.mojang.serialization.Codec.STRING.optionalFieldOf("group", "").forGetter(HeartAmuletRecipe::getGroup),
                                ItemStack.VALIDATED_CODEC.fieldOf("result").forGetter(recipe -> recipe.output),
                                Ingredient.DISALLOW_EMPTY_CODEC.listOf().fieldOf("ingredients")
                                        .flatXmap(
                                                list -> {
                                                    if (list.isEmpty() || list.size() > 9) {
                                                        return DataResult.error(() -> "Shapeless recipes need 1 to 9 ingredients");
                                                    }
                                                    DefaultedList<Ingredient> result = DefaultedList.of();
                                                    result.addAll(list);
                                                    return DataResult.success(result);
                                                },
                                                DataResult::success
                                        )
                                        .forGetter(HeartAmuletRecipe::getIngredients)
                        )
                        .apply(instance, HeartAmuletRecipe::new)
        );

        public static final PacketCodec<RegistryByteBuf, HeartAmuletRecipe> PACKET_CODEC = PacketCodec.ofStatic(
                BHCSerializer::write, BHCSerializer::read
        );

        private static HeartAmuletRecipe read(RegistryByteBuf buf) {
            String group = buf.readString();
            int size = buf.readVarInt();
            DefaultedList<Ingredient> ingredients = DefaultedList.ofSize(size, Ingredient.EMPTY);
            for (int i = 0; i < size; i++) {
                ingredients.set(i, Ingredient.PACKET_CODEC.decode(buf));
            }
            return new HeartAmuletRecipe(group, ItemStack.PACKET_CODEC.decode(buf), ingredients);
        }

        private static void write(RegistryByteBuf buf, HeartAmuletRecipe recipe) {
            buf.writeString(recipe.getGroup());
            buf.writeVarInt(recipe.getIngredients().size());
            for (Ingredient ingredient : recipe.getIngredients()) {
                Ingredient.PACKET_CODEC.encode(buf, ingredient);
            }
            ItemStack.PACKET_CODEC.encode(buf, recipe.output);
        }

        @Override
        public MapCodec<HeartAmuletRecipe> codec() {
            return CODEC;
        }

        @Override
        public PacketCodec<RegistryByteBuf, HeartAmuletRecipe> packetCodec() {
            return PACKET_CODEC;
        }
    }
}
