package net.fabricmc.fabric.api.client.rendering.v1;

import java.util.function.Supplier;
import net.fabricmc.fabric.impl.client.rendering.FeatureRendererRegistryImpl;
import net.minecraft.client.renderer.feature.FeatureRenderer;
import net.minecraft.client.renderer.feature.FeatureRendererType;
import net.minecraft.client.renderer.feature.submit.SubmitNode;

public final class FeatureRendererRegistry {
   private FeatureRendererRegistry() {
   }

   public static <T extends SubmitNode> void register(FeatureRendererType<T> type, Supplier<FeatureRenderer<T>> renderer) {
      FeatureRendererRegistryImpl.register(type, renderer);
   }
}
