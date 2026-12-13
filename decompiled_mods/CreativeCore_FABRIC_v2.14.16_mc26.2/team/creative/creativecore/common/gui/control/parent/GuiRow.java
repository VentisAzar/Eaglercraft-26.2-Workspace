package team.creative.creativecore.common.gui.control.parent;

import team.creative.creativecore.common.gui.Align;
import team.creative.creativecore.common.gui.GuiControl;
import team.creative.creativecore.common.gui.GuiParent;
import team.creative.creativecore.common.gui.IGuiParent;
import team.creative.creativecore.common.gui.VAlign;
import team.creative.creativecore.common.gui.flow.GuiFlow;

public class GuiRow extends GuiParent {
   public GuiRow(IGuiParent parent) {
      super(parent, GuiFlow.STACK_X);
      this.setSpacing(0);
      this.setExpandableX();
      this.setAlign(Align.STRETCH);
      this.setVAlign(VAlign.STRETCH);
   }

   public GuiRow(IGuiParent parent, GuiColumn... cols) {
      this(parent);

      for (int i = 0; i < cols.length; i++) {
         this.addColumn(cols[i]);
      }
   }

   public GuiRow addColumn(GuiColumn col) {
      super.add(col);
      return this;
   }

   public GuiColumn removeCol(int index) {
      return (GuiColumn)this.remove(index);
   }

   public GuiColumn getCol(int index) {
      return (GuiColumn)this.get(index);
   }

   public int colCount() {
      return this.size();
   }

   @Deprecated
   @Override
   public GuiParent add(GuiControl control) {
      throw new UnsupportedOperationException();
   }

   @Deprecated
   @Override
   public GuiParent addHover(GuiControl control) {
      throw new UnsupportedOperationException();
   }
}
