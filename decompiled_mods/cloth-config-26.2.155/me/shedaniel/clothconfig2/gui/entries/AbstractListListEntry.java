package me.shedaniel.clothconfig2.gui.entries;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import me.shedaniel.math.Rectangle;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

public abstract class AbstractListListEntry<T, C extends AbstractListListEntry.AbstractListCell<T, C, SELF>, SELF extends AbstractListListEntry<T, C, SELF>>
   extends BaseListEntry<T, C, SELF> {
   protected final BiFunction<T, SELF, C> createNewCell;
   protected Function<T, Optional<Component>> cellErrorSupplier;
   protected List<T> original;

   @Internal
   public AbstractListListEntry(
      Component fieldName,
      List<T> value,
      boolean defaultExpanded,
      Supplier<Optional<Component[]>> tooltipSupplier,
      Consumer<List<T>> saveConsumer,
      Supplier<List<T>> defaultValue,
      Component resetButtonKey,
      boolean requiresRestart,
      boolean deleteButtonEnabled,
      boolean insertInFront,
      BiFunction<T, SELF, C> createNewCell
   ) {
      super(
         fieldName,
         tooltipSupplier,
         defaultValue,
         abstractListListEntry -> createNewCell.apply(null, abstractListListEntry),
         saveConsumer,
         resetButtonKey,
         requiresRestart,
         deleteButtonEnabled,
         insertInFront
      );
      this.createNewCell = createNewCell;
      this.original = new ArrayList<>(value);

      for (T f : value) {
         this.cells.add(createNewCell.apply(f, this.self()));
      }

      this.widgets.addAll(this.cells);
      this.setExpanded(defaultExpanded);
   }

   public Function<T, Optional<Component>> getCellErrorSupplier() {
      return this.cellErrorSupplier;
   }

   public void setCellErrorSupplier(Function<T, Optional<Component>> cellErrorSupplier) {
      this.cellErrorSupplier = cellErrorSupplier;
   }

   public List<T> getValue() {
      return this.cells.stream().map(AbstractListListEntry.AbstractListCell::getValue).collect(Collectors.toList());
   }

   protected C getFromValue(T value) {
      return this.createNewCell.apply(value, this.self());
   }

   @Override
   public boolean isEdited() {
      if (super.isEdited()) {
         return true;
      }

      List<T> value = this.getValue();
      if (value.size() != this.original.size()) {
         return true;
      }

      for (int i = 0; i < value.size(); i++) {
         if (!Objects.equals(value.get(i), this.original.get(i))) {
            return true;
         }
      }

      return false;
   }

   @Internal
   public abstract static class AbstractListCell<T, SELF extends AbstractListListEntry.AbstractListCell<T, SELF, OUTER_SELF>, OUTER_SELF extends AbstractListListEntry<T, SELF, OUTER_SELF>>
      extends BaseListCell {
      protected final OUTER_SELF listListEntry;
      protected final Rectangle cellBounds = new Rectangle();

      public AbstractListCell(@Nullable T value, OUTER_SELF listListEntry) {
         this.listListEntry = listListEntry;
         this.setErrorSupplier(() -> Optional.ofNullable(listListEntry.cellErrorSupplier).flatMap(cellErrorFn -> cellErrorFn.apply(this.getValue())));
      }

      public abstract T getValue();

      @Override
      public void updateBounds(boolean expanded, int x, int y, int entryWidth, int entryHeight) {
         if (expanded) {
            this.cellBounds.setBounds(x, y, entryWidth, entryHeight);
         } else {
            this.cellBounds.setBounds(0, 0, 0, 0);
         }
      }

      public boolean isMouseOver(double mouseX, double mouseY) {
         return this.cellBounds.contains(mouseX, mouseY);
      }
   }
}
