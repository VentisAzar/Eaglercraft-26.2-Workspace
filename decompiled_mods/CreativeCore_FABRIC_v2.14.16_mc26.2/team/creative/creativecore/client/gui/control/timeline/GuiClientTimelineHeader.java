package team.creative.creativecore.client.gui.control.timeline;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.sounds.SoundEvents;
import org.joml.Matrix3x2fStack;
import team.creative.creativecore.client.gui.GuiClientParent;
import team.creative.creativecore.client.render.gui.CreativeGuiGraphics;
import team.creative.creativecore.common.gui.control.timeline.GuiAnimationHandler;
import team.creative.creativecore.common.gui.control.timeline.GuiTimelineHeader;
import team.creative.creativecore.common.gui.style.ControlFormatting;
import team.creative.creativecore.common.gui.style.GuiStyle;
import team.creative.creativecore.common.gui.style.display.StyleDisplay;

public class GuiClientTimelineHeader<T extends GuiTimelineHeader> extends GuiClientParent<T> {
   public boolean dragged = false;

   public GuiClientTimelineHeader(T control) {
      super(control);
   }

   public GuiClientTimeline timeline() {
      return (GuiClientTimeline)this.control.timeline.dist();
   }

   public GuiAnimationHandler handler() {
      return this.control.timeline.handler;
   }

   @Override
   public boolean mouseClicked(double x, double y, MouseButtonInfo info) {
      this.dragged = true;
      this.handler().set(this.timeline().getTimeAt(x));
      this.playSound(SoundEvents.GLOW_ITEM_FRAME_ROTATE_ITEM);
      return true;
   }

   @Override
   public void mouseMoved(double x, double y) {
      if (this.dragged) {
         int tick = this.timeline().getTimeAt(x);
         if (tick != this.handler().get()) {
            this.handler().set(tick);
            this.playSound(SoundEvents.GLOW_ITEM_FRAME_ROTATE_ITEM, 0.02F, 1.0F);
         }
      }
   }

   @Override
   public void mouseReleased(double x, double y, MouseButtonInfo info) {
      this.dragged = false;
   }

   @Override
   public boolean mouseScrolled(double x, double y, double delta) {
      this.timeline().scrolled(this.rect.getWidth(), x, delta);
      return true;
   }

   @Override
   protected void renderContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
      if (this.timeline().getLastZoom() != this.timeline().zoom.current()) {
         this.timeline().setLastZoom(this.timeline().zoom.current());
         this.timeline().adjustKeysPositionX();
      }

      Matrix3x2fStack pose = graphics.pose();
      double tickWidth = this.timeline().getTickWidth();
      int width = this.rect.getContentWidth();
      int height = this.rect.getContentHeight();
      int contentOffset = this.getContentOffset() - 1;
      pose.translate(this.timeline().timelineOffset - 1, -contentOffset);
      int ticks = (int)(width / tickWidth);
      int area = 5;
      int halfArea = 5;
      int smallestStep = 0;

      while (Math.pow(area, smallestStep) * tickWidth < 3.0) {
         smallestStep++;
      }

      smallestStep = (int)Math.pow(area, smallestStep);
      double stepWidth = tickWidth * smallestStep;
      int stepOffset = (int)(this.timeline().scrollX.current() / stepWidth);
      int stamps = ticks / smallestStep;
      int begin = Math.max(0, stepOffset);
      int end = stepOffset + stamps + 1;
      int pointerWidth = Math.max((int)tickWidth, 1);
      GuiClientTimeline.CURSOR_HIGHLIGHT
         .render(graphics, tickWidth * this.handler().get() - pointerWidth / 2.0 - this.timeline().scrollX.current(), 0.0, pointerWidth, height);
      GuiStyle style = this.getStyle();
      StyleDisplay border = style.get(ControlFormatting.ControlStyleBorder.SMALL);
      Font font = ((CreativeGuiGraphics)graphics).font();
      pose.pushMatrix();
      pose.translate((float)(-this.timeline().scrollX.current() + begin * stepWidth), 0.0F);

      for (int i = begin; i < end; i++) {
         if (i % halfArea == 0) {
            border.render(graphics, 1.0, 4.0);
            String text = i * smallestStep + "";
            graphics.text(Minecraft.getInstance().font, text, 0 - font.width(text) / 2, 5, -16777216, false);
         } else {
            border.render(graphics, 1.0, 2.0);
         }

         pose.translate((float)stepWidth, 0.0F);
      }

      pose.popMatrix();
   }

   @Override
   public void flowX(int width, int preferred) {
      super.flowX(width, preferred);
      this.timeline().resized(width);
   }
}
