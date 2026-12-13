package net.caffeinemc.mods.sodium.mixin.features.render.immediate.buffer_builder.sorting;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.blaze3d.vertex.VertexSorting.DistanceFunction;
import net.caffeinemc.mods.sodium.client.util.sorting.VertexSorters;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;

@Mixin(VertexSorting.class)
public interface VertexSortingMixin {
   @ModifyExpressionValue(
      method = "<clinit>",
      at = @At(
         value = "FIELD",
         target = "Lcom/mojang/blaze3d/vertex/VertexSorting;ORTHOGRAPHIC_Z:Lcom/mojang/blaze3d/vertex/VertexSorting;",
         opcode = 179,
         shift = Shift.BEFORE
      )
   )
   private static VertexSorting modifyVertexSorting(VertexSorting original) {
      return VertexSorters.orthographicZ();
   }

   @Overwrite
   static VertexSorting byDistance(float x, float y, float z) {
      return VertexSorters.distance(x, y, z);
   }

   @Overwrite
   static VertexSorting byDistance(DistanceFunction function) {
      return VertexSorters.fallback(function);
   }
}
