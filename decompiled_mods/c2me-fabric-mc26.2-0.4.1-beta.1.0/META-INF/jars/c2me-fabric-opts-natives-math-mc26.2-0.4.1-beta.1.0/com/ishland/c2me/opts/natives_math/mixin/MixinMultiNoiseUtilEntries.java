package com.ishland.c2me.opts.natives_math.mixin;

import com.ishland.c2me.opts.natives_math.common.Bindings;
import com.ishland.c2me.opts.natives_math.common.BindingsTemplate;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.datafixers.util.Pair;
import java.lang.foreign.Arena;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Climate.ParameterList;
import net.minecraft.world.level.biome.Climate.ParameterPoint;
import net.minecraft.world.level.biome.Climate.RTree;
import net.minecraft.world.level.biome.Climate.TargetPoint;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParameterList.class)
public class MixinMultiNoiseUtilEntries<T> {
   @Shadow
   @Final
   private RTree<T> index;
   @Unique
   private final Arena c2me$arena = Arena.ofAuto();
   @Unique
   private BindingsTemplate.NativeBiomeSearchTree c2me$nativesMathSearchTree;
   @Unique
   private long c2me$nativesMathSearchTreePtr;

   @Inject(method = "<init>", at = @At("RETURN"))
   private void postInit(List<Pair<ParameterPoint, T>> entries, CallbackInfo ci) {
      if (entries.getFirst().getSecond() instanceof Holder<?> entry) {
         BindingsTemplate.NativeBiomeSearchTree result = BindingsTemplate.biome_search_tree_node$create(this.c2me$arena, this.index);
         this.c2me$nativesMathSearchTree = result;
         this.c2me$nativesMathSearchTreePtr = result.segment().address();
      }
   }

   @WrapMethod(method = "findValueIndex(Lnet/minecraft/world/level/biome/Climate$TargetPoint;)Ljava/lang/Object;")
   private T postSample(TargetPoint point, Operation<T> original) {
      if (this.c2me$nativesMathSearchTree != null) {
         int index = Bindings.c2me_natives_biome_search_tree_calc_args(
            this.c2me$nativesMathSearchTreePtr,
            this.c2me$nativesMathSearchTree.node_c(),
            this.c2me$nativesMathSearchTree.tree_depth(),
            c2me$toShortSaturating(point.temperature()),
            c2me$toShortSaturating(point.humidity()),
            c2me$toShortSaturating(point.continentalness()),
            c2me$toShortSaturating(point.erosion()),
            c2me$toShortSaturating(point.depth()),
            c2me$toShortSaturating(point.weirdness()),
            (short)0
         );
         return (T)this.c2me$nativesMathSearchTree.biomes()[index];
      } else {
         return (T)original.call(new Object[]{point});
      }
   }

   @Unique
   private static short c2me$toShortSaturating(long value) {
      if (value < -32768L) {
         return -32768;
      } else {
         return value > 32767L ? 32767 : (short)value;
      }
   }
}
