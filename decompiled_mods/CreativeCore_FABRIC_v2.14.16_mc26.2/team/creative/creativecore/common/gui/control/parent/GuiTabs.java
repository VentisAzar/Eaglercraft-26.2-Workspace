package team.creative.creativecore.common.gui.control.parent;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import team.creative.creativecore.common.gui.Align;
import team.creative.creativecore.common.gui.GuiControl;
import team.creative.creativecore.common.gui.GuiControlDistHandler;
import team.creative.creativecore.common.gui.GuiParent;
import team.creative.creativecore.common.gui.IGuiParent;
import team.creative.creativecore.common.gui.VAlign;
import team.creative.creativecore.common.gui.control.simple.GuiButton;
import team.creative.creativecore.common.gui.control.simple.GuiTabButton;
import team.creative.creativecore.common.gui.flow.GuiFlow;

public class GuiTabs extends GuiParent {
   private final List<GuiTabs.GuiTabSpecialParent> tabs = new ArrayList<>();
   private GuiTabs.GuiTabBar bar;

   public GuiTabs(IGuiParent parent, String name) {
      super(parent, name);
      this.setFlow(GuiFlow.STACK_Y);
      this.setAlign(Align.STRETCH);
      this.setVAlign(VAlign.STRETCH);
      this.add(this.bar = new GuiTabs.GuiTabBar(this, "bar"));
      this.dist().init(this.tabs, this.bar);
   }

   public GuiTabs.GuiTabsDist dist() {
      return (GuiTabs.GuiTabsDist)super.dist();
   }

   @Override
   public GuiControlDistHandler createDist(GuiControl control) {
      return control instanceof GuiTabs.GuiTabSpecialParent special && this.dist() != null
         ? this.dist().createSpecialParent(special)
         : super.createDist(control);
   }

   public GuiParent createTab(Component component) {
      this.bar.addTab(component, this.tabs.size());
      GuiTabs.GuiTabSpecialParent tab = new GuiTabs.GuiTabSpecialParent(this);
      this.tabs.add(tab);
      return tab;
   }

   public GuiButton getTabButton(int index) {
      return this.bar.getTab(index);
   }

   public GuiParent getTab(int index) {
      return this.tabs.get(index);
   }

   public void select(int select) {
      if (this.dist() != null) {
         this.dist().select(select, true);
      }
   }

   public int index() {
      return this.dist() != null ? this.dist().index() : -1;
   }

   public class GuiTabBar extends GuiParent {
      private GuiButton highlighted;
      private int count;

      public GuiTabBar(IGuiParent parent, String name) {
         super(parent, name);
         this.setFlow(GuiFlow.STACK_X);
      }

      public void highlight(int index) {
         GuiButton newSelected = (GuiButton)this.get(index);
         if (newSelected != this.highlighted && this.highlighted != null) {
            this.highlighted.setFormatting(GuiTabButton.BUTTON_INACTIVE);
         }

         newSelected.setFormatting(GuiTabButton.BUTTON_ACTIVE);
         this.highlighted = newSelected;
      }

      public void addTab(Component component, int index) {
         this.add(new GuiButton(this, "b" + this.count, x -> GuiTabs.this.select(index)).setTitle(component));
         this.count++;
      }

      public GuiButton getTab(int index) {
         return (GuiButton)this.get(index);
      }

      public void removeTab(int index) {
         this.remove(index);
      }
   }

   public class GuiTabSpecialParent extends GuiParent {
      public GuiTabSpecialParent(IGuiParent parent) {
         super(parent);
      }
   }

   public interface GuiTabsDist extends GuiParent.GuiParentDistHandler {
      void init(List<GuiTabs.GuiTabSpecialParent> var1, GuiTabs.GuiTabBar var2);

      int index();

      void select(int var1, boolean var2);

      GuiParent.GuiParentDistHandler createSpecialParent(GuiTabs.GuiTabSpecialParent var1);
   }
}
