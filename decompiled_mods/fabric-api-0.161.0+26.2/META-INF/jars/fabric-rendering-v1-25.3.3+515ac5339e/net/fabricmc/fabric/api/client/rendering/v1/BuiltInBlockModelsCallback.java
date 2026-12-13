package net.fabricmc.fabric.api.client.rendering.v1;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.renderer.block.BuiltInBlockModels.Builder;

public interface BuiltInBlockModelsCallback {
   Event<BuiltInBlockModelsCallback> EVENT = EventFactory.createArrayBacked(BuiltInBlockModelsCallback.class, listeners -> builder -> {
      for (BuiltInBlockModelsCallback listener : listeners) {
         listener.createBlockModels(builder);
      }
   });

   void createBlockModels(Builder var1);
}
