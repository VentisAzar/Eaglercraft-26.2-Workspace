package cc.cassian.mru.client.util;

import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.player.Player;

public class HudUtils {
   public static void drawString(GuiGraphicsExtractor guiGraphics, Font font, Component text, int x, int y, Integer color) {
      color = ARGB.opaque(color);
      guiGraphics.text(font, text, x, y, color);
   }

   public static void drawString(GuiGraphicsExtractor guiGraphics, Font font, String text, int x, int y, Integer color) {
      color = ARGB.opaque(color);
      guiGraphics.text(font, text, x, y, color);
   }

   public static void blit(
      GuiGraphicsExtractor guiGraphics,
      Identifier texture,
      int x,
      int y,
      int uOffset,
      int vOffset,
      int uWidth,
      int vHeight,
      int textureWidth,
      int textureHeight
   ) {
      guiGraphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, uOffset, vOffset, uWidth, vHeight, textureWidth, textureHeight);
   }

   public static void blit(
      GuiGraphicsExtractor guiGraphics,
      Identifier id,
      int x,
      int y,
      float u,
      float v,
      int width,
      int height,
      int uWidth,
      int vHeight,
      int textureWidth,
      int textureHeight,
      int color
   ) {
      guiGraphics.blit(RenderPipelines.GUI_TEXTURED, id, x, y, u, v, width, height, uWidth, vHeight, textureWidth, textureHeight, color);
   }

   public static void blitSprite(GuiGraphicsExtractor guiGraphics, Identifier background, int x, int y, int width, int height) {
      guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, background, x, y, width, height);
   }

   public static void blitSprite(GuiGraphicsExtractor guiGraphics, Identifier texture, int x, int y) {
      blitSprite(guiGraphics, texture, x, y, 16);
   }

   public static void blitSprite(GuiGraphicsExtractor guiGraphics, Identifier texture, int x, int y, int size) {
      blit(guiGraphics, texture, x, y, 0, 0, size, size, size, size);
   }

   public static boolean shouldCancelRender(Minecraft mc, boolean enabled, boolean hideFromDebug) {
      if (mc.gui.hud.isHidden()) {
         return true;
      } else if (!enabled) {
         return true;
      } else {
         return hideFromDebug ? mc.debugEntries.isOverlayVisible() : false;
      }
   }

   public static void setScreen(Function<Screen, Screen> screenConstructor) {
      Minecraft mc = Minecraft.getInstance();
      Screen parent = mc.gui.screen();
      setScreen(screenConstructor.apply(parent));
   }

   public static void setScreen(Screen screen) {
      Minecraft mc = Minecraft.getInstance();
      mc.gui.setScreen(screen);
   }

   public static void sendSystemMessage(Player player, MutableComponent mutableComponent) {
      player.sendSystemMessage(mutableComponent);
   }

   public static void sendOverlayMessage(Player player, MutableComponent mutableComponent) {
      player.sendOverlayMessage(mutableComponent);
   }

   public static void blit(
      GuiGraphicsExtractor graphics, Identifier headerSeparator, int x, int y, float v, float v1, int width, int vHeight, int textureWidth, int textureHeight
   ) {
      graphics.blit(RenderPipelines.GUI_TEXTURED, headerSeparator, x, y, v, v1, width, vHeight, textureWidth, textureHeight);
   }

   public static void blitSprite(
      GuiGraphicsExtractor guiGraphics, Identifier craftingShapeless, int x, int y, int u, int v, int width, int height, int textureWidth, int textureHeight
   ) {
      guiGraphics.blit(RenderPipelines.GUI_TEXTURED, craftingShapeless, x, y, u, v, width, height, textureWidth, textureHeight);
   }
}
