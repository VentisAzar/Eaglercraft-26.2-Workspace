package net.fabricmc.fabric.api.client.rendering.v1;

import java.util.function.Function;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.feature.phase.FeatureRenderPhase;
import net.minecraft.client.renderer.feature.submit.SubmitNode;

public class SubmitRenderPhase<T extends SubmitNode> {
   private final Function<SubmitNodeCollection, FeatureRenderPhase<T>> phaseGetter;

   public SubmitRenderPhase(Function<SubmitNodeCollection, FeatureRenderPhase<T>> phaseGetter) {
      this.phaseGetter = phaseGetter;
   }

   public void submit(SubmitNodeCollection collection, T node) {
      this.phaseGetter.apply(collection).submit(node);
   }
}
