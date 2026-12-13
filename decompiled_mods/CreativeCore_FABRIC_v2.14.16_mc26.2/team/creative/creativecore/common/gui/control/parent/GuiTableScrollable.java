package team.creative.creativecore.common.gui.control.parent;

import team.creative.creativecore.common.gui.GuiControl;
import team.creative.creativecore.common.gui.GuiControlDistHandler;
import team.creative.creativecore.common.gui.GuiParent;
import team.creative.creativecore.common.gui.IGuiParent;
import team.creative.creativecore.common.gui.flow.GuiFlow;
import team.creative.creativecore.common.util.type.itr.FunctionIterator;

public class GuiTableScrollable extends GuiParent {
   public final GuiRow topRow = new GuiRow(this);
   public final GuiParent bottom = new GuiParent(this);
   public final GuiParent firstCol = new GuiParent(this, GuiFlow.STACK_Y);
   public final GuiScrollXY scrollableTable = new GuiScrollXY(this, "", GuiFlow.STACK_Y);

   public GuiTableScrollable(IGuiParent parent) {
      this(parent, "");
   }

   public GuiTableScrollable(IGuiParent parent, String name) {
      super(parent, name);
      this.setFlow(GuiFlow.STACK_Y);
      super.add(this.topRow);
      super.add(this.bottom);
      this.bottom.add(this.firstCol);
      this.bottom.add(this.scrollableTable);
      this.setSpacing(4);
   }

   public GuiTableScrollable.GuiTableScrollableDist dist() {
      return (GuiTableScrollable.GuiTableScrollableDist)super.dist();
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

   public GuiTableScrollable setExpandable() {
      return (GuiTableScrollable)super.setExpandable();
   }

   public GuiRow getTopRow() {
      return this.topRow;
   }

   public GuiTableScrollable addRow(GuiRow row) {
      if (row.colCount() == 0) {
         return this;
      }

      this.firstCol.add(row.removeCol(0));
      this.scrollableTable.add(row);
      return this;
   }

   @Override
   public boolean isExpandableX() {
      return this.dist() != null ? this.dist().isExpandableX() : false;
   }

   @Override
   public boolean isExpandableY() {
      return this.dist() != null ? this.dist().isExpandableY() : false;
   }

   public void removeContentCol(int index) {
      this.topRow.removeCol(index + 1);

      for (GuiControl control : this.scrollableTable) {
         ((GuiRow)control).removeCol(index);
      }
   }

   public Iterable<GuiRow> contentRows() {
      return new FunctionIterator<>(this.scrollableTable, x -> (GuiRow)x);
   }

   @Override
   public GuiControlDistHandler createDist(GuiControl control) {
      if (this.dist() != null) {
         if (control == this.scrollableTable) {
            return this.dist().createScrollBox(this.scrollableTable);
         }

         if (control == this.topRow) {
            return this.dist().createTopRow(this.topRow);
         }

         if (control == this.firstCol) {
            return this.dist().createFirstCol(this.firstCol);
         }
      }

      return super.createDist(control);
   }

   public interface GuiTableScrollableDist extends GuiParent.GuiParentDistHandler {
      GuiScrollXY.GuiScrollXYDist createScrollBox(GuiScrollXY var1);

      GuiParent.GuiParentDistHandler createTopRow(GuiRow var1);

      GuiParent.GuiParentDistHandler createFirstCol(GuiParent var1);
   }
}
