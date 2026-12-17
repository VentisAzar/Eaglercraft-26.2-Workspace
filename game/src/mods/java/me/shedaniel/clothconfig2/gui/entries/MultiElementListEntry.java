package me.shedaniel.clothconfig2.gui.entries;

import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import me.shedaniel.clothconfig2.CCTextures;
import me.shedaniel.clothconfig2.api.AbstractConfigEntry;
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;
import me.shedaniel.clothconfig2.api.ReferenceProvider;
import me.shedaniel.clothconfig2.api.Expandable;
import me.shedaniel.math.Rectangle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarratableEntry.NarrationPriority;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import org.jetbrains.annotations.ApiStatus.Internal;

public class MultiElementListEntry<T> extends TooltipListEntry<T> implements Expandable {
   private final T object;
   private final List<AbstractConfigListEntry<?>> entries;
   private final MultiElementListEntry<T>.CategoryLabelWidget widget;
   private final List<Object> children;
   private boolean expanded;

   @Internal
   public MultiElementListEntry(Component categoryName, T object, List<AbstractConfigListEntry<?>> entries, boolean defaultExpanded) {
      super(categoryName, null);
      this.object = object;
      this.entries = entries;
      this.expanded = defaultExpanded;
      this.widget = new MultiElementListEntry.CategoryLabelWidget();
      this.children = Lists.newArrayList(new Object[]{this.widget});
      this.children.addAll(entries);
      this.setReferenceProviderEntries((List<ReferenceProvider<?>>)(List<?>)entries);
   }

   @Override
   public boolean isRequiresRestart() {
      for (AbstractConfigListEntry<?> entry : this.entries) {
         if (entry.isRequiresRestart()) {
            return true;
         }
      }

      return false;
   }

   @Override
   public boolean isEdited() {
      for (AbstractConfigListEntry<?> entry : this.entries) {
         if (entry.isEdited()) {
            return true;
         }
      }

      return false;
   }

   @Override
   public Iterator<String> getSearchTags() {
      return Iterators.concat(super.getSearchTags(), Iterators.concat(this.entries.stream().map(AbstractConfigEntry::getSearchTags).iterator()));
   }

   @Override
   public void setRequiresRestart(boolean requiresRestart) {
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
      return super.mouseClicked(event, doubleClick);
   }

   public Component getCategoryName() {
      return this.getFieldName();
   }

   @Override
   public T getValue() {
      return this.object;
   }

   @Override
   public Optional<T> getDefaultValue() {
      return Optional.empty();
   }

   @Override
   public void extractRenderState(
      GuiGraphicsExtractor graphics, int index, int y, int x, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean isHovered, float delta
   ) {
      super.extractRenderState(graphics, index, y, x, entryWidth, entryHeight, mouseX, mouseY, isHovered, delta);
      boolean insideWidget = this.widget.rectangle.contains(mouseX, mouseY);
      graphics.blit(
         RenderPipelines.GUI_TEXTURED,
         CCTextures.CONFIG,
         x - 15,
         y + 5,
         24.0F,
         (this.isEnabled() ? (insideWidget ? 18 : 0) : 36) + (this.isExpanded() ? 9 : 0),
         9,
         9,
         256,
         256
      );
      graphics.text(Minecraft.getInstance().font, this.getDisplayedFieldName().getVisualOrderText(), x, y + 6, insideWidget ? -1638890 : -1);

      for (AbstractConfigListEntry entry : this.entries) {
         entry.setParent(this.getParent());
         entry.setScreen(this.getConfigScreen());
      }

      if (this.isExpanded()) {
         int yy = y + 24;

         for (AbstractConfigListEntry<?> entry : this.entries) {
            entry.setBounds(new Rectangle(x, yy, entryWidth, entry.getItemHeight()));
            entry.extractRenderState(graphics, -1, yy, x + 14, entryWidth - 14, entry.getItemHeight(), mouseX, mouseY, isHovered, delta);
            yy += entry.getItemHeight();
            yy += Math.max(0, entry.getMorePossibleHeight());
         }
      } else {
         for (AbstractConfigListEntry<?> entry : this.entries) {
            entry.setBounds(new Rectangle());
         }
      }
   }

