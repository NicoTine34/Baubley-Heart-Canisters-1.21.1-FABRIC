package pw.smto.bhc.common.vigor;
import java.util.List;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.item.BowItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.world.World;
import net.minecraft.text.Text;
import net.minecraft.server.network.ServerPlayerEntity;
import pw.smto.bhc.common.Registry;
import pw.smto.bhc.common.container.BladeOfVitalityContainer;
import pw.smto.bhc.common.items.tools.ItemBladeOfVitality;

public class ItemVigorBow extends BowItem implements ExtendedScreenHandlerFactory<ItemBladeOfVitality.BladeOfVitalityData> {
    public ItemVigorBow(Item.Settings settings) { super(settings); }

    static int hearts(ItemStack stack) {
        int sum = 0;
        for (int i : ((ItemBladeOfVitality) Registry.Items.BLADE_OF_VITALITY).getHeartCount(stack)) sum += i;
        return sum;
    }

    /** Plus il y a de coeurs, plus l'arc se bande vite (comme dans la version d'origine). */
    public static int speed(ItemStack stack) { return Math.max(1, hearts(stack) / 2); }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        if (player.isSneaking() && hand == Hand.MAIN_HAND) {
            if (!world.isClient) player.openHandledScreen(this);
            return TypedActionResult.success(player.getStackInHand(hand));
        }
        return super.use(world, player, hand);
    }

    @Override
    public void onStoppedUsing(ItemStack stack, World world, LivingEntity user, int left) {
        int max = this.getMaxUseTime(stack, user);
        int used = (int) Math.min((long) (max - left) * speed(stack), max);
        super.onStoppedUsing(stack, world, user, max - used);
    }

    @Override
    protected ProjectileEntity createArrowEntity(World world, LivingEntity shooter, ItemStack weapon, ItemStack ammo, boolean critical) {
        ProjectileEntity projectile = super.createArrowEntity(world, shooter, weapon, ammo, critical);
        if (projectile instanceof PersistentProjectileEntity arrow)
            arrow.setDamage(arrow.getDamage() + hearts(weapon) * VigorConfig.damagePerHeart);
        return projectile;
    }

    @Override
    public void appendTooltip(ItemStack stack, Item.TooltipContext context, List<Text> lines, TooltipType type) {
        lines.add(Text.translatable("tooltip.bhc.vigor_bow").formatted(Formatting.GOLD));
        int hearts = hearts(stack);
        if (hearts > 0) lines.add(Text.translatable("tooltip.bhc.bonus", hearts * VigorConfig.damagePerHeart).formatted(Formatting.BLUE));
    }

    @Override
    public Text getDisplayName() { return Text.translatable("container.bhc.vigor_bow"); }

    @Override
    public ScreenHandler createMenu(int id, PlayerInventory inventory, PlayerEntity player) {
        return new BladeOfVitalityContainer(id, inventory, player.getMainHandStack());
    }

    @Override
    public ItemBladeOfVitality.BladeOfVitalityData getScreenOpeningData(ServerPlayerEntity player) {
        return new ItemBladeOfVitality.BladeOfVitalityData(player.getMainHandStack());
    }

    // Sans durabilité (incassable), la table d'enchantement refuserait l'arc
    @Override
    public boolean isEnchantable(ItemStack stack) { return true; }
}
