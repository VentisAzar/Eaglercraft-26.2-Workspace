package mezz.jei.api.ingredients;

import java.util.List;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.ingredients.rendering.BatchRenderElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;

public interface IIngredientRenderer<T> {
   void render(GuiGraphicsExtractor var1, T var2);

   default void render(GuiGraphicsExtractor guiGraphics, T ingredient, int posX, int posY) {
      Matrix3x2fStack poseStack = guiGraphics.pose();
      poseStack.pushMatrix();

      try {
         poseStack.translate(posX, posY);
         this.render(guiGraphics, ingredient);
      } finally {
         poseStack.popMatrix();
      }
   }

   default void renderBatch(GuiGraphicsExtractor guiGraphics, List<BatchRenderElement<T>> elements) {
      for (BatchRenderElement<T> element : elements) {
         this.render(guiGraphics, element.ingredient(), element.x(), element.y());
      }
   }

   @Deprecated(since = "30.26.0", forRemoval = true)
   List<Component> getTooltip(T var1, TooltipFlag var2);

   default List<Component> getTooltip(T ingredient, TooltipContext tooltipContext, @Nullable Player player, TooltipFlag tooltipFlag) {
      return this.getTooltip(ingredient, tooltipFlag);
   }

   @Deprecated(since = "30.26.0", forRemoval = true)
   default void getTooltip(ITooltipBuilder tooltip, T ingredient, TooltipFlag tooltipFlag) {
      List<Component> components = this.getTooltip(ingredient, tooltipFlag);
      tooltip.addAll(components);
   }

   default void getTooltip(ITooltipBuilder tooltip, T ingredient, TooltipContext tooltipContext, @Nullable Player player, TooltipFlag tooltipFlag) {
      List<Component> components = this.getTooltip(ingredient, tooltipContext, player, tooltipFlag);
      tooltip.addAll(components);
   }

   default Font getFontRenderer(Minecraft minecraft, T ingredient) {
      return minecraft.font;
   }

   default int getWidth() {
      return 16;
   }

   default int getHeight() {
      return 16;
   }
}
