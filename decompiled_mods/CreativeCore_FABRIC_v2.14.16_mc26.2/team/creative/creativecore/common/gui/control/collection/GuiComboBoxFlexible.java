package team.creative.creativecore.common.gui.control.collection;

import java.util.function.Function;
import net.minecraft.network.chat.Component;
import team.creative.creativecore.common.gui.IGuiParent;
import team.creative.creativecore.common.util.text.TextMapBuilder;

public class GuiComboBoxFlexible<K> extends GuiComboBox<K> {
   public GuiComboBoxFlexible(IGuiParent parent, String name, TextMapBuilder<K> lines, Function<K, Component> function) {
      super(parent, name, lines);
      if (this.dist() != null) {
         this.dist().init(function);
      }
   }

   public GuiComboBoxFlexible.GuiComboBoxFlexibleDist<K> dist() {
      return (GuiComboBoxFlexible.GuiComboBoxFlexibleDist<K>)super.dist();
   }

   public void forceSelect(K key) {
      if (this.dist() != null) {
         this.dist().forceSelect(key, true);
      }
   }

   public interface GuiComboBoxFlexibleDist<K> extends GuiComboBox.GuiComboBoxDist<K> {
      void init(Function<K, Component> var1);

      void forceSelect(K var1, boolean var2);
   }
}
