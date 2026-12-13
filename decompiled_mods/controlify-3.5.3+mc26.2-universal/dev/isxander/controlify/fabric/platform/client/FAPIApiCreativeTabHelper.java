package dev.isxander.controlify.fabric.platform.client;

import dev.isxander.controlify.platform.client.CreativeTabHelper;
import java.util.List;
import net.fabricmc.fabric.api.client.creativetab.v1.FabricCreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.item.CreativeModeTab;

public class FAPIApiCreativeTabHelper implements CreativeTabHelper {
   private final FabricCreativeModeInventoryScreen screen;

   public FAPIApiCreativeTabHelper(CreativeModeInventoryScreen screen) {
      this.screen = (FabricCreativeModeInventoryScreen)screen;
   }

   @Override
   public void setCurrentPage(int page) {
      this.screen.switchToPage(page);
   }

   @Override
   public int getCurrentPage() {
      return this.screen.getCurrentPage();
   }

   @Override
   public int getPageCount() {
      return this.screen.getPageCount();
   }

   @Override
   public List<CreativeModeTab> getTabsForPage(int page) {
      return this.screen.getTabsOnPage(page);
   }

   @Override
   public CreativeModeTab getSelectedTab() {
      return this.screen.getSelectedTab();
   }

   @Override
   public void setSelectedTab(CreativeModeTab tab) {
      this.screen.setSelectedTab(tab);
   }
}
