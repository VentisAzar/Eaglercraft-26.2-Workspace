package net.fabricmc.fabric.api.client.renderer.v1.mesh;

import java.util.function.Consumer;
import org.jetbrains.annotations.Range;

public interface MeshView {
   @Range(from = 0L, to = 2147483647L) int size();

   void forEach(Consumer<? super QuadView> var1);

   void outputTo(QuadEmitter var1);
}
