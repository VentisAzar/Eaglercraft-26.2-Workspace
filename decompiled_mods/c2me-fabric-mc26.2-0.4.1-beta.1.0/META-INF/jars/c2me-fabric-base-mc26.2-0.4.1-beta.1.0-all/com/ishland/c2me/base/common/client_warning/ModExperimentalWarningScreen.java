package com.ishland.c2me.base.common.client_warning;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.layouts.GridLayout.RowHelper;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

public class ModExperimentalWarningScreen extends Screen {
   private final Component MESSAGE = Component.literal(
      "Be careful!\nThis version include features that are still under development. Your world might crash, break. Use at your own risk!"
   );
   private final GridLayout grid = new GridLayout().columnSpacing(10).rowSpacing(20);
   private final Runnable onClose;

   public ModExperimentalWarningScreen(Runnable onClose) {
      super(Component.literal("You are running a experimental version of C2ME").setStyle(Style.EMPTY.withBold(true)));
      this.onClose = onClose;
   }

   protected void init() {
      super.init();
      RowHelper adder = this.grid.createRowHelper(2);
      LayoutSettings positioner = adder.newCellSettings().alignHorizontallyCenter();
      adder.addChild(new StringWidget(this.title, this.font), 2, positioner);
      MultiLineTextWidget multilineTextWidget = (MultiLineTextWidget)adder.addChild(
         new MultiLineTextWidget(this.MESSAGE, this.font).setCentered(true), 2, positioner
      );
      multilineTextWidget.setMaxWidth(310);
      adder.addChild(Button.builder(CommonComponents.GUI_PROCEED, button -> this.onClose.run()).build(), 2, positioner);
      this.grid.visitWidgets(x$0 -> this.addRenderableWidget(x$0));
      this.grid.arrangeElements();
      this.repositionElements();
   }

   protected void repositionElements() {
      FrameLayout.alignInRectangle(this.grid, 0, 0, this.width, this.height, 0.5F, 0.5F);
   }

   public void onClose() {
      super.onClose();
      this.onClose.run();
   }
}
