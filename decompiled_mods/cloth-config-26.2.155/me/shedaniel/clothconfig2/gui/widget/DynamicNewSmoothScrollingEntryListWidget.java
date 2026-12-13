package me.shedaniel.clothconfig2.gui.widget;

import me.shedaniel.clothconfig2.ClothConfigInitializer;
import me.shedaniel.clothconfig2.api.ScrollingContainer;
import me.shedaniel.math.Color;
import me.shedaniel.math.Rectangle;
import me.shedaniel.math.impl.PointHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

@Deprecated
public abstract class DynamicNewSmoothScrollingEntryListWidget<E extends DynamicEntryListWidget.Entry<E>> extends DynamicEntryListWidget<E> {
   protected double target;
   protected boolean smoothScrolling = true;
   protected long start;
   protected long duration;

   public DynamicNewSmoothScrollingEntryListWidget(Minecraft client, int width, int height, int top, int bottom, Identifier backgroundLocation) {
      super(client, width, height, top, bottom, backgroundLocation);
   }

   public boolean isSmoothScrolling() {
      return this.smoothScrolling;
   }

   public void setSmoothScrolling(boolean smoothScrolling) {
      this.smoothScrolling = smoothScrolling;
   }

   @Override
   public void capYPosition(double double_1) {
      if (!this.smoothScrolling) {
         this.scroll = Mth.clamp(double_1, 0.0, this.getMaxScroll());
      } else {
         this.scroll = ScrollingContainer.clampExtension(double_1, this.getMaxScroll());
         this.target = ScrollingContainer.clampExtension(double_1, this.getMaxScroll());
      }
   }

   @Override
   public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
      if (!this.smoothScrolling) {
         return super.mouseDragged(event, deltaX, deltaY);
      }

      if (this.getFocused() != null && this.isDragging() && event.buttonInfo().button() == 0 && this.getFocused().mouseDragged(event, deltaX, deltaY)) {
         return true;
      }

      if (event.button() == 0 && this.scrolling) {
         if (event.y() < this.top) {
            this.capYPosition(0.0);
         } else if (event.y() > this.bottom) {
            this.capYPosition(this.getMaxScroll());
         } else {
            double double_5 = Math.max(1, this.getMaxScroll());
            int int_2 = this.bottom - this.top;
            int int_3 = Mth.clamp((int)((float)(int_2 * int_2) / this.getMaxScrollPosition()), 32, int_2 - 8);
            double double_6 = Math.max(1.0, double_5 / (int_2 - int_3));
            this.capYPosition(Mth.clamp(this.getScroll() + deltaY * double_6, 0.0, this.getMaxScroll()));
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double amountX, double amountY) {
      for (E entry : this.visibleChildren()) {
         if (entry.mouseScrolled(mouseX, mouseY, amountX, amountY)) {
            return true;
         }
      }

      if (amountY == 0.0) {
         return false;
      } else if (!this.smoothScrolling && amountY != 0.0) {
         this.scroll += 16.0 * -amountY;
         this.scroll = Mth.clamp(amountY, 0.0, this.getMaxScroll());
         return true;
      } else {
         this.offset(ClothConfigInitializer.getScrollStep() * -amountY, true);
         return true;
      }
   }

   public void offset(double value, boolean animated) {
      this.scrollTo(this.target + value, animated);
   }

   public void scrollTo(double value, boolean animated) {
      this.scrollTo(value, animated, ClothConfigInitializer.getScrollDuration());
   }

   public void scrollTo(double value, boolean animated, long duration) {
      this.target = ScrollingContainer.clampExtension(value, this.getMaxScroll());
      if (animated) {
         this.start = System.currentTimeMillis();
         this.duration = duration;
      } else {
         this.scroll = this.target;
      }
   }

   @Override
   public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
      double[] target = new double[]{this.target};
      this.scroll = ScrollingContainer.handleScrollingPosition(target, this.scroll, this.getMaxScroll(), delta, this.start, this.duration);
      this.target = target[0];
      super.extractRenderState(graphics, mouseX, mouseY, delta);
   }

   @Override
   protected void renderScrollBar(GuiGraphicsExtractor graphics, int maxScroll, int scrollbarPositionMinX, int scrollbarPositionMaxX) {
      if (!this.smoothScrolling) {
         super.renderScrollBar(graphics, maxScroll, scrollbarPositionMinX, scrollbarPositionMaxX);
      } else if (maxScroll > 0) {
         int height = (this.bottom - this.top) * (this.bottom - this.top) / this.getMaxScrollPosition();
         height = Mth.clamp(height, 32, this.bottom - this.top - 8);
         height = (int)(
            height
               - Math.min(
                  this.scroll < 0.0 ? (int)(-this.scroll) : (this.scroll > this.getMaxScroll() ? (int)this.scroll - this.getMaxScroll() : 0), height * 0.95
               )
         );
         height = Math.max(10, height);
         int minY = Math.min(Math.max((int)this.getScroll() * (this.bottom - this.top - height) / maxScroll + this.top, this.top), this.bottom - height);
         int bottomc = new Rectangle(scrollbarPositionMinX, minY, scrollbarPositionMaxX - scrollbarPositionMinX, height).contains(PointHelper.ofMouse())
            ? 168
            : 128;
         int topc = new Rectangle(scrollbarPositionMinX, minY, scrollbarPositionMaxX - scrollbarPositionMinX, height).contains(PointHelper.ofMouse())
            ? 222
            : 172;
         graphics.fill(scrollbarPositionMinX, this.top, scrollbarPositionMaxX, this.bottom, -16777216);
         graphics.fill(scrollbarPositionMinX, minY, scrollbarPositionMaxX, minY + height, Color.ofRGBA(bottomc, bottomc, bottomc, 255).getColor());
         graphics.fill(scrollbarPositionMinX, minY, scrollbarPositionMaxX - 1, minY + height - 1, Color.ofRGBA(topc, topc, topc, 255).getColor());
      }
   }

   public static class Interpolation {
      public static double expoEase(double start, double end, double amount) {
         return start + (end - start) * ClothConfigInitializer.getEasingMethod().apply(amount);
      }
   }

   public static class Precision {
      public static final float FLOAT_EPSILON = 0.001F;
      public static final double DOUBLE_EPSILON = 1.0E-7;

      public static boolean almostEquals(float value1, float value2, float acceptableDifference) {
         return Math.abs(value1 - value2) <= acceptableDifference;
      }

      public static boolean almostEquals(double value1, double value2, double acceptableDifference) {
         return Math.abs(value1 - value2) <= acceptableDifference;
      }
   }
}
