package com.anthonyhilyard.legendarytooltips.tooltip;

import com.anthonyhilyard.iceberg.util.GuiHelper;
import com.anthonyhilyard.iceberg.util.Tooltips;
import com.anthonyhilyard.legendarytooltips.config.LegendaryTooltipsConfig;
import com.mojang.blaze3d.textures.GpuTexture;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTextTooltip;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public class TooltipDecor {
   public static final Identifier DEFAULT_BORDERS = Identifier.fromNamespaceAndPath("legendarytooltips", "textures/gui/tooltip_borders.png");
   static int currentTooltipBorderStart = 0;
   static int currentTooltipBorderEnd = 0;
   static int currentTooltipBackgroundStart = 0;
   static int currentTooltipBackgroundEnd = 0;
   private static float shineTimer = 2.5F;
   private static final Map<Identifier, TooltipDecor.TextureDimensions> textureSizeCache = new HashMap<>();

   public static void clearTextureSizeCache() {
      textureSizeCache.clear();
   }

   private static TooltipDecor.TextureDimensions getTextureDimensions(Identifier resource) {
      return textureSizeCache.computeIfAbsent(resource, res -> {
         try {
            GpuTexture gpuTexture = Minecraft.getInstance().getTextureManager().getTexture(res).getTexture();
            return new TooltipDecor.TextureDimensions(gpuTexture.getWidth(0), gpuTexture.getHeight(0));
         } catch (Exception var2) {
            return new TooltipDecor.TextureDimensions(128, 128);
         }
      });
   }

   public static void setCurrentTooltipBorderStart(int color) {
      currentTooltipBorderStart = color;
   }

   public static void setCurrentTooltipBorderEnd(int color) {
      currentTooltipBorderEnd = color;
   }

   public static void setCurrentTooltipBackgroundStart(int color) {
      currentTooltipBackgroundStart = color;
   }

   public static void setCurrentTooltipBackgroundEnd(int color) {
      currentTooltipBackgroundEnd = color;
   }

   public static void updateTimer(float deltaTime) {
      if (shineTimer > 0.0F) {
         shineTimer -= deltaTime;
      }
   }

   public static void resetTimer() {
      shineTimer = 2.5F;
   }

   public static void drawShadow(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
      int shadowColor = 1140850688;
      graphics.nextStratum();
      GuiHelper.drawGradientRect(graphics, x - 1, y + height + 4, x + width + 4, y + height + 5, shadowColor, shadowColor);
      GuiHelper.drawGradientRect(graphics, x + width + 4, y - 1, x + width + 5, y + height + 5, shadowColor, shadowColor);
      GuiHelper.drawGradientRect(graphics, x + width + 3, y + height + 3, x + width + 4, y + height + 4, shadowColor, shadowColor);
      GuiHelper.drawGradientRect(graphics, x, y + height + 5, x + width + 5, y + height + 6, shadowColor, shadowColor);
      GuiHelper.drawGradientRect(graphics, x + width + 5, y, x + width + 6, y + height + 5, shadowColor, shadowColor);
   }

   public static void drawSeparator(GuiGraphicsExtractor graphics, int x, int y, int width, int color) {
      graphics.nextStratum();
      GuiHelper.drawGradientRectHorizontal(graphics, x, y, x + width / 2, y + 1, color & 16777215, color);
      GuiHelper.drawGradientRectHorizontal(graphics, x + width / 2, y, x + width, y + 1, color, color & 16777215);
   }

   public static void drawBorder(
      GuiGraphicsExtractor graphics,
      int x,
      int y,
      int width,
      int height,
      ItemStack item,
      List<ClientTooltipComponent> components,
      Font font,
      LegendaryTooltipsConfig.FrameDefinition frameDefinition,
      boolean comparison,
      int index
   ) {
      graphics.nextStratum();
      if (comparison) {
         drawSeparator(graphics, x - 3 + 1, y - 3 + 1 + 10, width, currentTooltipBorderStart);
      }

      if (LegendaryTooltipsConfig.getInstance().nameSeparator.get() && item != null && !item.isEmpty() && frameDefinition.index() != -2) {
         int titleLines = Tooltips.calculateTitleLines(components);
         int numComponents = components.size();

         for (int i = 0; i < components.size(); i++) {
            if (!(components.get(i) instanceof ClientTextTooltip)) {
               if (--numComponents == titleLines) {
                  break;
               }
            }
         }

         if (titleLines < numComponents) {
            int offset = 0;
            int titleStart = 0;
            if (LegendaryTooltipsConfig.showModelForItem(item)) {
               offset += 7;
            }

            for (int i = 0; i < components.size(); i++) {
               if (components.get(i) instanceof ClientTextTooltip) {
                  titleStart = i;
                  break;
               }
            }

            for (int i = 0; i < titleStart + titleLines && i < components.size(); i++) {
               ClientTooltipComponent component = components.get(i);
               if (component instanceof ClientTextTooltip) {
                  offset += Math.max(component.getHeight(font), 9);
               } else {
                  offset += component.getHeight(font);
                  if (i <= titleStart) {
                     offset += 2;
                  }
               }
            }

            if (comparison) {
               offset += 11;
            }

            drawSeparator(graphics, x - 3 + 1, y - 3 + 2 + offset, width, currentTooltipBorderStart);
         }
      }

      if (frameDefinition.index() != -1) {
         if (LegendaryTooltipsConfig.getInstance().shineEffect.get()) {
            graphics.nextStratum();
            if (shineTimer >= 0.5F && shineTimer <= 2.0F) {
               float interval = Mth.clamp(shineTimer - 0.5F, 0.0F, 1.0F);
               int alpha = (int)(153.0F * interval) << 24;
               int horizontalMin = x - 3;
               int horizontalMax = x + width + 3;
               int horizontalInterval = (int)Mth.lerp(interval * interval, horizontalMax, horizontalMin);
               GuiHelper.drawGradientRectHorizontal(
                  graphics,
                  Math.max(horizontalInterval - 36, horizontalMin),
                  y - 3,
                  Math.min(horizontalInterval, horizontalMax),
                  y - 3 + 1,
                  16777215,
                  16777215 | alpha
               );
               GuiHelper.drawGradientRectHorizontal(
                  graphics,
                  Math.max(horizontalInterval, horizontalMin),
                  y - 3,
                  Math.min(horizontalInterval + 36, horizontalMax),
                  y - 3 + 1,
                  16777215 | alpha,
                  16777215
               );
            }

            if (shineTimer <= 1.0F) {
               float interval = Mth.clamp(shineTimer, 0.0F, 1.0F);
               int alpha = (int)(85.0F * interval) << 24;
               int verticalMin = y - 3 + 1;
               int verticalMax = y + height + 3 - 1;
               int verticalInterval = (int)Mth.lerp(interval * interval, verticalMax, verticalMin);
               GuiHelper.drawGradientRect(
                  graphics, x - 3, Math.max(verticalInterval - 12, verticalMin), x - 3 + 1, Math.min(verticalInterval, verticalMax), 16777215, 16777215 | alpha
               );
               GuiHelper.drawGradientRect(
                  graphics, x - 3, Math.max(verticalInterval, verticalMin), x - 3 + 1, Math.min(verticalInterval + 12, verticalMax), 16777215 | alpha, 16777215
               );
            }
         }

         TooltipDecor.TextureDimensions dims = getTextureDimensions(frameDefinition.resource());
         int textureWidth = dims.width();
         int textureHeight = dims.height();
         int frameIndex = frameDefinition.index();
         int frameWidth = frameDefinition.frameWidth();
         int partSize = frameDefinition.partSize();
         int partOffset = frameDefinition.partOffset();
         int cornerOffset = frameDefinition.cornerOffset();
         int frameHeight = partSize * 2;
         int partWidth = frameWidth - partSize * 2;
         graphics.nextStratum();
         GuiHelper.blit(
            graphics,
            frameDefinition.resource(),
            x - partSize + cornerOffset,
            y - partSize + cornerOffset,
            partSize,
            partSize,
            frameIndex / 8 * frameWidth,
            frameIndex * frameHeight % textureHeight,
            partSize,
            partSize,
            textureWidth,
            textureHeight
         );
         GuiHelper.blit(
            graphics,
            frameDefinition.resource(),
            x + width - cornerOffset,
            y - partSize + cornerOffset,
            partSize,
            partSize,
            frameWidth - partSize + frameIndex / 8 * frameWidth,
            frameIndex * frameHeight % textureHeight,
            partSize,
            partSize,
            textureWidth,
            textureHeight
         );
         GuiHelper.blit(
            graphics,
            frameDefinition.resource(),
            x - partSize + cornerOffset,
            y + height - cornerOffset,
            partSize,
            partSize,
            frameIndex / 8 * frameWidth,
            frameIndex * frameHeight % textureHeight + partSize,
            partSize,
            partSize,
            textureWidth,
            textureHeight
         );
         GuiHelper.blit(
            graphics,
            frameDefinition.resource(),
            x + width - cornerOffset,
            y + height - cornerOffset,
            partSize,
            partSize,
            frameWidth - partSize + frameIndex / 8 * frameWidth,
            frameIndex * frameHeight % textureHeight + partSize,
            partSize,
            partSize,
            textureWidth,
            textureHeight
         );
         if (width >= partWidth) {
            GuiHelper.blit(
               graphics,
               frameDefinition.resource(),
               x + width / 2 - partWidth / 2,
               y - partSize + partOffset,
               partWidth,
               partSize,
               partSize + frameIndex / 8 * frameWidth,
               frameIndex * frameHeight % textureHeight,
               partWidth,
               partSize,
               textureWidth,
               textureHeight
            );
            GuiHelper.blit(
               graphics,
               frameDefinition.resource(),
               x + width / 2 - partWidth / 2,
               y + height - partOffset,
               partWidth,
               partSize,
               partSize + frameIndex / 8 * frameWidth,
               frameIndex * frameHeight % textureHeight + partSize,
               partWidth,
               partSize,
               textureWidth,
               textureHeight
            );
         }
      }
   }

   private record TextureDimensions(int width, int height) {
   }
}
