package mezz.jei.common.gui.elements;

import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.placement.IPlaceable;
import mezz.jei.api.gui.placement.VerticalAlignment;
import mezz.jei.common.util.ImmutableRect2i;
import mezz.jei.common.util.PlaceableUtil;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class OffsetDrawable implements IDrawable, IPlaceable<OffsetDrawable> {
   private final IDrawable drawable;
   private int xOffset;
   private int yOffset;

   public static IDrawable create(IDrawable drawable, int xOffset, int yOffset) {
      return xOffset == 0 && yOffset == 0 ? drawable : new OffsetDrawable(drawable, xOffset, yOffset);
   }

   public OffsetDrawable(IDrawable drawable, int xOffset, int yOffset) {
      this.drawable = drawable;
      this.xOffset = xOffset;
      this.yOffset = yOffset;
   }

   @Override
   public int getWidth() {
      return this.drawable.getWidth();
   }

   @Override
   public int getHeight() {
      return this.drawable.getHeight();
   }

   @Override
   public void draw(GuiGraphicsExtractor guiGraphics, int xOffset, int yOffset) {
      this.drawable.draw(guiGraphics, this.xOffset + xOffset, this.yOffset + yOffset);
   }

   @Override
   public void draw(GuiGraphicsExtractor guiGraphics) {
      this.drawable.draw(guiGraphics, this.xOffset, this.yOffset);
   }

   public OffsetDrawable setPosition(int xPos, int yPos) {
      this.xOffset = xPos;
      this.yOffset = yPos;
      return this;
   }

   public OffsetDrawable setPosition(
      int areaX, int areaY, int areaWidth, int areaHeight, HorizontalAlignment horizontalAlignment, VerticalAlignment verticalAlignment
   ) {
      return PlaceableUtil.setPosition(this, areaX, areaY, areaWidth, areaHeight, horizontalAlignment, verticalAlignment);
   }

   public ImmutableRect2i getArea() {
      return new ImmutableRect2i(this.xOffset, this.yOffset, this.getWidth(), this.getHeight());
   }
}