   @Override
   public boolean isMouseOver(double mouseX, double mouseY) {
      if (super.isMouseOver(mouseX, mouseY)) {
         return true;
      }

      if (this.isExpanded()) {
         for (AbstractConfigListEntry<?> entry : this.entries) {
            if (entry.isMouseOver(mouseX, mouseY)) {
               return true;
            }
         }
      }

      return false;
   }

   @Override
   public Rectangle getEntryArea(int x, int y, int entryWidth, int entryHeight) {
      this.widget.rectangle.x = x - 15;
      this.widget.rectangle.y = y;
      this.widget.rectangle.width = entryWidth + 15;
      this.widget.rectangle.height = 24;
      return new Rectangle(this.getParent().left, y, this.getParent().right - this.getParent().left, 20);
   }

   @Override
   public int getItemHeight() {
      if (!this.isExpanded()) {
         return 24;
      }

      int i = 24;

      for (AbstractConfigListEntry<?> entry : this.entries) {
         i += entry.getItemHeight();
      }

      return i;
   }

   @Override
   public void updateSelected(boolean isSelected) {
      for (AbstractConfigListEntry<?> entry : this.entries) {
         entry.updateSelected(this.isExpanded() && isSelected && this.getFocused() == entry);
      }
   }

   @Override
   public int getInitialReferenceOffset() {
      return 24;
   }

   @Override
   public void lateRender(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
      if (this.isExpanded()) {
         for (AbstractConfigListEntry<?> entry : this.entries) {
            entry.lateRender(graphics, mouseX, mouseY, delta);
         }
      }
   }

   @Override
   public int getMorePossibleHeight() {
      if (!this.isExpanded()) {
         return -1;
      }

      List<Integer> list = new ArrayList<>();
      int i = 24;

      for (AbstractConfigListEntry<?> entry : this.entries) {
         i += entry.getItemHeight();
         if (entry.getMorePossibleHeight() >= 0) {
            list.add(i + entry.getMorePossibleHeight());
         }
      }

      list.add(i);
      return list.stream().max(Integer::compare).orElse(0) - this.getItemHeight();
   }

   public List<? extends GuiEventListener> children() {
      return this.isExpanded() ? (List<? extends GuiEventListener>)(List<?>)this.children : Collections.singletonList(this.widget);
   }

   @Override
   public List<? extends NarratableEntry> narratables() {
      return this.isExpanded() ? (List<? extends NarratableEntry>)(List<?>)this.children : Collections.singletonList(this.widget);
   }

   @Override
   public void save() {
      this.entries.forEach(AbstractConfigEntry::save);
   }

   @Override
   public Optional<Component> getError() {
      List<Component> errors = this.entries
         .stream()
         .map(AbstractConfigEntry::getConfigError)
         .filter(Optional::isPresent)
         .map(Optional::get)
         .collect(Collectors.toList());
      return errors.size() > 1 ? Optional.of(Component.translatable("text.cloth-config.multi_error")) : errors.stream().findFirst();
   }

   @Override
   public boolean isExpanded() {
      return this.expanded && this.isEnabled();
   }

   @Override
   public void setExpanded(boolean expanded) {
      this.expanded = expanded;
   }

   public class CategoryLabelWidget implements GuiEventListener, NarratableEntry {
      private final Rectangle rectangle = new Rectangle();
      private boolean isHovered;

      public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
         if (MultiElementListEntry.this.isEnabled() && this.rectangle.contains(event.x(), event.y())) {
            MultiElementListEntry.this.setExpanded(!MultiElementListEntry.this.expanded);
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            return this.isHovered = true;
         } else {
            return this.isHovered = false;
         }
      }

      public void setFocused(boolean bl) {
      }

      public boolean isFocused() {
         return false;
      }

      public NarrationPriority narrationPriority() {
         return this.isHovered ? NarrationPriority.HOVERED : NarrationPriority.NONE;
      }

      public void updateNarration(NarrationElementOutput narrationElementOutput) {
         narrationElementOutput.add(NarratedElementType.TITLE, MultiElementListEntry.this.getFieldName());
      }
   }
}
