package dev.isxander.controlify.compatibility.yacl.screenop;

import dev.isxander.controlify.bindings.ControlifyBindings;
import dev.isxander.controlify.compatibility.yacl.mixins.YACLScreenCategoryTabAccessor;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.screenop.ScreenProcessor;
import dev.isxander.yacl3.gui.OptionListWidget;
import dev.isxander.yacl3.gui.WidgetAndType;
import dev.isxander.yacl3.gui.YACLScreen;
import dev.isxander.yacl3.gui.OptionListWidget.Entry;
import dev.isxander.yacl3.gui.YACLScreen.CategoryTab;
import net.minecraft.client.gui.components.events.GuiEventListener;

public class YACLScreenProcessor extends ScreenProcessor<YACLScreen> {
   public YACLScreenProcessor(YACLScreen screen) {
      super(screen);
   }

   @Override
   protected void handleButtons(ControllerEntity controller) {
      if (ControlifyBindings.GUI_ABSTRACT_ACTION_1.on(controller).justPressed()) {
         if (this.screen.tabManager.getCurrentTab() instanceof CategoryTab categoryTab) {
            ((YACLScreenCategoryTabAccessor)categoryTab).getSaveFinishedButton().onPress(null);
         }

         playClackSound();
      }

      super.handleButtons(controller);
   }

   @Override
   protected void onTabChanged(ControllerEntity controller) {
      if (this.screen.tabManager.getCurrentTab() instanceof CategoryTab categoryTab) {
         WidgetAndType<OptionListWidget> optionListHolder = ((YACLScreenCategoryTabAccessor)categoryTab).getOptionList();
         OptionListWidget optionList = (OptionListWidget)optionListHolder.getType();
         optionList.setScrollAmount(0.0);
         this.screen.setFocused(optionListHolder.getWidget());
         if (optionList.children().isEmpty()) {
            return;
         }

         for (Entry entry : optionList.children()) {
            entry.setFocused(false);
            entry.setFocused(null);
         }

         Entry firstEntry = (Entry)optionList.children().get(0);
         optionList.setFocused(firstEntry);
         firstEntry.setFocused((GuiEventListener)firstEntry.children().get(0));
      }
   }
}
