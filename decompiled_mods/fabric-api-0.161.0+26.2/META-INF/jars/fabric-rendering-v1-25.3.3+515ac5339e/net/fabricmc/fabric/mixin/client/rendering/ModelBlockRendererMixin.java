package net.fabricmc.fabric.mixin.client.rendering;

import it.unimi.dsi.fastutil.ints.IntList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockTintsFactory;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ModelBlockRenderer.class)
public abstract class ModelBlockRendererMixin {
   @Shadow
   @Final
   private IntList computedTintValues;
   @Shadow
   @Final
   private List<@Nullable BlockTintSource> tintSources;

   @Inject(
      method = "computeTintColor(Lnet/minecraft/client/renderer/block/BlockAndTintGetter;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;I)I",
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/block/ModelBlockRenderer;tintSourcesInitialized:Z", opcode = 181, shift = Shift.AFTER)
   )
   private void injectFactoryTintCacheLoading(BlockAndTintGetter level, BlockState state, BlockPos pos, int tintIndex, CallbackInfoReturnable<Integer> cir) {
      if (this.tintSources.isEmpty()) {
         BlockTintsFactory factory = BlockColorRegistry.getFactory(state);
         if (factory != null) {
            factory.collect(state, level, pos, this.computedTintValues);
         }

         if (!this.computedTintValues.isEmpty()) {
            for (int i = 0; i < this.computedTintValues.size(); i++) {
               this.tintSources.add(null);
            }
         }
      }
   }
}
