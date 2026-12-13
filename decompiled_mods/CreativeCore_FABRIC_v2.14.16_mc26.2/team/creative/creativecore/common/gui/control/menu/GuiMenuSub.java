package team.creative.creativecore.common.gui.control.menu;

import team.creative.creativecore.common.util.type.tree.NamedTree;

public class GuiMenuSub<T> extends GuiMenu<T> {
   public GuiMenuSub(GuiMenuRoot<T> root, NamedTree<T> tree) {
      super(root.getParent(), tree);
      if (this.dist() != null) {
         this.dist().setRoot(root);
         this.dist().buildTree();
      }
   }

   public GuiMenuSub.GuiMenuSubDist<T> dist() {
      return (GuiMenuSub.GuiMenuSubDist<T>)super.dist();
   }

   public interface GuiMenuSubDist<T> extends GuiMenu.GuiMenuDist<T> {
      void setRoot(GuiMenuRoot<T> var1);
   }
}
