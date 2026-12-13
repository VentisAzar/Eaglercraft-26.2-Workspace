package mezz.jei.gui.events;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import mezz.jei.api.gui.handlers.IGuiClickableArea;
import mezz.jei.api.gui.handlers.IGuiProperties;
import mezz.jei.api.runtime.IScreenHelper;
import mezz.jei.common.config.DebugConfig;
import mezz.jei.common.gui.JeiGuiColors;
import mezz.jei.common.gui.JeiTooltip;
import mezz.jei.common.input.IGuiInputLayer;
import mezz.jei.common.util.ImmutableRect2i;
import mezz.jei.common.util.RectDebugger;
import mezz.jei.gui.overlay.IngredientListOverlay;
import mezz.jei.gui.overlay.bookmarks.BookmarkOverlay;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

public class GuiEventHandler {
   private final IngredientListOverlay ingredientListOverlay;
   private final IScreenHelper screenHelper;
   private final BookmarkOverlay bookmarkOverlay;
   private final List<IGuiInputLayer> inputLayers;

   public GuiEventHandler(
      IScreenHelper screenHelper, BookmarkOverlay bookmarkOverlay, IngredientListOverlay ingredientListOverlay, List<IGuiInputLayer> inputLayers
   ) {
      this.screenHelper = screenHelper;
      this.bookmarkOverlay = bookmarkOverlay;
      this.ingredientListOverlay = ingredientListOverlay;
      this.inputLayers = List.copyOf(inputLayers);
   }

   public void onGuiInit(Screen screen) {
      Set<ImmutableRect2i> guiExclusionAreas = this.screenHelper.getGuiExclusionAreas(screen).map(ImmutableRect2i::new).collect(Collectors.toUnmodifiableSet());
      this.ingredientListOverlay.getScreenPropertiesUpdater().updateScreen(screen).updateExclusionAreas(guiExclusionAreas).update();
      this.bookmarkOverlay.getScreenPropertiesUpdater().updateScreen(screen).updateExclusionAreas(guiExclusionAreas).update();
   }

   public void onGuiOpen(Screen screen) {
      this.ingredientListOverlay.getScreenPropertiesUpdater().updateScreen(screen).update();
      this.bookmarkOverlay.getScreenPropertiesUpdater().updateScreen(screen).update();
   }

   public void onClientTick() {
      this.ingredientListOverlay.tick();
      this.bookmarkOverlay.tick();
   }

   public void updateForScreenRender(Screen screen, int mouseX, int mouseY) {
      IGuiProperties guiProperties = this.screenHelper.getGuiProperties(screen).orElse(null);
      this.updateOverlayProperties(screen, guiProperties);
      this.inputLayers.forEach(inputLayer -> inputLayer.update(mouseX, mouseY));
   }

   public void drawForScreenBackground(Screen screen, GuiGraphicsExtractor guiGraphics) {
      IGuiProperties guiProperties = this.screenHelper.getGuiProperties(screen).orElse(null);
      this.updateOverlayProperties(screen, guiProperties);
      if (screen instanceof AbstractContainerScreen) {
         this.drawOverlayBackgrounds(guiGraphics);
      }
   }

   public void drawForScreenForeground(Screen screen, GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
      IGuiProperties guiProperties = this.screenHelper.getGuiProperties(screen).orElse(null);
      boolean drawScreenForeground = screen instanceof AbstractContainerScreen;
      if (!drawScreenForeground) {
         this.drawOverlayBackgrounds(guiGraphics);
      }

      this.drawOverlayForegrounds(guiGraphics, mouseX, mouseY, drawScreenForeground);
      this.drawPostForeground(screen, guiProperties, guiGraphics, mouseX, mouseY);
   }

   private void updateOverlayProperties(Screen screen, @Nullable IGuiProperties guiProperties) {
      Set<ImmutableRect2i> guiExclusionAreas = this.screenHelper.getGuiExclusionAreas(screen).map(ImmutableRect2i::new).collect(Collectors.toUnmodifiableSet());
      this.ingredientListOverlay.getScreenPropertiesUpdater().updateGuiProperties(guiProperties).updateExclusionAreas(guiExclusionAreas).update();
      this.bookmarkOverlay.getScreenPropertiesUpdater().updateGuiProperties(guiProperties).updateExclusionAreas(guiExclusionAreas).update();
   }

