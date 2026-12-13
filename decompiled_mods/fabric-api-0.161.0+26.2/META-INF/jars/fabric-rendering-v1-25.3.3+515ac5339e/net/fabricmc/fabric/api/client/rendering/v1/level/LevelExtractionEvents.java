package net.fabricmc.fabric.api.client.rendering.v1.level;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.phys.HitResult;
import org.jspecify.annotations.Nullable;

public class LevelExtractionEvents {
   public static final Event<LevelExtractionEvents.AfterBlockOutlineExtraction> AFTER_BLOCK_OUTLINE_EXTRACTION = EventFactory.createArrayBacked(
      LevelExtractionEvents.AfterBlockOutlineExtraction.class, callbacks -> (context, hit) -> {
         for (LevelExtractionEvents.AfterBlockOutlineExtraction callback : callbacks) {
            callback.afterBlockOutlineExtraction(context, hit);
         }
      }
   );
   public static final Event<LevelExtractionEvents.EndExtraction> END_EXTRACTION = EventFactory.createArrayBacked(
      LevelExtractionEvents.EndExtraction.class, callbacks -> context -> {
         for (LevelExtractionEvents.EndExtraction callback : callbacks) {
            callback.endExtraction(context);
         }
      }
   );

   @FunctionalInterface
   public interface AfterBlockOutlineExtraction {
      void afterBlockOutlineExtraction(LevelExtractionContext var1, @Nullable HitResult var2);
   }

   @FunctionalInterface
   public interface EndExtraction {
      void endExtraction(LevelExtractionContext var1);
   }
}
