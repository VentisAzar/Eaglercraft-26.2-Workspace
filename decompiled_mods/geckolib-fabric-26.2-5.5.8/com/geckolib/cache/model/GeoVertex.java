package com.geckolib.cache.model;

public record GeoVertex(float posX, float posY, float posZ, float texU, float texV) {
   public GeoVertex(double x, double y, double z) {
      this((float)x, (float)y, (float)z, 0.0F, 0.0F);
   }

   public GeoVertex withUVs(double texU, double texV) {
      return texU == this.texU && texV == this.texV ? this : new GeoVertex(this.posX, this.posY, this.posZ, (float)texU, (float)texV);
   }
}
