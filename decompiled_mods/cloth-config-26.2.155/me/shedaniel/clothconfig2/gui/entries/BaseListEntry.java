package me.shedaniel.clothconfig2.gui.entries;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import me.shedaniel.clothconfig2.api.Expandable;
import me.shedaniel.clothconfig2.api.ReferenceProvider;
import me.shedaniel.math.Rectangle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

public abstract class BaseListEntry<T, C extends BaseListCell, SELF extends BaseListEntry<T, C, SELF>> extends TooltipListEntry<List<T>> implements Expandable {
   protected static final Identifier CONFIG_TEX = Identifier.fromNamespaceAndPath("cloth-config2", "textures/gui/cloth_config.png");
   @NotNull
   protected final List<C> cells;
   @NotNull
   protected final List<GuiEventListener> widgets;
   @NotNull
   protected final List<NarratableEntry> narratables;
   protected boolean expanded;
   protected boolean insertButtonEnabled = true;
   protected boolean deleteButtonEnabled;
   protected boolean insertInFront;
   protected BaseListEntry<T, C, SELF>.ListLabelWidget labelWidget;
   protected AbstractWidget resetWidget;
   @NotNull
   protected Function<SELF, C> createNewInstance;
   @NotNull
   protected Supplier<List<T>> defaultValue;
   @Nullable
   protected Component addTooltip = Component.translatable("text.cloth-config.list.add");
   @Nullable
   protected Component removeTooltip = Component.translatable("text.cloth-config.list.remove");

   @Internal
   public BaseListEntry(
      @NotNull Component fieldName,
      @Nullable Supplier<Optional<Component[]>> tooltipSupplier,
      @Nullable Supplier<List<T>> defaultValue,
      @NotNull Function<SELF, C> createNewInstance,
      @Nullable Consumer<List<T>> saveConsumer,
      Component resetButtonKey
   ) {
      this(fieldName, tooltipSupplier, defaultValue, createNewInstance, saveConsumer, resetButtonKey, false);
   }

   @Internal
   public BaseListEntry(
      @NotNull Component fieldName,
      @Nullable Supplier<Optional<Component[]>> tooltipSupplier,
      @Nullable Supplier<List<T>> defaultValue,
      @NotNull Function<SELF, C> createNewInstance,
      @Nullable Consumer<List<T>> saveConsumer,
      Component resetButtonKey,
      boolean requiresRestart
   ) {
      this(fieldName, tooltipSupplier, defaultValue, createNewInstance, saveConsumer, resetButtonKey, requiresRestart, true, true);
   }

   @Internal
   public BaseListEntry(
      @NotNull Component fieldName,
      @Nullable Supplier<Optional<Component[]>> tooltipSupplier,
      @Nullable Supplier<List<T>> defaultValue,
      @NotNull Function<SELF, C> createNewInstance,
      @Nullable Consumer<List<T>> saveConsumer,
      Component resetButtonKey,
      boolean requiresRestart,
      boolean deleteButtonEnabled,
      boolean insertInFront
   ) {
      super(fieldName, tooltipSupplier, requiresRestart);
      this.deleteButtonEnabled = deleteButtonEnabled;
      this.insertInFront = insertInFront;
      this.cells = Lists.newArrayList();
      this.labelWidget = new BaseListEntry.ListLabelWidget();
      this.widgets = Lists.newArrayList(new GuiEventListener[]{this.labelWidget});
      this.narratables = Lists.newArrayList();
      this.resetWidget = Button.builder(resetButtonKey, widget -> {
         this.widgets.removeAll(this.cells);
         this.narratables.removeAll(this.cells);

         for (C cell : this.cells) {
            cell.onDelete();
         }

         this.cells.clear();
         defaultValue.get().stream().map(this::getFromValue).forEach(this.cells::add);

         for (C cell : this.cells) {
            cell.onAdd();
         }

         this.widgets.addAll(this.cells);
         this.narratables.addAll(this.cells);
      }).bounds(0, 0, Minecraft.getInstance().font.width(resetButtonKey) + 6, 20).build();
      this.widgets.add(this.resetWidget);
      this.narratables.add(this.resetWidget);
      this.saveCallback = saveConsumer;
      this.createNewInstance = createNewInstance;
      this.defaultValue = defaultValue;
   }

