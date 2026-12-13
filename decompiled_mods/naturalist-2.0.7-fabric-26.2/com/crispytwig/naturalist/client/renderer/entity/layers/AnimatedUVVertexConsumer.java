package com.crispytwig.naturalist.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.VertexConsumer;
import org.jspecify.annotations.NonNull;

public class AnimatedUVVertexConsumer implements VertexConsumer {
   private final VertexConsumer delegate;
   private final float vScale;
   private final float vOffset;

   public AnimatedUVVertexConsumer(VertexConsumer delegate, int totalFrames, int currentFrame) {
      this.delegate = delegate;
      this.vScale = 1.0F / totalFrames;
      this.vOffset = (float)currentFrame / totalFrames;
   }

   public @NonNull VertexConsumer addVertex(float x, float y, float z) {
      this.delegate.addVertex(x, y, z);
      return this;
   }

   public @NonNull VertexConsumer setColor(int red, int green, int blue, int alpha) {
      this.delegate.setColor(red, green, blue, alpha);
      return this;
   }

   public @NonNull VertexConsumer setColor(int color) {
      this.delegate.setColor(color);
      return this;
   }

   public @NonNull VertexConsumer setUv(float u, float v) {
      this.delegate.setUv(u, v * this.vScale + this.vOffset);
      return this;
   }

   public @NonNull VertexConsumer setUv1(int u, int v) {
      this.delegate.setUv1(u, v);
      return this;
   }

   public @NonNull VertexConsumer setUv2(int u, int v) {
      this.delegate.setUv2(u, v);
      return this;
   }

   public @NonNull VertexConsumer setNormal(float x, float y, float z) {
      this.delegate.setNormal(x, y, z);
      return this;
   }

   public @NonNull VertexConsumer setLineWidth(float width) {
      this.delegate.setLineWidth(width);
      return this;
   }
}
