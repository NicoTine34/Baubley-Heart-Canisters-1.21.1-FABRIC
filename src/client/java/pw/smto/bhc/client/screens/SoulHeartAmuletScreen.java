package pw.smto.bhc.client.screens;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.render.GameRenderer;
import pw.smto.bhc.common.container.SoulHeartAmuletContainer;

@Environment(EnvType.CLIENT)
public class SoulHeartAmuletScreen extends HandledScreen<SoulHeartAmuletContainer> {
   private static final Identifier BACKGROUND_TEXTURE = Identifier.of("bhc", "textures/gui/soul_heart_amulet.png");

   public SoulHeartAmuletScreen(SoulHeartAmuletContainer container, PlayerInventory inventory, Text title) {
      super(container, inventory, title);
   }

   protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
      RenderSystem.setShader(GameRenderer::getPositionTexProgram);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.setShaderTexture(0, BACKGROUND_TEXTURE);
      context.drawTexture(BACKGROUND_TEXTURE, this.x, this.y, 0, 0, this.backgroundWidth, this.backgroundHeight);
   }

   public void render(DrawContext context, int mouseX, int mouseY, float delta) {
      super.render(context, mouseX, mouseY, delta);
      this.drawMouseoverTooltip(context, mouseX, mouseY);
   }
}
