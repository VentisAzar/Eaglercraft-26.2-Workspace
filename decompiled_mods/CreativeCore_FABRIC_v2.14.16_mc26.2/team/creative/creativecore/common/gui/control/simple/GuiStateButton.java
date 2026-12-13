package team.creative.creativecore.common.gui.control.simple;

import javax.annotation.Nullable;
import team.creative.creativecore.common.gui.IGuiParent;
import team.creative.creativecore.common.util.text.IComponentMap;

public class GuiStateButton<K> extends GuiButton {
   public GuiStateButton(IGuiParent parent, String name, IComponentMap<K> map) {
      this(parent, name, 0, map);
   }

   public GuiStateButton(IGuiParent parent, String name, int index, IComponentMap<K> map) {
      super(parent, name, null);
      this.setPressed(button -> {
         if (button == 1) {
            this.previous();
         } else {
            this.next();
         }
      });
      if (this.dist() != null) {
         this.dist().set(map, false);
         this.dist().select(index, false);
      }
   }

   public GuiStateButton(IGuiParent parent, String name, K value, IComponentMap<K> map) {
      this(parent, name, map);
      this.select(value);
   }

   public GuiStateButton.GuiStateButtonDist<K> dist() {
      return (GuiStateButton.GuiStateButtonDist<K>)super.dist();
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

   public void select(int index) {
      if (this.dist() != null) {
         this.dist().select(index, true);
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

   public interface GuiStateButtonDist<K> extends GuiButton.GuiButtonDist {
      void set(IComponentMap<K> var1, boolean var2);

      K selected();

      K selected(K var1);

      void select(int var1, boolean var2);

      void select(K var1, boolean var2);

      int indexOf(K var1);

      void next();

      void previous();
   }
}
