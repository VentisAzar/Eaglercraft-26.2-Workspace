package eu.midnightdust.cullleaves.mixin;

import eu.midnightdust.cullleaves.CullLeavesClient;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelBlockRenderer.class)
public class MixinBlockModelRenderer {
   @Inject(at = @At("HEAD"), method = "tesselateBlock", cancellable = true)
   private void cullleaves$cancelRendering(
      BlockQuadOutput output,
      float x,
      float y,
      float z,
      BlockAndTintGetter world,
      BlockPos pos,
      BlockState state,
      BlockStateModel model,
      long seed,
      CallbackInfo ci
   ) {
      if (state.getBlock() instanceof LeavesBlock && CullLeavesClient.shouldHideBlock(world, pos)) {
         ci.cancel();
      }
   }
}
