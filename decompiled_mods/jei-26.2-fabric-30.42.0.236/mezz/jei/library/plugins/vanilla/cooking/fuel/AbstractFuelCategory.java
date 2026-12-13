package mezz.jei.library.plugins.vanilla.cooking.fuel;

import java.text.NumberFormat;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.placement.VerticalAlignment;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.recipe.vanilla.IJeiFuelingRecipe;
import mezz.jei.common.gui.JeiGuiColors;
import mezz.jei.common.gui.textures.Textures;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;

public abstract class AbstractFuelCategory extends AbstractRecipeCategory<IJeiFuelingRecipe> {
   private final int burnDivisor;

   protected AbstractFuelCategory(Textures textures, IRecipeType<IJeiFuelingRecipe> recipeType, Component title, IDrawable icon, int burnDivisor) {
      super(recipeType, title, new AbstractFuelCategory.IconWithFlameOverlay(textures, icon), getMaxWidth(), 34);
      if (burnDivisor <= 0) {
         throw new IllegalArgumentException("burnDivisor must be greater than 0");
      }

      this.burnDivisor = burnDivisor;
   }

   private static int getMaxWidth() {
      Minecraft minecraft = Minecraft.getInstance();
      Font fontRenderer = minecraft.font;
      Component maxSmeltCountText = createSmeltCountText(2000000000);
      int maxStringWidth = fontRenderer.width(maxSmeltCountText.getString());
      int textPadding = 20;
      return 18 + textPadding + maxStringWidth;
   }

   public void setRecipe(IRecipeLayoutBuilder builder, IJeiFuelingRecipe recipe, IFocusGroup focuses) {
      builder.addInputSlot(1, 17).setStandardSlotBackground().addItemStacks(recipe.getInputs());
   }

   public void createRecipeExtras(IRecipeExtrasBuilder builder, IJeiFuelingRecipe recipe, IFocusGroup focuses) {
      int burnTime = recipe.getBurnTime() / this.burnDivisor;
      builder.addAnimatedRecipeFlameWidget(burnTime).setPosition(1, 0);
      Component smeltCountText = createSmeltCountText(recipe.getBurnTime());
      builder.addText(smeltCountText, this.getWidth() - 20, this.getHeight())
         .setPosition(20, 0)
         .setTextAlignment(HorizontalAlignment.CENTER)
         .setTextAlignment(VerticalAlignment.CENTER)
         .setColor(JeiGuiColors.getColor(JeiGuiColors.GuiColor.RECIPE_FUEL_SMELT_COUNT_TEXT));
   }

   public static Component createSmeltCountText(int burnTime) {
      if (burnTime == 200) {
         return Component.translatable("gui.jei.category.fuel.smeltCount.single");
      }

      NumberFormat numberInstance = NumberFormat.getNumberInstance();
      numberInstance.setMaximumFractionDigits(2);
      String smeltCount = numberInstance.format(burnTime / 200.0F);
      return Component.translatable("gui.jei.category.fuel.smeltCount", new Object[]{smeltCount});
   }

   public @Nullable Identifier getIdentifier(IJeiFuelingRecipe recipe) {
      return null;
   }

   private static class IconWithFlameOverlay implements IDrawable {
      private final IDrawable icon;
      private final IDrawable flameIcon;

      public IconWithFlameOverlay(Textures textures, IDrawable icon) {
         this.icon = icon;
         this.flameIcon = textures.getFlameIcon();
      }

      @Override
      public int getWidth() {
         return 16;
      }

      @Override
      public int getHeight() {
         return 16;
      }

      @Override
      public void draw(GuiGraphicsExtractor guiGraphics, int xOffset, int yOffset) {
         this.icon.draw(guiGraphics, xOffset, yOffset);
         Matrix3x2fStack poseStack = guiGraphics.pose();
         poseStack.pushMatrix();
         poseStack.translate(8 + xOffset, 8 + yOffset);
         poseStack.scale(0.5F, 0.5F);
         this.flameIcon.draw(guiGraphics);
         poseStack.popMatrix();
      }
   }
}
