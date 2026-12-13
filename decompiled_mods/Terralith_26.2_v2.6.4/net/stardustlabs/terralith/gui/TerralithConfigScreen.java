package net.stardustlabs.terralith.gui;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.stardustlabs.terralith.config.ConfigHandler;

public class TerralithConfigScreen extends Screen {
   protected final Screen parent;
   private TerralithConfigList list;
   final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);

   public TerralithConfigScreen(Screen parent) {
      super(text("title"));
      this.parent = parent;
   }

   public void init() {
      this.layout.addTitleHeader(this.title, this.font);
      this.list = (TerralithConfigList)this.layout.addToContents(new TerralithConfigList(this.minecraft, this.width, this));
      this.list.build(this.font);
      LinearLayout footer = (LinearLayout)this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
      footer.addChild(Button.builder(CommonComponents.GUI_DONE, button -> this.onDone()).build());
      this.layout.visitWidgets(x$0 -> this.addRenderableWidget(x$0));
      this.repositionElements();
   }

   protected void repositionElements() {
      this.layout.arrangeElements();
      if (this.list != null) {
         this.list.updateSize(this.width, this.layout);
      }
   }

   private void onDone() {
      ConfigHandler.save();
      this.onClose();
   }

   public void onClose() {
      this.parent.onClose();
   }

   public static Component text(String name) {
      return Component.translatable("config.terralith." + name);
   }

   public static Component option(String name) {
      return text("option." + name);
   }
}
