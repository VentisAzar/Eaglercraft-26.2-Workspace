package com.anthonyhilyard.legendarytooltips;

import com.anthonyhilyard.iceberg.events.client.RenderTooltipEvents.ColorExtResult;
import com.anthonyhilyard.iceberg.events.client.RenderTooltipEvents.GatherResult;
import com.anthonyhilyard.iceberg.util.Tooltips.TitleBreakComponent;
import com.anthonyhilyard.legendarytooltips.config.LegendaryTooltipsConfig;
import com.anthonyhilyard.legendarytooltips.tooltip.ItemModelComponent;
import com.anthonyhilyard.legendarytooltips.tooltip.PaddingComponent;
import com.anthonyhilyard.legendarytooltips.tooltip.TooltipDecor;
import com.anthonyhilyard.prism.item.ItemColors;
import com.anthonyhilyard.prism.text.DynamicColor;
import com.mojang.datafixers.util.Either;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LegendaryTooltips {
   public static final String MODID = "legendarytooltips";
   public static final Logger LOGGER = LogManager.getLogger("legendarytooltips");
   public static final int STANDARD = -1;
   public static final int NO_BORDER = -2;
   public static final int NUM_FRAMES = 16;
   private static ItemStack lastTooltipItem = null;

   public static void init() {
      LegendaryTooltipsConfig.register(LegendaryTooltipsConfig.class, "legendarytooltips");
   }

   public static LegendaryTooltipsConfig.FrameDefinition getDefinitionColors(
      ItemStack item, int defaultStartBorder, int defaultEndBorder, int defaultStartBackground, int defaultEndBackground, Provider provider
   ) {
      LegendaryTooltipsConfig.FrameDefinition result = LegendaryTooltipsConfig.getInstance().getFrameDefinition(item, provider);
      switch (result.index()) {
         case -2:
            result = new LegendaryTooltipsConfig.FrameDefinition(
               result.resource(),
               result.index(),
               () -> defaultStartBorder,
               () -> defaultEndBorder,
               () -> defaultStartBackground,
               () -> defaultEndBackground,
               LegendaryTooltipsConfig.FrameSource.NONE,
               0,
               result.frameWidth(),
               result.partSize(),
               result.partOffset(),
               result.cornerOffset()
            );
            break;
         case -1:
            if (LegendaryTooltipsConfig.getInstance().bordersMatchRarity.get()) {
               DynamicColor rarityColor = DynamicColor.fromRgb(ItemColors.getColorForItem(item, TextColor.fromLegacyFormat(ChatFormatting.WHITE)).getValue());
               int hue = rarityColor.hue();
               boolean addHue = false;
               if (hue >= 62 && hue <= 240) {
                  addHue = true;
               }

               int startHue = addHue ? hue - 4 : hue + 4;
               int endHue = addHue ? hue + 18 : hue - 18;
               int startBGHue = addHue ? hue - 3 : hue + 3;
               int endBGHue = addHue ? hue + 13 : hue - 13;
               startHue = (startHue + 360) % 360;
               endHue = (endHue + 360) % 360;
               startBGHue = (startBGHue + 360) % 360;
               endBGHue = (endBGHue + 360) % 360;
               DynamicColor startColor = DynamicColor.fromAHSV(255, startHue, rarityColor.saturation(), rarityColor.value());
               DynamicColor endColor = DynamicColor.fromAHSV(255, endHue, rarityColor.saturation(), (int)(rarityColor.value() * 0.95F));
               DynamicColor startBGColor = DynamicColor.fromAHSV(228, startBGHue, (int)(rarityColor.saturation() * 0.9F), 14);
               DynamicColor endBGColor = DynamicColor.fromAHSV(253, endBGHue, (int)(rarityColor.saturation() * 0.8F), 18);
               result = new LegendaryTooltipsConfig.FrameDefinition(
                  result.resource(),
                  result.index(),
                  () -> startColor.getIntValue(),
                  () -> endColor.getIntValue(),
                  () -> startBGColor.getIntValue(),
                  () -> endBGColor.getIntValue(),
                  LegendaryTooltipsConfig.FrameSource.NONE,
                  0,
                  result.frameWidth(),
                  result.partSize(),
                  result.partOffset(),
                  result.cornerOffset()
               );
            }
      }

      if (result.startBorder() == null) {
         result = new LegendaryTooltipsConfig.FrameDefinition(
            result.resource(),
            result.index(),
            () -> defaultStartBorder,
            result.endBorder(),
            result.startBackground(),
            result.endBackground(),
            LegendaryTooltipsConfig.FrameSource.NONE,
            0,
            result.frameWidth(),
            result.partSize(),
            result.partOffset(),
            result.cornerOffset()
         );
      }

      if (result.endBorder() == null) {
         result = new LegendaryTooltipsConfig.FrameDefinition(
            result.resource(),
            result.index(),
            result.startBorder(),
            () -> defaultEndBorder,
            result.startBackground(),
            result.endBackground(),
            LegendaryTooltipsConfig.FrameSource.NONE,
            0,
            result.frameWidth(),
            result.partSize(),
            result.partOffset(),
            result.cornerOffset()
         );
      }

      if (result.startBackground() == null) {
         result = new LegendaryTooltipsConfig.FrameDefinition(
            result.resource(),
            result.index(),
            result.startBorder(),
            result.endBorder(),
            () -> defaultStartBackground,
            result.endBackground(),
            LegendaryTooltipsConfig.FrameSource.NONE,
            0,
            result.frameWidth(),
            result.partSize(),
            result.partOffset(),
            result.cornerOffset()
         );
      }

      if (result.endBackground() == null) {
         result = new LegendaryTooltipsConfig.FrameDefinition(
            result.resource(),
            result.index(),
            result.startBorder(),
            result.endBorder(),
            result.startBackground(),
            () -> defaultEndBackground,
            LegendaryTooltipsConfig.FrameSource.NONE,
            0,
            result.frameWidth(),
            result.partSize(),
            result.partOffset(),
            result.cornerOffset()
         );
      }

      return result;
   }

   public static GatherResult onGatherComponentsEvent(
      ItemStack itemStack, int screenWidth, int screenHeight, List<Either<FormattedText, TooltipComponent>> tooltipElements, int maxWidth, int index
   ) {
      if (LegendaryTooltipsConfig.getInstance().compactTooltips.get()) {
         for (int i = 0; i < tooltipElements.size(); i++) {
            if (tooltipElements.get(i).left().isPresent()) {
               FormattedText text = (FormattedText)tooltipElements.get(i).left().get();
               if (text instanceof MutableComponent component
                  && component.getContents() instanceof TranslatableContents contents
                  && contents.getKey().startsWith("item.modifiers.")) {
                  tooltipElements.remove(i);
                  if (tooltipElements.size() > i - 1
                        && i > 0
                        && tooltipElements.get(i - 1).right().isPresent()
                        && tooltipElements.get(i - 1).right().get() == CommonComponents.EMPTY
                     || tooltipElements.get(i - 1).left().isPresent() && ((FormattedText)tooltipElements.get(i - 1).left().get()).getString().isEmpty()) {
                     tooltipElements.remove(i - 1);
                  }
                  break;
               }
            }
         }
      }

      if (LegendaryTooltipsConfig.showModelForItem(itemStack) && !tooltipElements.isEmpty() && tooltipElements.get(0).left().isPresent()) {
         FormattedText title = LegendaryTooltipsConfig.getFormattedTitle((FormattedText)tooltipElements.get(0).left().get());
         if (title != null) {
            tooltipElements.set(0, Either.left(title));
            tooltipElements.add(0, Either.right(new ItemModelComponent(itemStack)));
            if (tooltipElements.stream().filter(x -> !x.right().isPresent() || !(x.right().get() instanceof TitleBreakComponent)).count() == 2L) {
               tooltipElements.add(2, Either.right(new PaddingComponent(6)));
            } else {
               tooltipElements.add(2, Either.right(new PaddingComponent(12)));
            }
         }
      }

      return new GatherResult(InteractionResult.PASS, maxWidth, tooltipElements);
   }

   public static void onRenderTick(DeltaTracker tracker) {
      if (LegendaryTooltipsConfig.getInstance() != null && LegendaryTooltipsConfig.getInstance().isLoaded()) {
         Minecraft minecraft = Minecraft.getInstance();
         float deltaTime = tracker.getRealtimeDeltaTicks() / 20.0F;
         TooltipDecor.updateTimer(deltaTime);
         ItemModelComponent.updateTimer(deltaTime);
         if (minecraft.gui.screen() != null
            && minecraft.gui.screen() instanceof AbstractContainerScreen<?> containerScreen
            && containerScreen.hoveredSlot != null
            && containerScreen.hoveredSlot.hasItem()) {
            ItemStack item = containerScreen.hoveredSlot.getItem();
            if (lastTooltipItem != item) {
               TooltipDecor.resetTimer();
               lastTooltipItem = item;
            }
         }
      }
   }

   public static ColorExtResult onTooltipColorEvent(
      ItemStack stack,
      GuiGraphicsExtractor graphics,
      int x,
      int y,
      Font font,
      int backgroundStart,
      int backgroundEnd,
      int borderStart,
      int borderEnd,
      List<ClientTooltipComponent> components,
      boolean comparison,
      int index,
      Identifier resource,
      boolean gradientBackground,
      boolean gradientBorder
   ) {
      ColorExtResult result = new ColorExtResult(backgroundStart, backgroundEnd, borderStart, borderEnd, gradientBackground, gradientBorder);
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level != null && minecraft.level.registryAccess() != null) {
         LegendaryTooltipsConfig.FrameDefinition frameDefinition = getDefinitionColors(
            stack, borderStart, borderEnd, backgroundStart, backgroundEnd, minecraft.level.registryAccess()
         );
         gradientBackground = LegendaryTooltipsConfig.showGradientBackground(resource);
         gradientBorder = LegendaryTooltipsConfig.showGradientBorder(resource);
         TooltipDecor.setCurrentTooltipBorderStart(frameDefinition.startBorder().get());
         TooltipDecor.setCurrentTooltipBorderEnd(frameDefinition.endBorder().get());
         TooltipDecor.setCurrentTooltipBackgroundStart(frameDefinition.startBackground().get());
         TooltipDecor.setCurrentTooltipBackgroundEnd(frameDefinition.endBackground().get());
         if (comparison) {
            result = new ColorExtResult(0, 0, 0, 0, gradientBackground, gradientBorder);
         } else {
            result = new ColorExtResult(
               frameDefinition.startBackground().get(),
               frameDefinition.endBackground().get(),
               frameDefinition.startBorder().get(),
               frameDefinition.endBorder().get(),
               gradientBackground,
               gradientBorder
            );
         }

         return result;
      } else {
         return result;
      }
   }

   public static void onPostTooltipEvent(
      ItemStack itemStack,
      GuiGraphicsExtractor graphics,
      int x,
      int y,
      Font font,
      int width,
      int height,
      List<ClientTooltipComponent> components,
      boolean comparison,
      int index
   ) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level != null && minecraft.level.registryAccess() != null) {
         LegendaryTooltipsConfig.FrameDefinition frameDefinition = LegendaryTooltipsConfig.getInstance()
            .getFrameDefinition(itemStack, minecraft.level.registryAccess());
         if (frameDefinition.index() != -2) {
            if (LegendaryTooltipsConfig.getInstance().tooltipShadow.get()) {
               if (comparison) {
                  TooltipDecor.drawShadow(graphics, x, y - 11, width, height + 11);
               } else {
                  TooltipDecor.drawShadow(graphics, x, y, width, height);
               }
            }

            if (comparison) {
               TooltipDecor.drawBorder(graphics, x, y - 11, width, height + 11, itemStack, components, font, frameDefinition, comparison, index);
            } else {
               TooltipDecor.drawBorder(graphics, x, y, width, height, itemStack, components, font, frameDefinition, comparison, index);
            }
         }
      }
   }
}
