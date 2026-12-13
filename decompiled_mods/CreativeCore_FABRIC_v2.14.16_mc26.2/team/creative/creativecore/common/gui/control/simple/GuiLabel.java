package team.creative.creativecore.common.gui.control.simple;

import java.util.List;
import net.minecraft.network.chat.Component;
import team.creative.creativecore.common.gui.Align;
import team.creative.creativecore.common.gui.GuiControl;
import team.creative.creativecore.common.gui.GuiControlDistHandler;
import team.creative.creativecore.common.gui.IGuiParent;
import team.creative.creativecore.common.gui.VAlign;

public class GuiLabel extends GuiControl {
   public GuiLabel(IGuiParent parent, String name) {
      super(parent, name);
   }

   public GuiLabel.GuiLabelDist dist() {
      return (GuiLabel.GuiLabelDist)super.dist();
   }

   public GuiLabel setDefaultColor(int color) {
      if (this.dist() != null) {
         this.dist().setDefaultColor(color);
      }

      return this;
   }

   public GuiLabel setDropShadow(boolean shadow) {
      if (this.dist() != null) {
         this.dist().setDropShadow(shadow);
      }

      return this;
   }

   public GuiLabel setAlign(Align align) {
      if (this.dist() != null) {
         this.dist().setAlign(align);
      }

      return this;
   }

   public GuiLabel setVAlign(VAlign valgin) {
      if (this.dist() != null) {
         this.dist().setVAlign(valgin);
      }

      return this;
   }

   public GuiLabel setTranslate(String translate) {
      return this.setTitle(translatable(translate));
   }

   public GuiLabel setTranslate(String translate, Object... params) {
      return this.setTitle(translatable(translate, params));
   }

   public GuiLabel setTitle(Component component) {
      if (this.dist() != null) {
         this.dist().setTitle(component);
      }

      if (this.hasGui()) {
         this.reflow();
      }

      return this;
   }

   public GuiLabel setTitle(List<Component> components) {
      if (this.dist() != null) {
         this.dist().setTitle(components);
      }

      if (this.hasGui()) {
         this.reflow();
      }

      return this;
   }

   public GuiLabel setScale(double scale) {
      if (this.dist() != null) {
         this.dist().setScale(scale);
      }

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
   }

   public interface GuiLabelDist extends GuiControlDistHandler {
      void setDefaultColor(int var1);

      void setDropShadow(boolean var1);

      void setAlign(Align var1);

      void setVAlign(VAlign var1);

      void setTitle(Component var1);

      void setTitle(List<Component> var1);

      void setScale(double var1);
   }
}
