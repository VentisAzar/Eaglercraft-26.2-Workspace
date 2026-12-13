package com.ishland.c2me.opts.worldgen.vanilla.mixin.tlcache;

import it.unimi.dsi.fastutil.objects.Object2BooleanLinkedOpenHashMap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Block.class)
public class MixinBlock {
   @Unique
   private static final ThreadLocal<Object2BooleanLinkedOpenHashMap<VoxelShape>> c2me$full_cube_shape_cache_tl = ThreadLocal.withInitial(
      () -> new Object2BooleanLinkedOpenHashMap<VoxelShape>(256, 0.25F) {
         protected void rehash(int newN) {
            if (newN > this.n) {
               super.rehash(newN);
            }
         }
      }
   );

   @Overwrite
   public static boolean isShapeFullBlock(VoxelShape shape) {
      Object2BooleanLinkedOpenHashMap<VoxelShape> map = c2me$full_cube_shape_cache_tl.get();
      if (map.containsKey(shape)) {
         return map.getAndMoveToFirst(shape);
      }

      boolean uncached = !Shapes.joinIsNotEmpty(Shapes.block(), shape, BooleanOp.NOT_SAME);
      if (map.size() >= 256) {
         map.removeLastBoolean();
      }

      map.putAndMoveToFirst(shape, uncached);
      return uncached;
   }
}
