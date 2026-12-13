package net.caffeinemc.mods.sodium.client.render.frapi;

import java.util.function.Consumer;
import net.caffeinemc.mods.sodium.client.render.frapi.mesh.MutableMeshImpl;
import net.caffeinemc.mods.sodium.client.render.frapi.render.NonTerrainBlockRenderContext;
import net.caffeinemc.mods.sodium.client.render.frapi.wrapper.ExtendedMutableQuadViewImpl;
import net.caffeinemc.mods.sodium.client.render.frapi.wrapper.MutableQuadViewWrapper;
import net.caffeinemc.mods.sodium.client.render.model.EncodingFormat;
import net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl;
import net.fabricmc.fabric.api.client.renderer.v1.Renderer;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.MutableMesh;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.MutableQuadView;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.client.renderer.v1.render.AltModelBlockRenderer;
import net.minecraft.client.color.block.BlockColors;

public class SodiumRenderer implements Renderer {
   public static final SodiumRenderer INSTANCE = new SodiumRenderer();
   public static final Consumer<MutableQuadViewImpl> BUFFERER = quad -> ((ExtendedMutableQuadViewImpl)quad).getWrapper().transformAndEmit();

   private SodiumRenderer() {
   }

   public QuadEmitter quadEmitter(final Consumer<? super MutableQuadView> consumer) {
      final MutableQuadViewWrapper wrapper = new MutableQuadViewWrapper(null);
      MutableQuadViewImpl impl = new MutableQuadViewImpl() {
         {
            this.data = new int[EncodingFormat.TOTAL_STRIDE];
            this.clear();
         }

         @Override
         public void emitDirectly() {
            consumer.accept(wrapper);
         }
      };
      wrapper.setDelegate(impl);
      return wrapper;
   }

   public MutableMesh mutableMesh() {
      return new MutableMeshImpl();
   }

   public AltModelBlockRenderer altModelBlockRenderer(boolean ambientOcclusion, boolean cull, BlockColors blockColors) {
      return new NonTerrainBlockRenderContext(ambientOcclusion, cull, blockColors);
   }
}
