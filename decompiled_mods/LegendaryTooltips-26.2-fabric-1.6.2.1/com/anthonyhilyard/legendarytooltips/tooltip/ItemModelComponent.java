package com.anthonyhilyard.legendarytooltips.tooltip;

import com.anthonyhilyard.iceberg.events.client.RegisterTooltipComponentFactoryEvent;
import com.anthonyhilyard.iceberg.renderer.CustomItemRenderer;
import com.anthonyhilyard.iceberg.util.GuiHelper;
import com.anthonyhilyard.iceberg.util.Tooltips.InlineComponent;
import com.anthonyhilyard.legendarytooltips.config.LegendaryTooltipsConfig;
import com.anthonyhilyard.prism.text.DynamicColor;
import com.anthonyhilyard.prism.util.ColorUtil;
import com.anthonyhilyard.prism.util.ConfigHelper;
import com.mojang.math.Axis;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;

public class ItemModelComponent implements TooltipComponent, ClientTooltipComponent, InlineComponent {
   private static CustomItemRenderer customItemRenderer = null;
   private static float rotationTimer = 0.0F;
   private final ItemStack itemStack;

   public static void updateTimer(float partialTick) {
      double rotationInterval = LegendaryTooltipsConfig.getInstance().modelRotationSpeed.get();
      if (rotationInterval > 0.0) {
         rotationTimer += partialTick;
         if (rotationTimer > rotationInterval) {
            rotationTimer = (float)(rotationTimer - rotationInterval);
         }
      } else {
         rotationTimer = 0.0F;
      }
   }

   public ItemModelComponent(ItemStack itemStack) {
      this.itemStack = itemStack;
      if (customItemRenderer == null) {
         Minecraft minecraft = Minecraft.getInstance();
         customItemRenderer = new CustomItemRenderer(minecraft);
      }
   }

   public int getRenderHeight() {
      return 22;
   }

   public int getRenderWidth() {
      return 22;
   }

   public int getHeight(Font font) {
      return 4;
   }

   public int getWidth(Font font) {
      return this.getRenderWidth();
   }

   public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor graphics) {
      y--;
      x--;
      int margin = 2;
      DynamicColor borderStartColor = DynamicColor.fromRgb(TooltipDecor.currentTooltipBorderStart);
      DynamicColor backgroundStartColor = DynamicColor.fromRgb(TooltipDecor.currentTooltipBackgroundStart);
      DynamicColor backgroundEndColor = ConfigHelper.applyModifiers(List.of("v+35", "s+10"), DynamicColor.fromRgb(TooltipDecor.currentTooltipBackgroundEnd));
      int borderStart = ColorUtil.combineARGB(
         (int)(borderStartColor.alpha() * 0.35F), borderStartColor.red(), borderStartColor.green(), borderStartColor.blue()
      );
      int backgroundStart = ColorUtil.combineARGB(
         (int)(backgroundStartColor.alpha() * 0.15F), backgroundStartColor.red(), backgroundStartColor.green(), backgroundStartColor.blue()
      );
      int backgroundEnd = ColorUtil.combineARGB(
         (int)(backgroundEndColor.alpha() * 0.6F), backgroundEndColor.red(), backgroundEndColor.green(), backgroundEndColor.blue()
      );
      GuiHelper.drawGradientRect(
         graphics, x + 2 + 1, y + 2 + 1, x + this.getRenderWidth() - 2 - 1, y + this.getRenderHeight() - 2 - 1, backgroundStart, backgroundEnd
      );
      GuiHelper.drawGradientRect(
         graphics, x + 2 + 1, y + 2 + 1, x + this.getRenderWidth() - 2 - 1, y + this.getRenderHeight() - 2 - 1, backgroundEnd, backgroundStart
      );
      GuiHelper.drawGradientRectHorizontal(
         graphics, x + 2 + 1, y + 2 + 1, x + this.getRenderWidth() - 2 - 1, y + this.getRenderHeight() - 2 - 1, backgroundStart, backgroundEnd
      );
      GuiHelper.drawGradientRectHorizontal(
         graphics, x + 2 + 1, y + 2 + 1, x + this.getRenderWidth() - 2 - 1, y + this.getRenderHeight() - 2 - 1, backgroundEnd, backgroundStart
      );
      GuiHelper.drawGradientRect(graphics, x + 2 + 1, y + 2, x + this.getRenderWidth() - 2 - 1, y + 2 + 1, borderStart, borderStart);
      GuiHelper.drawGradientRect(
         graphics, x + 2 + 1, y + this.getRenderHeight() - 2 - 1, x + this.getRenderWidth() - 2 - 1, y + this.getRenderHeight() - 2, borderStart, borderStart
      );
      GuiHelper.drawGradientRect(graphics, x + 2, y + 2 + 1, x + 2 + 1, y + this.getRenderHeight() - 2 - 1, borderStart, borderStart);
      GuiHelper.drawGradientRect(
         graphics, x + this.getRenderWidth() - 2 - 1, y + 2 + 1, x + this.getRenderWidth() - 2, y + this.getRenderHeight() - 2 - 1, borderStart, borderStart
      );
      Matrix3x2fStack poseStack = graphics.pose();
      poseStack.pushMatrix();
      poseStack.translate(x + 2 - 1, y + 2 - 1);
      poseStack.scale(1.25F, 1.25F);
      float rotationAngle = 0.0F;
      if (LegendaryTooltipsConfig.getInstance().modelRotationSpeed.get() > 0.0) {
         rotationAngle = Mth.lerp(rotationTimer / LegendaryTooltipsConfig.getInstance().modelRotationSpeed.get().floatValue(), 0.0F, 360.0F);
      }

      graphics.nextStratum();
      customItemRenderer.renderDetailModelIntoGUI(this.itemStack, 0, 0, Axis.YP.rotationDegrees(rotationAngle), graphics);
      poseStack.popMatrix();
   }

   public static void registerFactory() {
      RegisterTooltipComponentFactoryEvent.EVENT
         .register(
            ItemModelComponent.class,
            (RegisterTooltipComponentFactoryEvent)data -> data instanceof ItemModelComponent itemModelComponent ? itemModelComponent : null
         );
   }
}
