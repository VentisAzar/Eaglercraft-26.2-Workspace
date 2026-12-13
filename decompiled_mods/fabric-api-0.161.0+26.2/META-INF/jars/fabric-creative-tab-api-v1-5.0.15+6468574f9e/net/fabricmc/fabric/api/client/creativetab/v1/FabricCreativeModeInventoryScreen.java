package net.fabricmc.fabric.api.client.creativetab.v1;

import java.util.List;
import net.minecraft.world.item.CreativeModeTab;

public interface FabricCreativeModeInventoryScreen {
   default boolean switchToPage(int page) {
      throw new AssertionError("Implemented by mixin");
   }

   default boolean switchToNextPage() {
      return this.switchToPage(this.getCurrentPage() + 1);
   }

   default boolean switchToPreviousPage() {
      return this.switchToPage(this.getCurrentPage() - 1);
   }

   default int getCurrentPage() {
      throw new AssertionError("Implemented by mixin");
   }

   default int getPageCount() {
      throw new AssertionError("Implemented by mixin");
   }

   default List<CreativeModeTab> getTabsOnPage(int page) {
      throw new AssertionError("Implemented by mixin");
   }

   default int getPage(CreativeModeTab creativeModeTab) {
      throw new AssertionError("Implemented by mixin");
   }

   default boolean hasAdditionalPages() {
      throw new AssertionError("Implemented by mixin");
   }

   default CreativeModeTab getSelectedTab() {
      throw new AssertionError("Implemented by mixin");
   }

   default boolean setSelectedTab(CreativeModeTab creativeModeTab) {
      throw new AssertionError("Implemented by mixin");
   }
}
