package team.creative.creativecore.client.gui.control.simple;

import java.util.function.LongConsumer;
import java.util.function.LongSupplier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.sounds.SoundEvents;
import team.creative.creativecore.client.gui.GuiClientControl;
import team.creative.creativecore.client.render.gui.CreativeGuiGraphics;
import team.creative.creativecore.common.gui.control.simple.GuiSeekBar;
import team.creative.creativecore.common.gui.event.GuiControlChangedEvent;
import team.creative.creativecore.common.gui.parser.LongValueParser;
import team.creative.creativecore.common.gui.style.ControlFormatting;

public class GuiClientSeekBar<T extends GuiSeekBar> extends GuiClientControl<T> implements GuiSeekBar.GuiSeekBarDist {
   private LongSupplier posSupplier;
   private LongSupplier maxSupplier;
   public LongConsumer timeUpdate;
   public LongConsumer lastTimeUpdate;
   private long pos;
   private long max;
   public LongValueParser parser;
   public boolean grabbedSlider;

   public GuiClientSeekBar(T control) {
      super(control);
   }

   @Override
   public void init(LongSupplier posSupplier, LongSupplier maxSupplier, LongValueParser parser) {
      this.posSupplier = posSupplier;
      this.maxSupplier = maxSupplier;
      this.parser = parser;
   }

   @Override
   public void setOnTimeUpdate(LongConsumer consumer) {
      this.timeUpdate = consumer;
   }

   @Override
   public void setOnLastTimeUpdate(LongConsumer consumer) {
      this.lastTimeUpdate = consumer;
   }

   @Override
   public void setPosition(long value, boolean notify) {
      if (this.pos >= this.max) {
         value = this.max;
      }

      this.timeUpdate.accept(value);
      this.pos = value;
      if (this.getParent() != null && notify) {
         this.raiseEvent(new GuiControlChangedEvent(this.control));
      }
   }

   @Override
   protected void renderContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
      double percent = this.max > 0L ? (double)this.pos / this.max : 0.0;
      this.renderProgress(graphics, percent);
      ((CreativeGuiGraphics)graphics)
         .drawStringCentered(
            this.parser.parse(this.pos, this.max), this.rect.getContentWidth(), this.rect.getContentHeight(), this.getStyle().fontColor.toInt(), true
         );
   }

   protected void renderProgress(GuiGraphicsExtractor graphics, double percent) {
      this.getStyle().clickable.render(graphics, 0.0, 0.0, this.rect.getContentWidth() * Math.min(percent, 1.0), this.rect.getContentHeight());
   }

   @Override
   public boolean mouseClicked(double x, double y, MouseButtonInfo info) {
      if (info.button() == 0) {
         this.playSound(SoundEvents.UI_BUTTON_CLICK);
         this.grabbedSlider = this.max > 0L;
         this.mouseMoved(x, y);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void mouseMoved(double x, double y) {
      if (this.grabbedSlider) {
         int width = this.rect.getWidth() - this.getContentOffset() * 2;
         long value;
         if (x < this.getContentOffset()) {
            value = 0L;
         } else if (x > this.getContentOffset() + width) {
            value = this.maxSupplier.getAsLong();
         } else {
            int mouseOffsetX = (int)(x - this.getContentOffset());
            value = (long)((float)this.maxSupplier.getAsLong() * ((float)mouseOffsetX / width));
         }

         this.setPosition(value, true);
      }
   }

   @Override
   public void mouseReleased(double x, double y, MouseButtonInfo info) {
      if (this.grabbedSlider) {
         this.lastTimeUpdate.accept(this.pos);
         this.grabbedSlider = false;
      }
   }

   @Override
   public void tick() {
      if (!this.grabbedSlider) {
         this.pos = this.posSupplier.getAsLong();
         this.max = this.maxSupplier.getAsLong();
      }
   }

   @Override
   protected ControlFormatting defaultFormatting() {
      return ControlFormatting.PROGRESSBAR;
   }

   @Override
   public void flowX(int width, int preferred) {
   }

   @Override
   public void flowY(int width, int height, int preferred) {
   }

   @Override
   protected int preferredWidth(int availableWidth) {
      return 40;
   }

   @Override
   protected int preferredHeight(int width, int availableHeight) {
      return 14;
   }
}
