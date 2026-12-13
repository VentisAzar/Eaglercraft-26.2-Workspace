package net.fabricmc.fabric.api.client.renderer.v1.model;

import java.util.List;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.Mesh;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadView;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.geometry.BakedQuad.MaterialFlags;

public final class MeshQuadCollection extends QuadCollection {
   private final Mesh mesh;
   private @MaterialFlags int materialFlags = -1;

   public MeshQuadCollection(Mesh mesh) {
      super(List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of());
      this.mesh = mesh;
   }

   public Mesh getMesh() {
      return this.mesh;
   }

   private static @MaterialFlags int computeMaterialFlags(Mesh mesh) {
      var quadConsumer = new Consumer<QuadView>() {
         @MaterialFlags int flags = 0;

         public void accept(QuadView quad) {
            this.flags = this.flags | ModelHelper.computeMaterialFlags(quad);
         }
      };
      mesh.forEach(quadConsumer);
      return quadConsumer.flags;
   }

   public @MaterialFlags int materialFlags() {
      if (this.materialFlags == -1) {
         this.materialFlags = computeMaterialFlags(this.mesh);
      }

      return this.materialFlags;
   }
}
