package team.creative.creativecore.common.gui.control.menu;

import team.creative.creativecore.common.gui.IGuiParent;
import team.creative.creativecore.common.gui.control.parent.GuiScrollY;
import team.creative.creativecore.common.gui.control.simple.GuiLabel;
import team.creative.creativecore.common.util.type.tree.NamedTree;

public abstract class GuiMenu<T> extends GuiScrollY {
   public GuiMenu(IGuiParent parent, NamedTree<T> tree) {
      super(parent);
      if (this.dist() != null) {
         this.dist().init(tree);
      }
   }

   public void populateEntryTree(NamedTree<GuiMenu.GuiMenuEntry> entryTree) {
      if (this.dist() != null) {
         this.dist().populateEntryTree(entryTree);
      }
   }

   public GuiMenu.GuiMenuDist<T> dist() {
      return (GuiMenu.GuiMenuDist<T>)super.dist();
   }

   @Override
   public void closed() {
      if (this.dist() != null) {
         this.dist().closed();
      }
   }

   public boolean isRoot() {
      return this.dist() != null ? this.dist().isRoot() : false;
   }

   public GuiMenuRoot<T> root() {
      return this.dist() != null ? this.dist().root() : null;
   }

   public interface GuiMenuDist<T> extends GuiScrollY.GuiScrollYDist {
      void closed();

      void init(NamedTree<T> var1);

      boolean isRoot();

      GuiMenuRoot<T> root();

      void buildTree();

      void populateEntryTree(NamedTree<GuiMenu.GuiMenuEntry> var1);
   }

   public static class GuiMenuEntry<T> extends GuiLabel {
      public NamedTree<T> folder;

      public GuiMenuEntry(GuiMenu<T> menu, String name, String title, NamedTree<T> folder) {
         super(menu, name);
         this.folder = folder;
         this.setTitle(menu.root().translate(title, folder.value != null));
      }

      public GuiMenu.GuiMenuEntryDist dist() {
         return (GuiMenu.GuiMenuEntryDist)super.dist();
      }

      public void setHighlighted(boolean value) {
         if (this.dist() != null) {
            this.dist().setHighlighted(value);
         }
      }

      public void close() {
         if (this.dist() != null) {
            this.dist().close();
         }
      }

      public void open() {
         if (this.dist() != null) {
            this.dist().open();
         }
      }

      public GuiMenu<T> menu() {
         return (GuiMenu<T>)this.getParent();
      }
   }

   public interface GuiMenuEntryDist extends GuiLabel.GuiLabelDist {
      void setHighlighted(boolean var1);

      void close();

      void open();
   }
}
