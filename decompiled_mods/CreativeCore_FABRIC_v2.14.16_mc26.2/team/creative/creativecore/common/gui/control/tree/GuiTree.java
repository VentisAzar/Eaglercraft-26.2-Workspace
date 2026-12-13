package team.creative.creativecore.common.gui.control.tree;

import team.creative.creativecore.common.gui.IGuiParent;
import team.creative.creativecore.common.gui.control.parent.GuiScrollXY;
import team.creative.creativecore.common.gui.control.simple.GuiTextfield;
import team.creative.creativecore.common.gui.event.GuiControlChangedEvent;
import team.creative.creativecore.common.gui.flow.GuiFlow;
import team.creative.creativecore.common.util.type.itr.NestedFunctionIterator;
import team.creative.creativecore.common.util.type.itr.SingleIterator;
import team.creative.creativecore.common.util.type.itr.TreeIterator;

public class GuiTree extends GuiScrollXY {
   private boolean searchbar = false;
   private boolean checkboxes = false;
   private boolean checkboxesPartial = false;
   protected boolean canDeselect = true;
   private final GuiTextfield search;
   private boolean visibleRoot = false;
   private final GuiTreeItem root;
   private GuiTreeItem selected = null;

   public GuiTree(IGuiParent parent, String name) {
      this(parent, name, false);
   }

   public GuiTree(IGuiParent parent, String name, boolean searchbar) {
      super(parent, name, GuiFlow.STACK_Y);
      this.searchbar = searchbar;
      if (searchbar) {
         this.search = new GuiTextfield(this, name);
      } else {
         this.search = null;
      }

      this.root = new GuiTreeItem(this, "root", this);
      this.setSpacing(3);
      this.setLineThickness(1);
   }

   public GuiTree.GuiTreeDist dist() {
      return (GuiTree.GuiTreeDist)super.dist();
   }

   public GuiTree setCheckboxes(boolean checkboxes, boolean partial) {
      boolean changed = checkboxes != this.checkboxes || partial != this.checkboxesPartial;
      this.checkboxes = checkboxes;
      this.checkboxesPartial = partial;
      if (changed) {
         for (GuiTreeItem item : this.allItems()) {
            if (!partial) {
               item.resetCheckboxPartial();
            }

            item.updateControls();
         }
      }

      return this;
   }

   public GuiTree setKeepOrder(boolean keep) {
      if (this.dist() != null) {
         this.dist().setKeepOrder(keep);
      }

      return this;
   }

   public boolean keepOrder() {
      return this.dist() != null ? this.dist().keepOrder() : false;
   }

   public GuiTree keepSelected() {
      this.canDeselect = false;
      return this;
   }

   public boolean canDeselect() {
      return this.canDeselect;
   }

   public boolean hasCheckboxes() {
      return this.checkboxes;
   }

   public boolean hasCheckboxesPartial() {
      return this.checkboxesPartial;
   }

   public Iterable<GuiTreeItem> allItems() {
      return new TreeIterator<>(this.root, x -> x.items().iterator());
   }

   public Iterable<GuiTreeItem> itemsChecked() {
      return this.visibleRoot ? this.root.itemsChecked() : new NestedFunctionIterator<>(new SingleIterator<>(this.root).iterator(), GuiTreeItem::itemsChecked);
   }

   public GuiTreeItem selected() {
      return this.selected;
   }

   public GuiTreeItem getFirst() {
      if (this.visibleRoot) {
         return this.root;
      } else {
         return this.root.itemsCount() > 0 ? this.root.getItem(0) : null;
      }
   }

   public boolean selectFirst() {
      if (this.visibleRoot) {
         this.select(this.root);
      } else {
         if (this.root.itemsCount() <= 0) {
            this.select(null);
            return false;
         }

         this.select(this.root.getItem(0));
      }

      return true;
   }

   public void select(GuiTreeItem item) {
      if (this.selected != null) {
         this.selected.deselect();
      }

      GuiTreeItem old = this.selected;
      this.selected = item;
      if (item != null) {
         item.select();
      }

      this.raiseEvent(new GuiTree.GuiTreeSelectionChanged(this, old, item));
   }

   public GuiTree setLineThickness(int thickness) {
      if (this.dist() != null) {
         this.dist().setLineThickness(thickness);
      }

      return this;
   }

   public GuiTree setRootVisibility(boolean visible) {
      this.visibleRoot = visible;
      return this;
   }

   public boolean isRootVisible() {
      return this.visibleRoot;
   }

   public GuiTreeItem root() {
      return this.root;
   }

   public void updateTree() {
      this.clear();
      if (this.searchbar) {
         this.add(this.search);
      }

      if (this.visibleRoot) {
         this.add(this.root);
      }

      if (!this.visibleRoot || this.root.opened()) {
         this.addItem(this.root);
      }

      if (this.dist() != null) {
         this.dist().reflowTree();
      }
   }

   private void addItem(GuiTreeItem item) {
      for (GuiTreeItem subItem : item.items()) {
         this.add(subItem);
         if (subItem.opened()) {
            this.addItem(subItem);
         }
      }
   }

   public boolean performModication(GuiTreeItem item, GuiTreeDragPosition position) {
      if (item.isChild(position.item())) {
         return false;
      }

      try {
         item.setMoving(true);
         if (!item.getParentItem().removeItem(item)) {
            return false;
         }

         position.insert(item);
      } finally {
         item.setMoving(false);
      }

      this.updateTree();
      return true;
   }

   public boolean moveUp() {
      if (this.selected == null) {
         return false;
      }

      GuiTreeItem parent = this.selected.getParentItem();
      if (parent == null) {
         return false;
      }

      int index = parent.indexOf(this.selected);
      return index <= 0
         ? false
         : this.performModication(this.selected, new GuiTreeDragPosition(GuiTreeDragPosition.ItemPosition.ABOVE, parent.getItem(index - 1), null));
   }

   public boolean moveDown() {
      if (this.selected == null) {
         return false;
      }

      GuiTreeItem parent = this.selected.getParentItem();
      if (parent == null) {
         return false;
      }

      int index = parent.indexOf(this.selected);
      return index >= parent.itemsCount() - 1
         ? false
         : this.performModication(this.selected, new GuiTreeDragPosition(GuiTreeDragPosition.ItemPosition.BELOW, parent.getItem(index + 1), null));
   }

   public boolean isDragged() {
      return this.dist() != null ? this.dist().isDragged() : false;
   }

   public void startDrag(GuiTreeItem item) {
      if (this.dist() != null) {
         this.dist().startDrag(item);
      }
   }

   public boolean endDrag() {
      return this.dist() != null ? this.dist().endDrag() : false;
   }

   public interface GuiTreeDist extends GuiScrollXY.GuiScrollXYDist {
      void reflowTree();

      void setLineThickness(int var1);

      boolean isDragged();

      void startDrag(GuiTreeItem var1);

      boolean endDrag();

      void setKeepOrder(boolean var1);

      boolean keepOrder();
   }

   public static class GuiTreeSelectionChanged extends GuiControlChangedEvent {
      public final GuiTreeItem previousSelected;
      public final GuiTreeItem selected;

      public GuiTreeSelectionChanged(GuiTree tree, GuiTreeItem previousSelected, GuiTreeItem selected) {
         super(tree);
         this.previousSelected = previousSelected;
         this.selected = selected;
      }
   }
}
