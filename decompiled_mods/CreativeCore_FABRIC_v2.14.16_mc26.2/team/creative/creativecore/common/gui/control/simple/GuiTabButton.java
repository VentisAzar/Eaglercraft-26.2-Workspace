package team.creative.creativecore.common.gui.control.simple;

import javax.annotation.Nullable;
import team.creative.creativecore.common.gui.GuiParent;
import team.creative.creativecore.common.gui.IGuiParent;
import team.creative.creativecore.common.gui.flow.GuiFlow;
import team.creative.creativecore.common.gui.style.ControlFormatting;
import team.creative.creativecore.common.util.text.IComponentMap;

public class GuiTabButton<K> extends GuiParent {
   public static final ControlFormatting BUTTON_ACTIVE = new ControlFormatting.ControlFormattingStatic(
      ControlFormatting.ControlStyleBorder.SMALL, 2, ControlFormatting.ControlStyleFace.CLICKABLE
   );
   public static final ControlFormatting BUTTON_INACTIVE = new ControlFormatting.ControlFormattingStatic(
      ControlFormatting.ControlStyleBorder.SMALL, 2, ControlFormatting.ControlStyleFace.CLICKABLE_INACTIVE
   );

   public GuiTabButton(IGuiParent parent, String name, IComponentMap states) {
      this(parent, name, 0, states);
   }

   public GuiTabButton(IGuiParent parent, String name, int index, IComponentMap map) {
      super(parent, name, null);
      this.setFlow(GuiFlow.STACK_X);
      if (this.dist() != null) {
         this.dist().set(map, false);
         this.dist().select(index, false);
      }
   }

   public GuiTabButton.GuiTabButtonDist<K> dist() {
      return (GuiTabButton.GuiTabButtonDist<K>)super.dist();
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

   public int index() {
      return this.dist() != null ? this.dist().index() : 0;
   }

   public interface GuiTabButtonDist<K> extends GuiParent.GuiParentDistHandler {
      void set(IComponentMap<K> var1, boolean var2);

      @Nullable
      K selected();

      K selected(K var1);

      void select(int var1, boolean var2);

      void select(K var1, boolean var2);

      int indexOf(K var1);

      void next();

      void previous();

      int index();
   }
}
