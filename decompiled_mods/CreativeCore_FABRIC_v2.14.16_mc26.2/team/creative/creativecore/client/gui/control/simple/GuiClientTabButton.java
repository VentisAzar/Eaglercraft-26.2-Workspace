package team.creative.creativecore.client.gui.control.simple;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.util.Mth;
import team.creative.creativecore.client.gui.GuiClientParent;
import team.creative.creativecore.client.render.text.CompiledText;
import team.creative.creativecore.common.gui.control.simple.GuiButton;
import team.creative.creativecore.common.gui.control.simple.GuiTabButton;
import team.creative.creativecore.common.gui.event.GuiControlChangedEvent;
import team.creative.creativecore.common.util.text.IComponentMap;
import team.creative.creativecore.common.util.type.list.Tuple;
import team.creative.creativecore.common.util.type.list.TupleList;

public class GuiClientTabButton<T extends GuiTabButton, K> extends GuiClientParent<T> implements GuiTabButton.GuiTabButtonDist<K> {
   protected TupleList<K, CompiledText> data;
   private List<GuiButton> buttons;
   private int index;
   private GuiButton selected;

   public GuiClientTabButton(T control) {
      super(control);
   }

   @Override
   public void set(IComponentMap<K> builder, boolean notify) {
      this.data = builder.build();
      this.buttons = new ArrayList<>();
      this.control.clear();
      int i = 0;

      for (Tuple<K, CompiledText> t : this.data) {
         int bIndex = i;
         GuiButton b = new GuiButton(this.control, "b" + i, x -> this.select(bIndex, true));
         b.setFormatting(GuiTabButton.BUTTON_INACTIVE);
         ((GuiClientLabel)b.dist()).setText(t.value);
         this.control.add(b);
         this.buttons.add(b);
         i++;
      }

      this.select(this.index, notify);
   }

   @Nullable
   @Override
   public K selected() {
      return this.selected != null ? this.data.get(this.index).key : null;
   }

   @Override
   public K selected(K defaultValue) {
      K s = this.selected();
      return s != null ? s : defaultValue;
   }

   @Override
   public void select(int index, boolean notify) {
      this.index = Mth.clamp(index, 0, this.data.size() - 1);
      if (this.selected != null) {
         this.selected.setFormatting(GuiTabButton.BUTTON_INACTIVE);
      }

      if (!this.data.isEmpty()) {
         this.selected = this.buttons.get(index);
         this.selected.setFormatting(GuiTabButton.BUTTON_ACTIVE);
      } else {
         this.selected = null;
      }

      if (notify) {
         this.raiseEvent(new GuiControlChangedEvent(this.control));
      }
   }

   @Override
   public void select(K key, boolean notify) {
      this.select(this.indexOf(key), notify);
   }

   @Override
   public int indexOf(K key) {
      for (int i = 0; i < this.data.size(); i++) {
         if (Objects.equals(this.data.get(i).key, key)) {
            return i;
         }
      }

      return -1;
   }

   @Override
   public void next() {
      int index = this.index + 1;
      if (index >= this.data.size()) {
         index = 0;
      }

      this.select(index, true);
   }

   @Override
   public void previous() {
      int index = this.index - 1;
      if (index < 0) {
         index = this.data.size() - 1;
      }

      this.select(index, true);
   }

   @Override
   public int index() {
      return this.index;
   }
}
