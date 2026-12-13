package dev.isxander.controlify.platform.client;

import java.util.List;
import net.minecraft.world.item.CreativeModeTab;

public interface CreativeTabHelper {
   void setCurrentPage(int page);

   int getCurrentPage();

   int getPageCount();

   List<CreativeModeTab> getTabsForPage(int page);

   CreativeModeTab getSelectedTab();

   void setSelectedTab(CreativeModeTab tab);
}
