package team.creative.creativecore.client.gui.control.simple;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import team.creative.creativecore.client.gui.GuiClientControl;
import team.creative.creativecore.common.gui.control.simple.GuiColorPlate;
import team.creative.creativecore.common.gui.event.GuiControlChangedEvent;
import team.creative.creativecore.common.gui.style.ControlFormatting;
import team.creative.creativecore.common.gui.style.display.DisplayColor;
import team.creative.creativecore.common.util.type.Color;

public class GuiClientColorPlate<T extends GuiColorPlate> extends GuiClientControl<T> implements GuiColorPlate.GuiColorPlateDist {
   private Color color;
   private DisplayColor colorPlate;

   public GuiClientColorPlate(T control) {
      super(control);
   }

   @Override
   public void setColor(Color color, boolean notify) {
      this.color = color;
      this.colorPlate = new DisplayColor(color);
      if (notify) {
         this.raiseEvent(new GuiControlChangedEvent(this.control));
      }
   }

   @Override
   public Color getColor() {
      return this.color;
   }

   @Override
   protected ControlFormatting defaultFormatting() {
      return ControlFormatting.NESTED_NO_PADDING;
   }

   @Override
   protected void renderContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
      this.getStyle().transparencyBackground.render(graphics, this.rect.getContentWidth(), this.rect.getContentHeight());
      this.colorPlate.set(this.color);
      this.colorPlate.render(graphics, this.rect.getContentWidth(), this.rect.getContentHeight());
   }

   @Override
   public void flowX(int width, int preferred) {
   }

   @Override
   public void flowY(int width, int height, int preferred) {
   }

   @Override
   protected int preferredWidth(int availableWidth) {
      return 20;
   }

   @Override
   protected int preferredHeight(int width, int availableHeight) {
      return 20;
   }
}
