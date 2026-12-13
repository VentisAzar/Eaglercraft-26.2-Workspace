package mezz.jei.common.gui.elements;

import mezz.jei.api.gui.drawable.IDrawable;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.joml.Matrix3x2fStack;

public class HighResolutionDrawable implements IDrawable {
   private final IDrawable drawable;
   private final int scale;

   public HighResolutionDrawable(IDrawable drawable, int scale) {
      this.drawable = drawable;
      this.scale = scale;
   }

   @Override
   public int getWidth() {
      int width = this.drawable.getWidth();
      return width / this.scale;
   }

   @Override
   public int getHeight() {
      int height = this.drawable.getHeight();
      return height / this.scale;
   }

   @Override
   public void draw(GuiGraphicsExtractor guiGraphics, int xOffset, int yOffset) {
      Matrix3x2fStack poseStack = guiGraphics.pose();
      poseStack.pushMatrix();
      poseStack.translate(xOffset, yOffset);
      poseStack.scale(1.0F / this.scale, 1.0F / this.scale);
      this.drawable.draw(guiGraphics);
      poseStack.popMatrix();
   }

   @Override
   public void draw(GuiGraphicsExtractor guiGraphics) {
      Matrix3x2fStack poseStack = guiGraphics.pose();
      poseStack.pushMatrix();
      poseStack.scale(1.0F / this.scale, 1.0F / this.scale);
      this.drawable.draw(guiGraphics);
      poseStack.popMatrix();
   }
}
