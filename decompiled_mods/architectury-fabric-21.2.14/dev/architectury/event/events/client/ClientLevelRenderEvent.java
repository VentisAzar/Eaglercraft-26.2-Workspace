package dev.architectury.event.events.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

public interface ClientLevelRenderEvent {
   Event<ClientLevelRenderEvent.Extraction> END_EXTRACTION = EventFactory.createLoop();
   Event<ClientLevelRenderEvent.TerrainStage> AFTER_OPAQUE_BLOCKS = EventFactory.createLoop();
   Event<ClientLevelRenderEvent.Submit> COLLECT_SUBMITS = EventFactory.createLoop();
   Event<ClientLevelRenderEvent.Stage> AFTER_OPAQUE_FEATURES = EventFactory.createLoop();
   Event<ClientLevelRenderEvent.Stage> AFTER_TRANSLUCENT_FEATURES = EventFactory.createLoop();
   Event<ClientLevelRenderEvent.Stage> AFTER_TRANSLUCENT_BLOCKS = EventFactory.createLoop();
   Event<ClientLevelRenderEvent.Stage> AFTER_TRANSLUCENT_PARTICLES = EventFactory.createLoop();

   interface Extraction {
      void extract(ClientLevelRenderEvent.ExtractionContext var1);
   }

   @NonExtendable
   interface ExtractionContext extends ClientLevelRenderEvent.RenderContext {
      ClientLevel level();

      Camera camera();

      DeltaTracker deltaTracker();
   }

   @NonExtendable
   interface RenderContext {
      LevelRenderer levelRenderer();

      LevelRenderState levelRenderState();
   }

   interface Stage {
      void render(ClientLevelRenderEvent.StageContext var1);
   }

   @NonExtendable
   interface StageContext extends ClientLevelRenderEvent.RenderContext {
      PoseStack poseStack();
   }

   interface Submit {
      void collectSubmits(ClientLevelRenderEvent.SubmitContext var1);
   }

   @NonExtendable
   interface SubmitContext extends ClientLevelRenderEvent.StageContext {
      SubmitNodeCollector submitNodeCollector();
   }

   interface TerrainStage {
      void render(ClientLevelRenderEvent.RenderContext var1);
   }
}
