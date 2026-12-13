package net.fabricmc.fabric.impl.client.renderer;

import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.MutableQuadView;

public abstract class MovingBlockQuadConsumer implements Consumer<MutableQuadView> {
   protected int outlineColor;

   public void outlineColor(int outlineColor) {
      this.outlineColor = outlineColor;
   }
}
