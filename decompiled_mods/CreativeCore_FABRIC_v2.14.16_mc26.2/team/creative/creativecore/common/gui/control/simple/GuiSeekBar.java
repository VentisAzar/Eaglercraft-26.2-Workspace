package team.creative.creativecore.common.gui.control.simple;

import java.util.List;
import java.util.function.LongConsumer;
import java.util.function.LongSupplier;
import net.minecraft.network.chat.Component;
import team.creative.creativecore.common.gui.GuiControl;
import team.creative.creativecore.common.gui.GuiControlDistHandler;
import team.creative.creativecore.common.gui.IGuiParent;
import team.creative.creativecore.common.gui.parser.LongValueParser;

public class GuiSeekBar extends GuiControl {
   public GuiSeekBar(IGuiParent parent, String name, LongSupplier posSupplier, LongSupplier maxSupplier) {
      this(parent, name, posSupplier, maxSupplier, LongValueParser.TIME_DURATION);
   }

   public GuiSeekBar(IGuiParent parent, String name, LongSupplier posSupplier, LongSupplier maxSupplier, LongValueParser parser) {
      super(parent, name);
      if (this.dist() != null) {
         this.dist().init(posSupplier, maxSupplier, parser);
      }

      this.tick();
   }

   public GuiSeekBar.GuiSeekBarDist dist() {
      return (GuiSeekBar.GuiSeekBarDist)super.dist();
   }

   public GuiSeekBar setOnTimeUpdate(LongConsumer consumer) {
      if (this.dist() != null) {
         this.dist().setOnTimeUpdate(consumer);
      }

      return this;
   }

   public GuiSeekBar setOnLastTimeUpdate(LongConsumer consumer) {
      if (this.dist() != null) {
         this.dist().setOnLastTimeUpdate(consumer);
      }

      return this;
   }

   public void setPosition(long value) {
      if (this.dist() != null) {
         this.dist().setPosition(value, true);
      }
   }

   public GuiSeekBar setTooltip(List<Component> tooltip) {
      super.setTooltip(tooltip);
      return this;
   }

   @Override
   public void init() {
   }

   @Override
   public void closed() {
   }

   @Override
   public void tick() {
      if (this.dist() != null) {
         this.dist().tick();
      }
   }

   public interface GuiSeekBarDist extends GuiControlDistHandler {
      void init(LongSupplier var1, LongSupplier var2, LongValueParser var3);

      void setOnTimeUpdate(LongConsumer var1);

      void setOnLastTimeUpdate(LongConsumer var1);

      void setPosition(long var1, boolean var3);

      void tick();
   }
}
