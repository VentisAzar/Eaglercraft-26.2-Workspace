package me.shedaniel.clothconfig2.gui.entries;

import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;

public abstract class BaseListCell extends AbstractContainerEventHandler implements NarratableEntry {
   private Supplier<Optional<Component>> errorSupplier;

   public final int getPreferredTextColor() {
      return this.getConfigError().isPresent() ? -43691 : -2039584;
   }

   public final Optional<Component> getConfigError() {
      return this.errorSupplier != null && this.errorSupplier.get().isPresent() ? this.errorSupplier.get() : this.getError();
   }

   public void setErrorSupplier(Supplier<Optional<Component>> errorSupplier) {
      this.errorSupplier = errorSupplier;
   }

   public abstract Optional<Component> getError();

   public abstract int getCellHeight();

   public abstract void extractRenderState(
      GuiGraphicsExtractor var1, int var2, int var3, int var4, int var5, int var6, int var7, int var8, boolean var9, float var10
   );

   public void updateBounds(boolean expanded, int x, int y, int entryWidth, int entryHeight) {
   }

   public void updateSelected(boolean isSelected) {
   }

   public boolean isRequiresRestart() {
      return false;
   }

   public boolean isEdited() {
      return this.getConfigError().isPresent();
   }

   public void onAdd() {
   }

   public void onDelete() {
   }
}
