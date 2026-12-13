package team.creative.creativecore.common.gui.control.collection;

import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import team.creative.creativecore.client.gui.extension.GuiExtensionCreator;
import team.creative.creativecore.common.gui.IGuiParent;
import team.creative.creativecore.common.gui.control.simple.GuiLabel;
import team.creative.creativecore.common.util.type.tree.NamedTree;

public class GuiComboBoxTree<K> extends GuiLabel {
   public GuiComboBoxTree(IGuiParent parent, String name, K selected, NamedTree<K> data, Function<String, Component> title) {
      this(parent, name, data, title);
      if (this.dist() != null) {
         this.dist().select(selected, false);
      }
   }

   public GuiComboBoxTree(IGuiParent parent, String name, NamedTree<K> data, Function<String, Component> title) {
      super(parent, name);
      if (this.dist() != null) {
         this.dist().init(title);
         this.dist().set(data, false);
      }
   }

   public GuiComboBoxTree.GuiComboBoxTreeDist<K> dist() {
      return (GuiComboBoxTree.GuiComboBoxTreeDist<K>)super.dist();
   }

   public boolean hasSearchbar() {
      return this.dist() != null ? this.dist().hasSearchbar() : false;
   }

   public GuiComboBoxTree setSearchbar(boolean searchbar) {
      if (this.dist() != null) {
         this.dist().setSearchbar(searchbar);
      }

      return this;
   }

   public GuiComboBoxTree setDirection(GuiExtensionCreator.ExtensionDirection direction) {
      if (this.dist() != null) {
         this.dist().setDirection(direction);
      }

      return this;
   }

   public void set(NamedTree<K> data) {
      if (this.dist() != null) {
         this.dist().set(data, true);
      }
   }

   @Nullable
   public K selected() {
      return this.dist() != null ? this.dist().selected() : null;
   }

   public K selected(K defaultValue) {
      return this.dist() != null ? this.dist().selected(defaultValue) : defaultValue;
   }

   public void select(String path, K key) {
      if (this.dist() != null) {
         this.dist().select(path, key, true);
      }
   }

   public void select(K key) {
      if (this.dist() != null) {
         this.dist().select(key, true);
      }
   }

   public interface GuiComboBoxTreeDist<K> extends GuiLabel.GuiLabelDist {
      void init(Function<String, Component> var1);

      boolean hasSearchbar();

      void setSearchbar(boolean var1);

      void setDirection(GuiExtensionCreator.ExtensionDirection var1);

      void set(NamedTree<K> var1, boolean var2);

      @Nullable
      K selected();

      K selected(K var1);

      void select(String var1, K var2, boolean var3);

      void select(K var1, boolean var2);
   }
}
