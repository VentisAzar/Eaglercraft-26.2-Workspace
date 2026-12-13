package mezz.jei.gui.overlay.ingredients;

import java.util.List;
import java.util.Set;
import mezz.jei.common.config.IngredientGridBackgroundStyle;
import mezz.jei.common.gui.elements.ScalableDrawable;
import mezz.jei.common.util.ImmutableRect2i;
import net.mezzdev.config.api.value.IConfigValue;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class IngredientGridBackgroundRenderer {
   private final IConfigValue<IngredientGridBackgroundStyle> backgroundStyle;
   private final ScalableDrawable background;
   private final ScalableDrawable slotBackground;
   private final ScalableDrawable exclusionAreaShadow;

   public IngredientGridBackgroundRenderer(
      IConfigValue<IngredientGridBackgroundStyle> backgroundStyle,
      ScalableDrawable background,
      ScalableDrawable slotBackground,
      ScalableDrawable exclusionAreaShadow
   ) {
      this.backgroundStyle = backgroundStyle;
      this.background = background;
      this.slotBackground = slotBackground;
      this.exclusionAreaShadow = exclusionAreaShadow;
   }

   public void draw(GuiGraphicsExtractor guiGraphics, List<IngredientGridBackgroundRenderer.Panel> panels, Set<ImmutableRect2i> guiExclusionAreas) {
      IngredientGridBackgroundStyle style = (IngredientGridBackgroundStyle)this.backgroundStyle.get();
      if (style.isEnabled()) {
         for (IngredientGridBackgroundRenderer.Panel panel : panels) {
            if (!panel.backgroundArea().isEmpty()) {
               if (style == IngredientGridBackgroundStyle.BORDER_ONLY) {
                  this.drawBorder(guiGraphics, panel.backgroundArea());
               } else {
                  this.background.draw(guiGraphics, panel.backgroundArea());
                  this.slotBackground.draw(guiGraphics, panel.slotBackgroundArea());
                  GuiExclusionAreaShadow.draw(guiGraphics, this.exclusionAreaShadow, panel.backgroundArea(), guiExclusionAreas);
               }
            }
         }
      }
   }

   private void drawBorder(GuiGraphicsExtractor guiGraphics, ImmutableRect2i area) {
      int padding = 5;
      ImmutableRect2i sides = area.cropTop(padding).cropBottom(padding);
      this.drawBorderSection(guiGraphics, area, area.keepTop(padding));
      this.drawBorderSection(guiGraphics, area, area.keepBottom(padding));
      this.drawBorderSection(guiGraphics, area, sides.keepLeft(padding));
      this.drawBorderSection(guiGraphics, area, sides.keepRight(padding));
   }

   private void drawBorderSection(GuiGraphicsExtractor guiGraphics, ImmutableRect2i area, ImmutableRect2i section) {
      if (!section.isEmpty()) {
         guiGraphics.enableScissor(section.x(), section.y(), section.x() + section.width(), section.y() + section.height());

         try {
            this.background.draw(guiGraphics, area);
         } finally {
            guiGraphics.disableScissor();
         }
      }
   }

   public record Panel(ImmutableRect2i backgroundArea, ImmutableRect2i slotBackgroundArea) {
   }
}
