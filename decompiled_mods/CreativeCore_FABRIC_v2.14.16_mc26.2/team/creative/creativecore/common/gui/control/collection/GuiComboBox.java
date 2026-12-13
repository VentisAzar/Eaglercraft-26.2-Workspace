package team.creative.creativecore.common.gui.control.collection;

import javax.annotation.Nullable;
import team.creative.creativecore.client.gui.extension.GuiExtensionCreator;
import team.creative.creativecore.common.gui.IGuiParent;
import team.creative.creativecore.common.gui.control.simple.GuiLabel;
import team.creative.creativecore.common.util.text.IComponentMap;

public class GuiComboBox<K> extends GuiLabel {
   public GuiComboBox(IGuiParent parent, String name, K selected, IComponentMap<K> builder) {
      this(parent, name, builder);
      if (this.dist() != null) {
         this.dist().select(selected, false);
      }
   }

   public GuiComboBox(IGuiParent parent, String name, IComponentMap<K> builder) {
      super(parent, name);
      if (this.dist() != null) {
         this.dist().set(builder, false);
      }
   }

   public GuiComboBox.GuiComboBoxDist<K> dist() {
      return (GuiComboBox.GuiComboBoxDist<K>)super.dist();
   }

   public boolean hasSearchbar() {
      return this.dist() != null ? this.dist().hasSearchbar() : false;
   }

   public GuiComboBox setSearchbar(boolean searchbar) {
      if (this.dist() != null) {
         this.dist().setSearchbar(searchbar);
      }

      return this;
   }

   public GuiComboBox setDirection(GuiExtensionCreator.ExtensionDirection direction) {
      if (this.dist() != null) {
         this.dist().setDirection(direction);
      }

      return this;
   }

   public void set(IComponentMap<K> builder) {
      if (this.dist() != null) {
         this.dist().set(builder, true);
      }
   }

   @Nullable
   public K selected() {
      return this.dist() != null ? this.dist().selected() : null;
   }

   public K selected(K defaultValue) {
      return this.dist() != null ? this.dist().selected(defaultValue) : defaultValue;
   }

   public void selectSilent(int index) {
      if (this.dist() != null) {
         this.dist().select(index, false);
      }
   }

   public void select(int index) {
      if (this.dist() != null) {
         this.dist().select(index, true);
      }
   }

   public void selectSilent(K key) {
      if (this.dist() != null) {
         this.dist().select(key, false);
      }
   }

   public void select(K key) {
      if (this.dist() != null) {
         this.dist().select(key, true);
      }
   }

   public int indexOf(K key) {
      return this.dist() != null ? this.dist().indexOf(key) : -1;
   }

   public void next() {
      if (this.dist() != null) {
         this.dist().next();
      }
   }

   public void previous() {
      if (this.dist() != null) {
         this.dist().previous();
      }
   }

   public int selectedIndex() {
      return this.dist() != null ? this.dist().selectedIndex() : -1;
   }

   public interface GuiComboBoxDist<K> extends GuiLabel.GuiLabelDist {
      boolean hasSearchbar();

      void setSearchbar(boolean var1);

      void setDirection(GuiExtensionCreator.ExtensionDirection var1);

      void set(IComponentMap<K> var1, boolean var2);

      @Nullable
      K selected();

      K selected(K var1);

      void select(int var1, boolean var2);

      void select(K var1, boolean var2);

      int indexOf(K var1);

      void next();

      void previous();

      int selectedIndex();
   }
}
