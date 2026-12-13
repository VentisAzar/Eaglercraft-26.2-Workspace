package com.seibel.distanthorizons.common.wrappers.gui;

import com.mojang.blaze3d.platform.Window;
import com.seibel.distanthorizons.core.config.gui.AbstractScreen;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jetbrains.annotations.NotNull;

public class MinecraftScreen {
   public static Screen getScreen(Screen parent, AbstractScreen screen, String translationName) {
      return new MinecraftScreen.ConfigScreenRenderer(parent, screen, translationName);
   }

   public static class ConfigListWidget extends ContainerObjectSelectionList {
      public ConfigListWidget(Minecraft minecraftClient, int canvasWidth, int canvasHeight, int topMargin, int botMargin, int itemSpacing) {
         super(minecraftClient, canvasWidth, canvasHeight - (topMargin + botMargin), topMargin, itemSpacing);
         this.centerListVertically = false;
      }
   }

   private static class ConfigScreenRenderer extends DhScreen {
      private final Screen parent;
      private MinecraftScreen.ConfigListWidget configListWidget;
      private AbstractScreen screen;

      public static MutableComponent translate(String str, Object... args) {
         return Component.translatable(str, args);
      }

      protected ConfigScreenRenderer(Screen parent, AbstractScreen screen, String translationName) {
         super(translate(translationName));
         this.parent = parent;
         this.screen = screen;
      }

      protected void init() {
         super.init();
         Window mcWindow = this.minecraft.getWindow();
         this.screen.width = mcWindow.getWidth();
         this.screen.height = mcWindow.getHeight();
         this.screen.scaledWidth = this.width;
         this.screen.scaledHeight = this.height;
         this.screen.init();
         this.configListWidget = new MinecraftScreen.ConfigListWidget(this.minecraft, this.width, this.height, 0, 0, 25);
         this.addWidget(this.configListWidget);
      }

      public void extractRenderState(GuiGraphicsExtractor matrices, int mouseX, int mouseY, float delta) {
         this.configListWidget.extractRenderState(matrices, mouseX, mouseY, delta);
         this.screen.mouseX = mouseX;
         this.screen.mouseY = mouseY;
         this.screen.render(delta);
         super.extractRenderState(matrices, mouseX, mouseY, delta);
      }

      public void resize(int width, int height) {
         super.resize(width, height);
         Window mcWindow = this.minecraft.getWindow();
         this.screen.width = mcWindow.getWidth();
         this.screen.height = mcWindow.getHeight();
         this.screen.scaledWidth = this.width;
         this.screen.scaledHeight = this.height;
         this.screen.onResize();
      }

      public void tick() {
         super.tick();
         this.screen.tick();
         if (this.screen.close) {
            this.onClose();
         }
      }

      public void onClose() {
         this.screen.onClose();
         DhScreenUtil.setScreen(this.parent);
      }

      public void onFilesDrop(@NotNull List<Path> files) {
         this.screen.onFilesDrop(files);
      }

      public boolean shouldCloseOnEsc() {
         return this.screen.shouldCloseOnEsc;
      }
   }
}
