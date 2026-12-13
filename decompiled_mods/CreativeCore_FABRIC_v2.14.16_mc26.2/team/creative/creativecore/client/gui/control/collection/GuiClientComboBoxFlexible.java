package team.creative.creativecore.client.gui.control.collection;

import java.util.function.Function;
import net.minecraft.network.chat.Component;
import team.creative.creativecore.client.render.text.CompiledText;
import team.creative.creativecore.common.gui.control.collection.GuiComboBoxFlexible;
import team.creative.creativecore.common.gui.event.GuiControlChangedEvent;

public class GuiClientComboBoxFlexible<T extends GuiComboBoxFlexible<K>, K>
   extends GuiClientComboBox<T, K>
   implements GuiComboBoxFlexible.GuiComboBoxFlexibleDist<K> {
   protected K forced;
   protected Function<K, Component> function;

   public GuiClientComboBoxFlexible(T control) {
      super(control);
   }

   @Override
   public void init(Function<K, Component> function) {
      this.function = function;
   }

   @Override
   protected void updateDisplay() {
      if (this.forced != null) {
         this.text = CompiledText.createAnySize();
         this.text.setText(this.function.apply(this.forced));
      } else {
         super.updateDisplay();
      }
   }

   @Override
   public void forceSelect(K key, boolean notify) {
      int index = this.indexOf(key);
      if (index == -1) {
         this.forced = key;
         this.updateDisplay();
         if (notify) {
            this.raiseEvent(new GuiControlChangedEvent(this.control));
         }
      } else {
         this.select(index, notify);
      }
   }

   @Override
   public void select(int index, boolean notify) {
      this.forced = null;
      super.select(index, notify);
   }

   @Override
   public K selected() {
      return this.forced != null ? this.forced : super.selected();
   }
}
