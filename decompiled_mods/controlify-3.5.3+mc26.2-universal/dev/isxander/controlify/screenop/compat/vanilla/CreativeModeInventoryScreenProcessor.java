package dev.isxander.controlify.screenop.compat.vanilla;

import dev.isxander.controlify.Controlify;
import dev.isxander.controlify.bindings.ControlifyBindings;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.platform.client.CreativeTabHelper;
import dev.isxander.controlify.platform.client.PlatformClientUtil;
import dev.isxander.controlify.virtualmouse.VirtualMouseHandler;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;

public class CreativeModeInventoryScreenProcessor extends AbstractContainerScreenProcessor<CreativeModeInventoryScreen> {
   private final CreativeTabHelper tabHelper;

   public CreativeModeInventoryScreenProcessor(
      CreativeModeInventoryScreen screen,
      Supplier<Slot> hoveredSlot,
      AbstractContainerScreenProcessor.ClickSlotFunction clickSlotFunction,
      Predicate<ControllerEntity> itemSlotAction
   ) {
      super(screen, hoveredSlot, clickSlotFunction, itemSlotAction);
      this.tabHelper = PlatformClientUtil.createCreativeTabHelper(screen);
   }

   @Override
   public void onWidgetRebuild() {
      super.onWidgetRebuild();
      Controlify.instance().virtualMouseHandler().snapToClosestPoint();
   }

   @Override
   protected void handleScreenVMouse(ControllerEntity controller, VirtualMouseHandler vmouse) {
      List<CreativeModeTab> tabs = this.tabHelper.getTabsForPage(this.tabHelper.getCurrentPage());
      if (ControlifyBindings.GUI_NEXT_TAB.on(controller).justPressed()) {
         int newIndex = tabs.indexOf(this.tabHelper.getSelectedTab()) + 1;
         if (newIndex >= tabs.size()) {
            newIndex = 0;
            int newPage = this.tabHelper.getCurrentPage() + 1;
            if (newPage >= this.tabHelper.getPageCount()) {
               newPage = 0;
            }

            this.tabHelper.setCurrentPage(newPage);
            tabs = this.tabHelper.getTabsForPage(newPage);
         }

         this.tabHelper.setSelectedTab(tabs.get(newIndex));
      }

      if (ControlifyBindings.GUI_PREV_TAB.on(controller).justPressed()) {
         int newIndex = tabs.indexOf(this.tabHelper.getSelectedTab()) - 1;
         if (newIndex < 0) {
            int newPage = this.tabHelper.getCurrentPage() - 1;
            if (newPage < 0) {
               newPage = this.tabHelper.getPageCount() - 1;
            }

            this.tabHelper.setCurrentPage(newPage);
            tabs = this.tabHelper.getTabsForPage(newPage);
            newIndex = tabs.size() - 1;
         }

         this.tabHelper.setSelectedTab(tabs.get(newIndex));
      }

      super.handleScreenVMouse(controller, vmouse);
   }
}
