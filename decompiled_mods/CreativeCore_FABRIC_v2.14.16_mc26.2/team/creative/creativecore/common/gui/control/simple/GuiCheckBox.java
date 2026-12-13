package team.creative.creativecore.common.gui.control.simple;

import java.util.List;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import team.creative.creativecore.common.gui.IGuiParent;

public class GuiCheckBox extends GuiLabel {
   public GuiCheckBox(IGuiParent parent, String name, boolean value) {
      super(parent, name);
      if (this.dist() != null) {
         this.dist().set(value, false);
      }
   }

   public GuiCheckBox.GuiCheckBoxDist dist() {
      return (GuiCheckBox.GuiCheckBoxDist)super.dist();
   }

   public void set(boolean value) {
      if (this.dist() != null) {
         this.dist().set(value, true);
      }
   }

   public boolean get() {
      return this.dist() != null ? this.dist().get() : false;
   }

   public GuiCheckBox setPartial(boolean partial) {
      if (this.dist() != null) {
         this.dist().setPartial(partial, false);
      }

      return this;
   }

   public boolean getPartial() {
      return this.dist() != null ? this.dist().getPartial() : false;
   }

   public GuiCheckBox consumeChanged(Consumer<Boolean> changed) {
      this.consumeChanged(changed);
      return this;
   }

   public GuiCheckBox setTranslate(String translate) {
      return (GuiCheckBox)super.setTranslate(translate);
   }

   public GuiCheckBox setTitle(Component component) {
      return (GuiCheckBox)super.setTitle(component);
   }

   public GuiCheckBox setTitle(List<Component> components) {
      return (GuiCheckBox)super.setTitle(components);
   }

   public interface GuiCheckBoxDist extends GuiLabel.GuiLabelDist {
      void consumeChanged(Consumer<Boolean> var1);

      void set(boolean var1, boolean var2);

      boolean get();

      void setPartial(boolean var1, boolean var2);

      boolean getPartial();
   }
}
