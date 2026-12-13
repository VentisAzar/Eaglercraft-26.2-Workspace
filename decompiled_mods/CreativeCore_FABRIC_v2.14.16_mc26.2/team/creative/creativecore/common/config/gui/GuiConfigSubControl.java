package team.creative.creativecore.common.config.gui;

import net.minecraft.network.chat.Component;
import team.creative.creativecore.common.gui.GuiParent;
import team.creative.creativecore.common.gui.IGuiParent;
import team.creative.creativecore.common.gui.control.simple.GuiLabel;
import team.creative.creativecore.common.gui.control.simple.GuiTextfield;
import team.creative.creativecore.common.gui.flow.GuiFlow;
import team.creative.creativecore.common.gui.style.ControlFormatting;

public class GuiConfigSubControl extends GuiParent {
   public GuiTextfield nameField;
   public GuiLabel nameLabel;
   public boolean defaultHolder;

   public GuiConfigSubControl(IGuiParent parent, String name) {
      super(parent, name, GuiFlow.STACK_X);
      this.setExpandableX();
      this.setFormatting(ControlFormatting.NESTED);
   }

   public String getName() {
      if (this.nameLabel != null) {
         return this.nameLabel.name;
      } else {
         return this.nameField != null ? this.nameField.getText() : "";
      }
   }

   public void addNameUnmodifieable(String name) {
      this.nameLabel = new GuiLabel(this, "title").setTitle(Component.literal(name));
      this.add(this.nameLabel);
   }

   public void addNameTextfield(String name) {
      this.add(this.nameField = (GuiTextfield)new GuiTextfield(this, "title", name).setExpandableX());
   }
}
