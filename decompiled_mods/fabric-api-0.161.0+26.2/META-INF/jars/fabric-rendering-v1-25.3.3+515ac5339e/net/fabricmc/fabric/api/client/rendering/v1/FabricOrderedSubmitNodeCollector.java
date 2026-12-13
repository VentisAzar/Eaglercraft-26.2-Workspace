package net.fabricmc.fabric.api.client.rendering.v1;

import net.minecraft.client.renderer.feature.submit.SubmitNode;

public interface FabricOrderedSubmitNodeCollector {
   default <T extends SubmitNode> void submitCustom(SubmitRenderPhase<T> phase, T node) {
      throw new UnsupportedOperationException("Implemented via mixin");
   }
}
