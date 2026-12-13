package team.creative.creativecore.common.gui.control.collection;

import team.creative.creativecore.common.gui.IGuiParent;
import team.creative.creativecore.common.gui.control.parent.GuiScrollY;
import team.creative.creativecore.common.gui.flow.GuiSizeRule;

public class GuiStackSelectorExtension extends GuiScrollY {
   public GuiStackSelectorExtension(IGuiParent parent, String name) {
      super(parent, name);
      this.setDim(new GuiSizeRule.GuiSizeRules().maxHeight(100));
   }

   public GuiStackSelectorExtension.GuiStackSelectorExtensionDist dist() {
      return (GuiStackSelectorExtension.GuiStackSelectorExtensionDist)super.dist();
   }

   public interface GuiStackSelectorExtensionDist extends GuiScrollY.GuiScrollYDist {
      void reflowInternal();
   }
}
