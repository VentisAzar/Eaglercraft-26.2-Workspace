package team.creative.creativecore.common.gui.control.menu;

import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.network.chat.Component;
import team.creative.creativecore.common.gui.IGuiParent;
import team.creative.creativecore.common.util.type.tree.NamedTree;

public class GuiMenuRoot<T> extends GuiMenu<T> {
   public GuiMenuRoot(IGuiParent parent, NamedTree<T> tree, Function<String, Component> title, BiConsumer<String, T> clicked) {
      super(parent, tree);
      if (this.dist() != null) {
         this.dist().set(title, clicked);
         this.dist().buildTree();
      }
   }

   public GuiMenuRoot.GuiMenuRootDist<T> dist() {
      return (GuiMenuRoot.GuiMenuRootDist<T>)super.dist();
   }

   public Component translate(String path, boolean hasValue) {
      return (Component)(this.dist() != null ? this.dist().translate(path, hasValue) : Component.empty());
   }

   public void select(String path, T value) {
      if (this.dist() != null) {
         this.dist().select(path, value);
      }
   }

   public NamedTree<GuiMenu.GuiMenuEntry> createEntryTree() {
      NamedTree<GuiMenu.GuiMenuEntry> entryTree = new NamedTree<>();
      this.populateEntryTree(entryTree);
      return entryTree;
   }

   public interface GuiMenuRootDist<T> extends GuiMenu.GuiMenuDist<T> {
      void set(Function<String, Component> var1, BiConsumer<String, T> var2);

      Component translate(String var1, boolean var2);

      void select(String var1, T var2);
   }
}
