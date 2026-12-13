package net.fabricmc.fabric.api.client.rendering.v1.advancement;

import net.fabricmc.fabric.impl.client.rendering.advancement.AdvancementRendererRegistryImpl;
import net.minecraft.resources.Identifier;

public final class AdvancementRenderer {
   public static void registerIcon(AdvancementRenderer.IconRenderer iconRenderer, Identifier... advancementIds) {
      AdvancementRendererRegistryImpl.registerIcon(iconRenderer, advancementIds);
   }

   public static void registerFrame(AdvancementRenderer.FrameRenderer frameRenderer, Identifier... advancementIds) {
      AdvancementRendererRegistryImpl.registerFrame(frameRenderer, advancementIds);
   }

   public static void registerBackground(AdvancementRenderer.BackgroundRenderer backgroundRenderer, Identifier... advancementIds) {
      AdvancementRendererRegistryImpl.registerBackground(backgroundRenderer, advancementIds);
   }

   private AdvancementRenderer() {
   }

   @FunctionalInterface
   public interface BackgroundRenderer {
      void extractAdvancementBackground(AdvancementRenderContext.Background var1);

      default boolean shouldRenderOriginalBackground() {
         return false;
      }
   }

   @FunctionalInterface
   public interface FrameRenderer {
      void extractAdvancementFrame(AdvancementRenderContext.Frame var1);

      default boolean shouldRenderOriginalFrame() {
         return false;
      }

      default boolean shouldRenderTooltip() {
         return true;
      }
   }

   @FunctionalInterface
   public interface IconRenderer {
      void extractAdvancementIcon(AdvancementRenderContext.Icon var1);

      default boolean shouldRenderOriginalIcon() {
         return false;
      }
   }
}
