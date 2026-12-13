package com.ishland.c2me.base.mixin.access;

import java.util.List;
import net.minecraft.world.level.levelgen.Beardifier;
import net.minecraft.world.level.levelgen.Beardifier.Rigid;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pools.JigsawJunction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Beardifier.class)
public interface IStructureWeightSampler {
   @Accessor("pieces")
   List<Rigid> getPiecesList();

   @Accessor("junctions")
   List<JigsawJunction> getJunctionsList();

   @Accessor("affectedBox")
   BoundingBox getAffectedBox();

   @Accessor("BEARD_KERNEL")
   static float[] getSTRUCTURE_WEIGHT_TABLE() {
      throw new AbstractMethodError();
   }
}
