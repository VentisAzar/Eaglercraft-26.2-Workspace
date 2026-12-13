package dev.isxander.controlify.neoforge.platform.client;

import dev.isxander.controlify.neoforge.mixins.CreativeModeInventoryScreenAccessor;
import dev.isxander.controlify.platform.client.CreativeTabHelper;
import java.util.List;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.client.gui.CreativeTabsScreenPage;

public class NeoforgeCreativeTabHelper implements CreativeTabHelper {
   private final CreativeModeInventoryScreen screen;

   public NeoforgeCreativeTabHelper(CreativeModeInventoryScreen screen) {
      this.screen = screen;
   }

   @Override
   public void setCurrentPage(int page) {
      this.screen.setCurrentPage(this.getPages().get(page));
   }

   @Override
   public int getCurrentPage() {
      return this.getPages().indexOf(this.screen.getCurrentPage());
   }

   @Override
   public int getPageCount() {
      return this.getPages().size();
   }

   @Override
   public List<CreativeModeTab> getTabsForPage(int page) {
      return this.screen.getCurrentPage().getVisibleTabs();
   }

   @Override
   public CreativeModeTab getSelectedTab() {
      return CreativeModeInventoryScreenAccessor.getSelectedTab();
   }

   @Override
   public void setSelectedTab(CreativeModeTab tab) {
      ((CreativeModeInventoryScreenAccessor)this.screen).invokeSelectTab(tab);
   }

   private List<CreativeTabsScreenPage> getPages() {
      return ((CreativeModeInventoryScreenAccessor)this.screen).getPages();
   }
}
