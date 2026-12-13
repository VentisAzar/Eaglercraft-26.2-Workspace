package net.fabricmc.fabric.api.client.rendering.v1.level;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;

public final class LevelRenderEvents {
   public static final Event<LevelRenderEvents.StartMain> START_MAIN = EventFactory.createArrayBacked(
      LevelRenderEvents.StartMain.class, callbacks -> context -> {
         for (LevelRenderEvents.StartMain callback : callbacks) {
            callback.startMain(context);
         }
      }
   );
   public static final Event<LevelRenderEvents.AfterOpaqueTerrain> AFTER_OPAQUE_TERRAIN = EventFactory.createArrayBacked(
      LevelRenderEvents.AfterOpaqueTerrain.class, callbacks -> context -> {
         for (LevelRenderEvents.AfterOpaqueTerrain callback : callbacks) {
            callback.afterOpaqueTerrain(context);
         }
      }
   );
   public static final Event<LevelRenderEvents.CollectSubmits> COLLECT_SUBMITS = EventFactory.createArrayBacked(
      LevelRenderEvents.CollectSubmits.class, callbacks -> context -> {
         for (LevelRenderEvents.CollectSubmits callback : callbacks) {
            callback.collectSubmits(context);
         }
      }
   );
   public static final Event<LevelRenderEvents.AfterSolidFeatures> AFTER_SOLID_FEATURES = EventFactory.createArrayBacked(
      LevelRenderEvents.AfterSolidFeatures.class, callbacks -> context -> {
         for (LevelRenderEvents.AfterSolidFeatures callback : callbacks) {
            callback.afterSolidFeatures(context);
         }
      }
   );
   public static final Event<LevelRenderEvents.AfterTranslucentFeatures> AFTER_TRANSLUCENT_FEATURES = EventFactory.createArrayBacked(
      LevelRenderEvents.AfterTranslucentFeatures.class, callbacks -> context -> {
         for (LevelRenderEvents.AfterTranslucentFeatures callback : callbacks) {
            callback.afterTranslucentFeatures(context);
         }
      }
   );
   public static final Event<LevelRenderEvents.BeforeBlockOutline> BEFORE_BLOCK_OUTLINE = EventFactory.createArrayBacked(
      LevelRenderEvents.BeforeBlockOutline.class, callbacks -> (context, outlineRenderState) -> {
         boolean shouldRender = true;

         for (LevelRenderEvents.BeforeBlockOutline callback : callbacks) {
            if (!callback.beforeBlockOutline(context, outlineRenderState)) {
               shouldRender = false;
            }
         }

         return shouldRender;
      }
   );
   public static final Event<LevelRenderEvents.BeforeGizmos> BEFORE_GIZMOS = EventFactory.createArrayBacked(
      LevelRenderEvents.BeforeGizmos.class, callbacks -> context -> {
         for (LevelRenderEvents.BeforeGizmos callback : callbacks) {
            callback.beforeGizmos(context);
         }
      }
   );
   public static final Event<LevelRenderEvents.BeforeTranslucentTerrain> BEFORE_TRANSLUCENT_TERRAIN = EventFactory.createArrayBacked(
      LevelRenderEvents.BeforeTranslucentTerrain.class, callbacks -> context -> {
         for (LevelRenderEvents.BeforeTranslucentTerrain callback : callbacks) {
            callback.beforeTranslucentTerrain(context);
         }
      }
   );
   public static final Event<LevelRenderEvents.AfterTranslucentTerrain> AFTER_TRANSLUCENT_TERRAIN = EventFactory.createArrayBacked(
      LevelRenderEvents.AfterTranslucentTerrain.class, callbacks -> context -> {
         for (LevelRenderEvents.AfterTranslucentTerrain callback : callbacks) {
            callback.afterTranslucentTerrain(context);
         }
      }
   );
   public static final Event<LevelRenderEvents.EndMain> END_MAIN = EventFactory.createArrayBacked(LevelRenderEvents.EndMain.class, callbacks -> context -> {
      for (LevelRenderEvents.EndMain callback : callbacks) {
         callback.endMain(context);
      }
   });
   @Deprecated
   public static final Event<LevelExtractionEvents.AfterBlockOutlineExtraction> AFTER_BLOCK_OUTLINE_EXTRACTION = LevelExtractionEvents.AFTER_BLOCK_OUTLINE_EXTRACTION;
   @Deprecated
   public static final Event<LevelExtractionEvents.EndExtraction> END_EXTRACTION = LevelExtractionEvents.END_EXTRACTION;

   private LevelRenderEvents() {
   }

   @FunctionalInterface
   public interface AfterOpaqueTerrain {
      void afterOpaqueTerrain(LevelTerrainRenderContext var1);
   }

   @FunctionalInterface
   public interface AfterSolidFeatures {
      void afterSolidFeatures(LevelRenderContext var1);
   }

   @FunctionalInterface
   public interface AfterTranslucentFeatures {
      void afterTranslucentFeatures(LevelRenderContext var1);
   }

   @FunctionalInterface
   public interface AfterTranslucentTerrain {
      void afterTranslucentTerrain(LevelRenderContext var1);
   }

   @FunctionalInterface
   public interface BeforeBlockOutline {
      boolean beforeBlockOutline(LevelRenderContext var1, BlockOutlineRenderState var2);
   }

   @FunctionalInterface
   public interface BeforeGizmos {
      void beforeGizmos(LevelRenderContext var1);
   }

   @FunctionalInterface
   public interface BeforeTranslucentTerrain {
      void beforeTranslucentTerrain(LevelRenderContext var1);
   }

   @FunctionalInterface
   public interface CollectSubmits {
      void collectSubmits(LevelRenderContext var1);
   }

   @FunctionalInterface
   public interface EndMain {
      void endMain(LevelRenderContext var1);
   }

   @FunctionalInterface
   public interface StartMain {
      void startMain(LevelTerrainRenderContext var1);
   }
}