   @Override
   public boolean isExpanded() {
      return this.expanded && this.isEnabled();
   }

   @Override
   public void setExpanded(boolean expanded) {
      this.expanded = expanded;
   }

   @Override
   public boolean isEdited() {
      return super.isEdited() ? true : this.cells.stream().anyMatch(BaseListCell::isEdited);
   }

   public boolean isMatchDefault() {
      Optional<List<T>> defaultValueOptional = this.getDefaultValue();
      if (defaultValueOptional.isPresent()) {
         List<T> value = this.getValue();
         List<T> defaultValue = defaultValueOptional.get();
         if (value.size() != defaultValue.size()) {
            return false;
         }

         for (int i = 0; i < value.size(); i++) {
            if (!Objects.equals(value.get(i), defaultValue.get(i))) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean isRequiresRestart() {
      return this.cells.stream().anyMatch(BaseListCell::isRequiresRestart);
   }

   @Override
   public void setRequiresRestart(boolean requiresRestart) {
   }

   public abstract SELF self();

   public boolean isDeleteButtonEnabled() {
      return this.deleteButtonEnabled && this.isEnabled();
   }

   public boolean isInsertButtonEnabled() {
      return this.insertButtonEnabled && this.isEnabled();
   }

   public void setDeleteButtonEnabled(boolean deleteButtonEnabled) {
      this.deleteButtonEnabled = deleteButtonEnabled;
   }

   public void setInsertButtonEnabled(boolean insertButtonEnabled) {
      this.insertButtonEnabled = insertButtonEnabled;
   }

   protected abstract C getFromValue(T var1);

   @NotNull
   public Function<SELF, C> getCreateNewInstance() {
      return this.createNewInstance;
   }

   public void setCreateNewInstance(@NotNull Function<SELF, C> createNewInstance) {
      this.createNewInstance = createNewInstance;
   }

   @Nullable
   public Component getAddTooltip() {
      return this.addTooltip;
   }

   public void setAddTooltip(@Nullable Component addTooltip) {
      this.addTooltip = addTooltip;
   }

   @Nullable
   public Component getRemoveTooltip() {
      return this.removeTooltip;
   }

   public void setRemoveTooltip(@Nullable Component removeTooltip) {
      this.removeTooltip = removeTooltip;
   }

   @Override
   public Optional<List<T>> getDefaultValue() {
      return this.defaultValue == null ? Optional.empty() : Optional.ofNullable(this.defaultValue.get());
   }

   @Override
   public int getItemHeight() {
      if (!this.isExpanded()) {
         return 24;
      }

      int i = 24;

      for (BaseListCell entry : this.cells) {
         i += entry.getCellHeight();
      }

      return i;
   }

   public List<? extends GuiEventListener> children() {
      if (!this.isExpanded()) {
         List<GuiEventListener> elements = new ArrayList<>(this.widgets);
         elements.removeAll(this.cells);
         return elements;
      } else {
         return this.widgets;
      }
   }

   @Override
   public List<? extends NarratableEntry> narratables() {
      return this.narratables;
   }

   @Override
   public Optional<Component> getError() {
      List<Component> errors = this.cells
         .stream()
         .map(BaseListCell::getConfigError)
         .filter(Optional::isPresent)
         .map(Optional::get)
         .collect(Collectors.toList());
      return errors.size() > 1 ? Optional.of(Component.translatable("text.cloth-config.multi_error")) : errors.stream().findFirst();
   }

   @Override
   public void save() {
      for (C cell : this.cells) {
         if (cell instanceof ReferenceProvider) {
            ((ReferenceProvider)cell).provideReferenceEntry().save();
         }
      }

      super.save();
   }

   @Override
   public Rectangle getEntryArea(int x, int y, int entryWidth, int entryHeight) {
      this.labelWidget.rectangle.x = x - 15;
      this.labelWidget.rectangle.y = y;
      this.labelWidget.rectangle.width = entryWidth + 15;
      this.labelWidget.rectangle.height = 24;
      return new Rectangle(this.getParent().left, y, this.getParent().right - this.getParent().left, 20);
   }

   protected boolean isInsideCreateNew(double mouseX, double mouseY) {
      return this.isInsertButtonEnabled()
         && mouseX >= this.labelWidget.rectangle.x + 12
         && mouseY >= this.labelWidget.rectangle.y + 3
         && mouseX <= this.labelWidget.rectangle.x + 12 + 11
         && mouseY <= this.labelWidget.rectangle.y + 3 + 11;
   }

   protected boolean isInsideDelete(double mouseX, double mouseY) {
      return this.isDeleteButtonEnabled()
         && mouseX >= this.labelWidget.rectangle.x + (this.isInsertButtonEnabled() ? 25 : 12)
         && mouseY >= this.labelWidget.rectangle.y + 3
         && mouseX <= this.labelWidget.rectangle.x + (this.isInsertButtonEnabled() ? 25 : 12) + 11
         && mouseY <= this.labelWidget.rectangle.y + 3 + 11;
   }

   @Override
   public Optional<Component[]> getTooltip(int mouseX, int mouseY) {
      if (this.addTooltip != null && this.isInsideCreateNew(mouseX, mouseY)) {
         return Optional.of(new Component[]{this.addTooltip});
      } else {
         return this.removeTooltip != null && this.isInsideDelete(mouseX, mouseY)
            ? Optional.of(new Component[]{this.removeTooltip})
            : super.getTooltip(mouseX, mouseY);
      }
   }

   @Override
   public void extractRenderState(
      GuiGraphicsExtractor graphics, int index, int y, int x, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean isHovered, float delta
   ) {
      super.extractRenderState(graphics, index, y, x, entryWidth, entryHeight, mouseX, mouseY, isHovered, delta);
      BaseListCell focused = this.isExpanded() && this.getFocused() != null && this.getFocused() instanceof BaseListCell
         ? (BaseListCell)this.getFocused()
         : null;
      boolean insideLabel = this.labelWidget.rectangle.contains(mouseX, mouseY);
      boolean insideCreateNew = this.isInsideCreateNew(mouseX, mouseY);
      boolean insideDelete = this.isInsideDelete(mouseX, mouseY);
      graphics.blit(
         RenderPipelines.GUI_TEXTURED,
         CONFIG_TEX,
         x - 15,
         y + 5,
         33.0F,
         (this.isEnabled() ? (insideLabel && !insideCreateNew && !insideDelete ? 18 : 0) : 36) + (this.isExpanded() ? 9 : 0),
         9,
         9,
         256,
         256
      );
      if (this.isInsertButtonEnabled()) {
         graphics.blit(RenderPipelines.GUI_TEXTURED, CONFIG_TEX, x - 15 + 13, y + 5, 42.0F, insideCreateNew ? 9.0F : 0.0F, 9, 9, 256, 256);
      }

      if (this.isDeleteButtonEnabled()) {
         graphics.blit(
            RenderPipelines.GUI_TEXTURED,
            CONFIG_TEX,
            x - 15 + (this.isInsertButtonEnabled() ? 26 : 13),
            y + 5,
            51.0F,
            focused == null ? 0.0F : (insideDelete ? 18.0F : 9.0F),
            9,
            9,
            256,
            256
         );
      }

      this.resetWidget.setX(x + entryWidth - this.resetWidget.getWidth());
      this.resetWidget.setY(y);
      this.resetWidget.active = this.isEditable() && this.getDefaultValue().isPresent() && !this.isMatchDefault();
      this.resetWidget.extractRenderState(graphics, mouseX, mouseY, delta);
      int offset = (!this.isInsertButtonEnabled() && !this.isDeleteButtonEnabled() ? 0 : 6)
         + (this.isInsertButtonEnabled() ? 9 : 0)
         + (this.isDeleteButtonEnabled() ? 9 : 0);
      graphics.text(
         Minecraft.getInstance().font,
         this.getDisplayedFieldName().getVisualOrderText(),
         x + offset,
         y + 6,
         insideLabel && !this.resetWidget.isMouseOver(mouseX, mouseY) && !insideDelete && !insideCreateNew ? -1638890 : this.getPreferredTextColor()
      );
      if (this.isExpanded()) {
         int yy = y + 24;

         for (BaseListCell cell : this.cells) {
            cell.extractRenderState(
               graphics,
               -1,
               yy,
               x + 14,
               entryWidth - 14,
               cell.getCellHeight(),
               mouseX,
               mouseY,
               this.getParent().getFocused() != null
                  && this.getParent().getFocused().equals(this)
                  && this.getFocused() != null
                  && this.getFocused().equals(cell),
               delta
            );
            cell.updateBounds(true, x + 14, yy, entryWidth - 14, cell.getCellHeight());
            yy += cell.getCellHeight();
         }
      } else {
         int yy = y + 24;

         for (BaseListCell cell : this.cells) {
            cell.updateBounds(false, x + 14, yy, entryWidth - 14, cell.getCellHeight());
            yy += cell.getCellHeight();
         }
      }
   }

   @Override
   public void updateSelected(boolean isSelected) {
      for (C cell : this.cells) {
         cell.updateSelected(isSelected && this.getFocused() == cell && this.isExpanded());
      }
   }

   @Override
   public int getInitialReferenceOffset() {
      return 24;
   }

   public boolean insertInFront() {
      return this.insertInFront;
   }

   @Override
   public boolean isMouseOver(double mouseX, double mouseY) {
      if (super.isMouseOver(mouseX, mouseY)) {
         return true;
      }

      if (this.isExpanded()) {
         for (BaseListCell cell : this.cells) {
            if (cell.isMouseOver(mouseX, mouseY)) {
               return true;
            }
         }
      }

      return false;
   }

   public class ListLabelWidget implements GuiEventListener {
      protected Rectangle rectangle = new Rectangle();

      public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
         if (!BaseListEntry.this.isEnabled()) {
            return false;
         }

         if (BaseListEntry.this.resetWidget.isMouseOver(event.x(), event.y())) {
            return false;
         }

         if (BaseListEntry.this.isInsideCreateNew(event.x(), event.y())) {
            BaseListEntry.this.setExpanded(true);
            C cell;
            if (BaseListEntry.this.insertInFront()) {
               BaseListEntry.this.cells.add(0, cell = BaseListEntry.this.createNewInstance.apply(BaseListEntry.this.self()));
               BaseListEntry.this.widgets.add(0, cell);
            } else {
               BaseListEntry.this.cells.add(cell = BaseListEntry.this.createNewInstance.apply(BaseListEntry.this.self()));
               BaseListEntry.this.widgets.add(cell);
            }

            cell.onAdd();
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            return true;
         } else if (BaseListEntry.this.isDeleteButtonEnabled() && BaseListEntry.this.isInsideDelete(event.x(), event.y())) {
            GuiEventListener focused = BaseListEntry.this.getFocused();
            if (BaseListEntry.this.isExpanded() && focused instanceof BaseListCell) {
               ((BaseListCell)focused).onDelete();
               BaseListEntry.this.cells.remove(focused);
               BaseListEntry.this.widgets.remove(focused);
               Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            }

            return true;
         } else if (this.rectangle.contains(event.x(), event.y())) {
            BaseListEntry.this.setExpanded(!BaseListEntry.this.expanded);
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            return true;
         } else {
            return false;
         }
      }

      public void setFocused(boolean bl) {
      }

      public boolean isFocused() {
         return false;
      }

      public boolean isMouseOver(double mouseX, double mouseY) {
         return this.rectangle.contains(mouseX, mouseY) && !BaseListEntry.this.resetWidget.isMouseOver(mouseX, mouseY);
      }
   }
}
