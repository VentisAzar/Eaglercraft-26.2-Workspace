package me.shedaniel.clothconfig2.api.scroll;

import me.shedaniel.clothconfig2.ClothConfigInitializer;
import me.shedaniel.clothconfig2.api.animator.NumberAnimator;
import me.shedaniel.clothconfig2.api.animator.ValueAnimator;
import me.shedaniel.math.Rectangle;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

public abstract class ScrollingContainer {
   public static final Identifier SCROLLER_SPRITE = Identifier.withDefaultNamespace("widget/scroller");
   public static final Identifier SCROLLER_BACKGROUND_SPRITE = Identifier.withDefaultNamespace("widget/scroller_background");
   private final NumberAnimator<Double> scroll = ValueAnimator.ofDouble();
   private boolean draggingScrollBar = false;
   private long scrollDuration = ClothConfigInitializer.getScrollDuration();

   public abstract Rectangle getBounds();

   public Rectangle getScissorBounds() {
      Rectangle bounds = this.getBounds();
      return this.hasScrollBar() ? new Rectangle(bounds.x, bounds.y, bounds.width - 6, bounds.height) : bounds;
   }

   public int getScrollBarX(int maxX) {
      return this.hasScrollBar() ? maxX - 6 : maxX;
   }

   public boolean hasScrollBar() {
      return this.getMaxScrollHeight() > this.getBounds().height;
   }

   public abstract int getMaxScrollHeight();

   public final double scrollAmount() {
      return this.scroll.value();
   }

   public final int scrollAmountInt() {
      return (int)Math.round(this.scroll.value());
   }

   public final double scrollTarget() {
      return this.scroll.target();
   }

   public void setScrollDuration(long scrollDuration) {
      this.scrollDuration = scrollDuration;
   }

   public final int getMaxScroll() {
      return Math.max(0, this.getMaxScrollHeight() - this.getBounds().height);
   }

   public final double clamp(double v) {
      return this.clamp(v, 200.0);
   }

   public final double clamp(double v, double clampExtension) {
      return Mth.clamp(v, -clampExtension, this.getMaxScroll() + clampExtension);
   }

   public final void offset(double value, boolean animated) {
      this.scrollTo(this.scroll.target() + value, animated);
   }

   public final void scrollTo(double value, boolean animated) {
      this.scrollTo(value, animated, this.scrollDuration);
   }

   public final void scrollTo(double value, boolean animated, long duration) {
      if (animated) {
         this.scroll.setTo(value, duration);
      } else {
         this.scroll.setAs(value);
      }
   }

   public void setScrollTarget(double scrollTarget) {
      this.scroll.setTarget(scrollTarget);
   }

   public void updatePosition(float delta) {
      this.scroll.setTarget(handleBounceBack(this.scrollTarget(), this.getMaxScroll(), delta));
      this.scroll.update(delta);
   }

   public static double handleBounceBack(double target, double maxScroll, float delta) {
      return handleBounceBack(target, maxScroll, delta, ClothConfigInitializer.getBounceBackMultiplier());
   }

   public static double handleBounceBack(double target, double maxScroll, float delta, double bounceBackMultiplier) {
      if (bounceBackMultiplier >= 0.0) {
         target = clampExtension(target, maxScroll);
         if (target < 0.0) {
            target -= target * (1.0 - bounceBackMultiplier) * delta / 3.0;
         } else if (target > maxScroll) {
            target = (target - maxScroll) * (1.0 - (1.0 - bounceBackMultiplier) * delta / 3.0) + maxScroll;
         }
      } else {
         target = clampExtension(target, maxScroll, 0.0);
      }

      return target;
   }

   public static double clampExtension(double value, double maxScroll) {
      return clampExtension(value, maxScroll, 200.0);
   }

   public static double clampExtension(double v, double maxScroll, double clampExtension) {
      return Mth.clamp(v, -clampExtension, maxScroll + clampExtension);
   }

   public void renderScrollBar(GuiGraphicsExtractor graphics) {
      this.renderScrollBar(graphics, ARGB.alpha(255), 1.0F);
   }

   public void renderScrollBar(GuiGraphicsExtractor graphics, int background, float alpha) {
      if (this.hasScrollBar()) {
         Rectangle bounds = this.getBounds();
         int maxScroll = this.getMaxScroll();
         int height = bounds.height * bounds.height / this.getMaxScrollHeight();
         height = Mth.clamp(height, 32, bounds.height);
         height = (int)(
            height
               - Math.min(
                  this.scrollAmount() < 0.0 ? (int)(-this.scrollAmount()) : (this.scrollAmount() > maxScroll ? (int)this.scrollAmount() - maxScroll : 0),
                  height * 0.95
               )
         );
         height = Math.max(10, height);
         int minY = Math.min(Math.max((int)this.scrollAmount() * (bounds.height - height) / maxScroll + bounds.y, bounds.y), bounds.getMaxY() - height);
         int scrollbarPositionMinX = this.getScrollBarX(bounds.getMaxX());
         graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SCROLLER_BACKGROUND_SPRITE, scrollbarPositionMinX, bounds.y, 6, bounds.height, background);
         graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SCROLLER_SPRITE, scrollbarPositionMinX, minY, 6, height, ARGB.white(alpha));
      }
   }

   public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
      return this.mouseDragged(mouseX, mouseY, button, dx, dy, false, 0.0);
   }

   public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy, boolean snapToRows, double rowSize) {
      if (button == 0 && this.draggingScrollBar) {
         float height = this.getMaxScrollHeight();
         Rectangle bounds = this.getBounds();
         int actualHeight = bounds.height;
         if (mouseY >= bounds.y && mouseY <= bounds.getMaxY()) {
            double maxScroll = Math.max(1, this.getMaxScroll());
            double int_3 = Mth.clamp((double)(actualHeight * actualHeight) / height, 32.0, actualHeight - 8);
            double double_6 = Math.max(1.0, maxScroll / (actualHeight - int_3));
            float to = Mth.clamp((float)(this.scrollAmount() + dy * double_6), 0.0F, this.getMaxScroll());
            if (snapToRows) {
               double nearestRow = Math.round(to / rowSize) * rowSize;
               this.scrollTo(nearestRow, false);
            } else {
               this.scrollTo(to, false);
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean updateDraggingState(double mouseX, double mouseY, int button) {
      if (!this.hasScrollBar()) {
         return false;
      }

      double height = this.getMaxScroll();
      Rectangle bounds = this.getBounds();
      int actualHeight = bounds.height;
      if (height > actualHeight && mouseY >= bounds.y && mouseY <= bounds.getMaxY()) {
         double scrollbarPositionMinX = this.getScrollBarX(bounds.getMaxX());
         if (mouseX >= scrollbarPositionMinX - 1.0 & mouseX <= scrollbarPositionMinX + 8.0) {
            this.draggingScrollBar = true;
            return true;
         }
      }

      this.draggingScrollBar = false;
      return false;
   }
}
