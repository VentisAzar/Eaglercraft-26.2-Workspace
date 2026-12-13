package net.fabricmc.fabric.api.client.renderer.v1.render;

import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;

public interface FabricLayerRenderState {
   default QuadEmitter emitter() {
      throw new AssertionError("Implemented in mixin.");
   }
}
