package com.geckolib.cache.model;

import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class ModelProperties {
   protected final Identifier resourcePath;
   protected final String identifier;
   protected final @Nullable Float visibleBoundsWidth;
   protected final @Nullable Float visibleBoundsHeight;
   protected final @Nullable Vec3 visibleBoundsOffset;
   protected final int textureWidth;
   protected final int textureHeight;

   public ModelProperties(
      Identifier resourcePath,
      String identifier,
      @Nullable Float visibleBoundsWidth,
      @Nullable Float visibleBoundsHeight,
      @Nullable Vec3 visibleBoundsOffset,
      int textureWidth,
      int textureHeight
   ) {
      this.resourcePath = resourcePath;
      this.identifier = identifier;
      this.visibleBoundsWidth = visibleBoundsWidth;
      this.visibleBoundsHeight = visibleBoundsHeight;
      this.visibleBoundsOffset = visibleBoundsOffset;
      this.textureWidth = textureWidth;
      this.textureHeight = textureHeight;
   }

   public Identifier resourcePath() {
      return this.resourcePath;
   }

   public String identifier() {
      return this.identifier;
   }

   public @Nullable Float visibleBoundsWidth() {
      return this.visibleBoundsWidth;
   }

   public @Nullable Float visibleBoundsHeight() {
      return this.visibleBoundsHeight;
   }

   public @Nullable Vec3 visibleBoundsOffset() {
      return this.visibleBoundsOffset;
   }

   public int textureWidth() {
      return this.textureWidth;
   }

   public int textureHeight() {
      return this.textureHeight;
   }
}
