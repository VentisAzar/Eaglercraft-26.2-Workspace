package team.creative.creativecore.common.gui.control.parent;

import java.util.List;
import net.minecraft.network.chat.Component;
import team.creative.creativecore.common.gui.GuiControl;
import team.creative.creativecore.common.gui.GuiParent;
import team.creative.creativecore.common.gui.IGuiParent;
import team.creative.creativecore.common.gui.VAlign;
import team.creative.creativecore.common.gui.control.simple.GuiLabel;
import team.creative.creativecore.common.gui.flow.GuiFlow;

public class GuiLabeledControl extends GuiParent {
   public final GuiLabel label;

   public GuiLabeledControl(IGuiParent parent, Component text, GuiControl control) {
      super(parent, GuiFlow.STACK_X);
      this.setVAlign(VAlign.CENTER);
      this.label = new GuiLabel(this, "label");
      if (text != null) {
         this.label.setTitle(text);
      }

      this.add(this.label);
      setParent(control, this);
      this.add(control);
   }

   public GuiLabeledControl(IGuiParent parent, String translate, GuiControl control) {
      this(parent, GuiControl.translatable(translate), control);
   }

   public GuiLabeledControl(IGuiParent parent, GuiControl control) {
      this(parent, (Component)null, control);
   }

   public <C extends GuiControl> C getInnerControl() {
      return (C)this.get(1);
   }

   public GuiLabeledControl setTranslate(String translate) {
      this.label.setTranslate(translate);
      return this;
   }

   public GuiLabeledControl setTranslate(String translate, Object... params) {
      this.label.setTranslate(translate, params);
      return this;
   }

   public GuiLabeledControl setTitle(Component component) {
      this.label.setTitle(component);
      return this;
   }

   public GuiLabeledControl setTitle(List<Component> components) {
      this.label.setTitle(components);
      return this;
   }

   public GuiLabeledControl setTooltip(List<Component> tooltip) {
      this.label.setTooltip(tooltip);
      return this;
   }

   public GuiLabeledControl setTooltip(String text) {
      this.label.setTooltip(text);
      return this;
   }
}
