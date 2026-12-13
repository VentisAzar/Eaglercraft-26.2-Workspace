package net.fabricmc.fabric.impl.client.rendering;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.renderer.feature.FeatureRenderer;
import net.minecraft.client.renderer.feature.FeatureRendererMap;
import net.minecraft.client.renderer.feature.FeatureRendererType;
import net.minecraft.client.renderer.feature.submit.SubmitNode;

public class FeatureRendererRegistryImpl {
   private static final List<FeatureRendererRegistryImpl.FeatureRendererRegistration<?>> featureRenderers = new ArrayList<>();

   public static <T extends SubmitNode> void register(FeatureRendererType<T> type, Supplier<FeatureRenderer<T>> renderer) {
      featureRenderers.add(new FeatureRendererRegistryImpl.FeatureRendererRegistration<>(type, renderer));
   }

   public static void registerRenderers(FeatureRendererMap map) {
      for (FeatureRendererRegistryImpl.FeatureRendererRegistration<?> feature : featureRenderers) {
         feature.register(map);
      }
   }

   private record FeatureRendererRegistration<T extends SubmitNode>(FeatureRendererType<T> type, Supplier<FeatureRenderer<T>> renderer) {
      private void register(FeatureRendererMap map) {
         map.put(this.type(), this.renderer().get());
      }
   }
}
