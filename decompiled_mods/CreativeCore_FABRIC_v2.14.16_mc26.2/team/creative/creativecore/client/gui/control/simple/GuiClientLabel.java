package team.creative.creativecore.client.gui.control.simple;

import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import team.creative.creativecore.client.gui.GuiClientControl;
import team.creative.creativecore.client.render.text.CompiledText;
import team.creative.creativecore.common.gui.Align;
import team.creative.creativecore.common.gui.VAlign;
import team.creative.creativecore.common.gui.control.simple.GuiLabel;
import team.creative.creativecore.common.gui.style.ControlFormatting;

public class GuiClientLabel<T extends GuiLabel> extends GuiClientControl<T> implements GuiLabel.GuiLabelDist {
   protected CompiledText text = CompiledText.createAnySize();

   public GuiClientLabel(T control) {
      super(control);
   }

   @Override
   public void setDefaultColor(int color) {
      this.text.setDefaultColor(color);
   }

   @Override
   public void setDropShadow(boolean shadow) {
      this.text.setShadow(shadow);
   }

   @Override
   public void setAlign(Align align) {
      this.text.setAlign(align);
   }

   @Override
   public void setVAlign(VAlign valgin) {
      this.text.setVAlign(valgin);
   }

   @Override
   public void setTitle(Component component) {
      this.text.setText(component);
   }

   @Override
   public void setTitle(List<Component> components) {
      this.text.setText(components);
   }

   public void setText(CompiledText text) {
      this.text = text;
   }

   @Override
   public void setScale(double scale) {
      this.text.setScale(scale);
   }

   @Override
   protected ControlFormatting defaultFormatting() {
      return ControlFormatting.TRANSPARENT;
   }

   @Override
   protected void renderContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
      this.text.render(graphics);
   }

   @Override
   public void flowX(int width, int preferred) {
      this.text.setDimension(width, Integer.MAX_VALUE);
   }

   @Override
   public void flowY(int width, int height, int preferred) {
      this.text.setMaxHeight(height);
   }

   @Override
   protected int minWidth(int availableWidth) {
      return 0;
   }

   @Override
   protected int preferredWidth(int availableWidth) {
      return this.text.getTotalWidth();
   }

   @Override
   protected int minHeight(int width, int availableHeight) {
      return 9;
   }

   @Override
   protected int preferredHeight(int width, int availableHeight) {
      return this.text.getTotalHeight();
   }
}
