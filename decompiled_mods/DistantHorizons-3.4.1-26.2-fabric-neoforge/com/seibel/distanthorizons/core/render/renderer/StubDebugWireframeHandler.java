package com.seibel.distanthorizons.core.render.renderer;

import com.seibel.distanthorizons.core.config.types.ConfigEntry;

public class StubDebugWireframeHandler extends DebugWireframeHandler {
   @Override
   public void makeParticle(DebugWireframeHandler.BoxParticle particle) {
   }

   @Override
   public void register(IDebugRenderable renderable, ConfigEntry<Boolean> config) {
   }

   @Override
   public void addRenderer(IDebugRenderable renderable, ConfigEntry<Boolean> config) {
   }

   @Override
   public void unregister(IDebugRenderable renderable, ConfigEntry<Boolean> config) {
   }

   @Override
   public void removeRenderer(IDebugRenderable renderable, ConfigEntry<Boolean> config) {
   }

   @Override
   public void clearRenderables() {
   }
}
