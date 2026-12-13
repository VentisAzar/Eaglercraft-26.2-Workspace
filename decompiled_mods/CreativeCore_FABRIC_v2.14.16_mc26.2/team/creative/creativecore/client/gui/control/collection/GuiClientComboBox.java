package team.creative.creativecore.client.gui.control.collection;

import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import team.creative.creativecore.client.gui.control.simple.GuiClientLabel;
import team.creative.creativecore.client.gui.extension.GuiExtensionCreator;
import team.creative.creativecore.client.render.text.CompiledText;
import team.creative.creativecore.common.gui.Align;
import team.creative.creativecore.common.gui.control.collection.GuiComboBox;
import team.creative.creativecore.common.gui.control.collection.GuiComboBoxExtension;
import team.creative.creativecore.common.gui.event.GuiControlChangedEvent;
import team.creative.creativecore.common.gui.style.ControlFormatting;
import team.creative.creativecore.common.util.text.IComponentMap;
import team.creative.creativecore.common.util.type.list.TupleList;

public class GuiClientComboBox<T extends GuiComboBox<K>, K> extends GuiClientLabel<T> implements GuiComboBox.GuiComboBoxDist<K> {
   protected GuiExtensionCreator<GuiClientComboBox<T, K>, GuiComboBoxExtension> ex = new GuiExtensionCreator<>(this);
   protected TupleList<K, CompiledText> data;
   private int index;
   private K selected;
   private boolean searchbar;
   private GuiExtensionCreator.ExtensionDirection direction = GuiExtensionCreator.ExtensionDirection.BELOW_OR_ABOVE;

   public GuiClientComboBox(T control) {
      super(control);
   }

   @Override
   public boolean hasSearchbar() {
      return this.searchbar;
   }

   protected void updateDisplay() {
      if (this.index >= 0 && this.index < this.data.size()) {
         this.text = (CompiledText)this.data.get(this.index).value;
      } else {
         this.text = CompiledText.EMPTY;
      }
   }

   @Override
   public void setSearchbar(boolean searchbar) {
      this.searchbar = searchbar;
   }

   @Override
   public void setDirection(GuiExtensionCreator.ExtensionDirection direction) {
      this.direction = direction;
   }

   @Override
   public void set(IComponentMap<K> builder, boolean notify) {
      this.data = builder.build();
      this.select(this.index, false);

      for (CompiledText text : this.data.values()) {
         text.setAlign(Align.CENTER);
      }

      this.updateDisplay();
      if (notify) {
         this.raiseEvent(new GuiControlChangedEvent(this.control));
      }
   }

   @Nullable
   @Override
   public K selected() {
      return this.selected;
   }

   @Override
   public K selected(K defaultValue) {
      K s = this.selected();
      return s != null ? s : defaultValue;
   }

   @Override
   public void select(int index, boolean notify) {
      this.index = Mth.clamp(index, 0, this.data.size() - 1);
      if (!this.data.isEmpty()) {
         this.selected = this.data.get(this.index).key;
      } else {
         this.selected = null;
      }

      this.updateDisplay();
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
   public int selectedIndex() {
      return this.index;
   }

   @Override
   public void flowX(int width, int preferred) {
      for (CompiledText text : this.data.values()) {
         text.setDimension(width, Integer.MAX_VALUE);
      }
   }

   @Override
   public void flowY(int width, int height, int preferred) {
      for (CompiledText text : this.data.values()) {
         text.setMaxHeight(height);
      }
   }

   @Override
   public int preferredWidth(int availableWidth) {
      int width = 0;

      for (CompiledText text : this.data.values()) {
         width = Math.max(width, text.getTotalWidth() + 3);
      }

      return width;
   }

   @Override
   public int preferredHeight(int width, int availableHeight) {
      int height = 0;

      for (CompiledText text : this.data.values()) {
         height = Math.max(height, text.getTotalHeight());
      }

      return height;
   }

   @Override
   public boolean mouseClicked(double x, double y, MouseButtonInfo info) {
      this.ex.toggle(this::createBox, this.direction);
      this.playSound(SoundEvents.UI_BUTTON_CLICK);
      return true;
   }

   @Override
   protected ControlFormatting defaultFormatting() {
      return ControlFormatting.CLICKABLE;
   }

   protected GuiComboBoxExtension createBox(GuiExtensionCreator<GuiClientComboBox<T, K>, GuiComboBoxExtension> creator) {
      GuiComboBoxExtension extension = new GuiComboBoxExtension(this.control.getParent(), this.control.name + "extension");
      ((GuiClientComboBoxExtension)extension.dist()).init(creator);
      return extension;
   }

   @Override
   public void looseFocus() {
      if (this.ex.checkShouldClose()) {
         this.ex.close();
      }
   }

   public Iterable<CompiledText> lines() {
      return this.data.values();
   }
}
