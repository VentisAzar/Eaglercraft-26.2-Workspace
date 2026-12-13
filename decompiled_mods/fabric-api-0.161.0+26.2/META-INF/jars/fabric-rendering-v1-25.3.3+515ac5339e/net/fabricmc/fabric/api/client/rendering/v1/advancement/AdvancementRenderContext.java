package net.fabricmc.fabric.api.client.rendering.v1.advancement;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.Nullable;

@NonExtendable
public sealed interface AdvancementRenderContext permits AdvancementRenderContext.Icon, AdvancementRenderContext.Frame, AdvancementRenderContext.Background {
   GuiGraphicsExtractor graphics();

   AdvancementHolder holder();

   @Nullable AdvancementProgress progress();

   default Advancement advancement() {
      return this.holder().value();
   }

   default DisplayInfo display() {
      return (DisplayInfo)this.advancement().display().orElseThrow();
   }

   default boolean isObtained() {
      AdvancementProgress progress = this.progress();
      return progress != null && progress.getPercent() >= 1.0F;
   }

   @NonExtendable
   non-sealed interface Background extends AdvancementRenderContext {
      ScreenRectangle bounds();

      double scrollX();

      double scrollY();
   }

   @NonExtendable
   non-sealed interface Frame extends AdvancementRenderContext {
      int x();

      int y();

      boolean isHovered();
   }

   @NonExtendable
   non-sealed interface Icon extends AdvancementRenderContext {
      int x();

      int y();

      boolean isHovered();

      boolean isSelected();
   }
}
