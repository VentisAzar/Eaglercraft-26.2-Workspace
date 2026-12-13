package net.fabricmc.fabric.api.client.renderer.v1.mesh;

import java.util.function.Consumer;

public interface MutableMesh extends MeshView {
   QuadEmitter emitter();

   void forEachMutable(Consumer<? super MutableQuadView> var1);

   Mesh immutableCopy();

   void clear();
}