   private void drawOverlayBackgrounds(GuiGraphicsExtractor guiGraphics) {
      this.ingredientListOverlay.drawBackground(guiGraphics);
      this.bookmarkOverlay.drawBackground(guiGraphics);
   }

   private void drawOverlayForegrounds(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, boolean drawScreenForeground) {
      Minecraft minecraft = Minecraft.getInstance();
      DeltaTracker deltaTracker = minecraft.getDeltaTracker();
      float partialTicks = deltaTracker.getGameTimeDeltaPartialTick(false);
      if (drawScreenForeground) {
         this.bookmarkOverlay.drawOnForeground(guiGraphics, mouseX, mouseY);
         this.ingredientListOverlay.drawOnForeground(guiGraphics, mouseX, mouseY);
      }

      this.ingredientListOverlay.drawForeground(minecraft, guiGraphics, mouseX, mouseY, partialTicks);
      this.bookmarkOverlay.drawForeground(minecraft, guiGraphics, mouseX, mouseY, partialTicks);
   }

   private void drawPostForeground(Screen screen, @Nullable IGuiProperties guiProperties, GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
      Minecraft minecraft = Minecraft.getInstance();
      boolean mouseOverInputLayer = this.inputLayers.stream().anyMatch(inputLayer -> inputLayer.isMouseOver(mouseX, mouseY));
      if (!mouseOverInputLayer && guiProperties != null && screen instanceof AbstractContainerScreen<?> guiContainer) {
         int guiLeft = guiProperties.guiLeft();
         int guiTop = guiProperties.guiTop();
         this.screenHelper
            .getGuiClickableArea(guiContainer, mouseX - guiLeft, mouseY - guiTop)
            .filter(IGuiClickableArea::isTooltipEnabled)
            .findFirst()
            .ifPresent(area -> {
               JeiTooltip tooltip = new JeiTooltip();
               area.getTooltip(tooltip);
               if (tooltip.isEmpty()) {
                  tooltip.add(Component.translatable("jei.tooltip.show.recipes"));
               }

               tooltip.draw(guiGraphics, mouseX, mouseY);
            });
      }

      if (!mouseOverInputLayer) {
         this.ingredientListOverlay.drawTooltips(minecraft, guiGraphics, mouseX, mouseY);
         this.bookmarkOverlay.drawTooltips(minecraft, guiGraphics, mouseX, mouseY);
      }

      for (int i = this.inputLayers.size() - 1; i >= 0; i--) {
         this.inputLayers.get(i).draw(guiGraphics, mouseX, mouseY);
      }

      if (DebugConfig.isDebugGuisEnabled()) {
         this.drawDebugInfoForScreen(screen, guiProperties, guiGraphics);
      }
   }

   public boolean renderCompactPotionIndicators(AbstractContainerScreen<?> screen) {
      return this.ingredientListOverlay.shouldRenderCompactInventoryEffects(screen);
   }

   private void drawDebugInfoForScreen(Screen screen, @Nullable IGuiProperties guiProperties, GuiGraphicsExtractor guiGraphics) {
      RectDebugger.INSTANCE.draw(guiGraphics);
      if (guiProperties != null) {
         for (Rect2i area : this.screenHelper.getGuiExclusionAreas(screen).collect(Collectors.toUnmodifiableSet())) {
            guiGraphics.fill(
               area.getX(),
               area.getY(),
               area.getX() + area.getWidth(),
               area.getY() + area.getHeight(),
               JeiGuiColors.getColor(JeiGuiColors.GuiColor.DEBUG_GUI_EXCLUSION_AREA)
            );
         }

         guiGraphics.fill(
            guiProperties.guiLeft(),
            guiProperties.guiTop(),
            guiProperties.guiLeft() + guiProperties.guiXSize(),
            guiProperties.guiTop() + guiProperties.guiYSize(),
            JeiGuiColors.getColor(JeiGuiColors.GuiColor.DEBUG_GUI_AREA)
         );
      }
   }
}
