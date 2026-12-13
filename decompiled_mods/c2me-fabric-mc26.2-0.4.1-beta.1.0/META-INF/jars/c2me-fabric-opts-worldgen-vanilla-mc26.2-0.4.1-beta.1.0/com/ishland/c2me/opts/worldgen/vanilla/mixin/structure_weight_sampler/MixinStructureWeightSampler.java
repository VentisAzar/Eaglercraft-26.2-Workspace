package com.ishland.c2me.opts.worldgen.vanilla.mixin.structure_weight_sampler;

import java.util.List;
import net.minecraft.world.level.levelgen.Beardifier;
import net.minecraft.world.level.levelgen.Beardifier.Rigid;
import net.minecraft.world.level.levelgen.DensityFunction.FunctionContext;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pools.JigsawJunction;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Beardifier.class)
public abstract class MixinStructureWeightSampler {
   @Shadow
   @Final
   private List<Rigid> pieces;
   @Shadow
   @Final
   private List<JigsawJunction> junctions;
   @Shadow
   @Final
   @Nullable
   private BoundingBox affectedBox;
   @Unique
   private Rigid[] c2me$pieceArray;
   @Unique
   private JigsawJunction[] c2me$junctionArray;

   @Shadow
   private static double getBeardContribution(int x, int y, int z, int yy) {
      throw new AbstractMethodError();
   }

   @Unique
   private void c2me$initArrays() {
      this.c2me$pieceArray = this.pieces.toArray(Rigid[]::new);
      this.c2me$junctionArray = this.junctions.toArray(JigsawJunction[]::new);
   }

   @Overwrite
   public double compute(FunctionContext pos) {
      if (this.affectedBox == null) {
         return 0.0;
      }

      int x = pos.blockX();
      int y = pos.blockY();
      int z = pos.blockZ();
      if (!this.affectedBox.isInside(x, y, z)) {
         return 0.0;
      }

      if (this.c2me$pieceArray == null || this.c2me$junctionArray == null) {
         this.c2me$initArrays();
      }

      double d = 0.0;

      for (Rigid piece : this.c2me$pieceArray) {
         BoundingBox blockBox = piece.box();
         int m = Math.max(0, Math.max(blockBox.minX() - x, x - blockBox.maxX()));
         int n = Math.max(0, Math.max(blockBox.minZ() - z, z - blockBox.maxZ()));
         int o = blockBox.minY() + piece.groundLevelDelta();
         int p = y - o;

         d += switch (piece.terrainAdjustment()) {
            case NONE -> 0.0;
            case BURY -> getBuryContribution(m, p / 2.0, n);
            case BEARD_THIN -> getBeardContribution(m, p, n, p) * 0.8;
            case BEARD_BOX -> getBeardContribution(m, Math.max(0, Math.max(o - y, y - blockBox.maxY())), n, p) * 0.8;
            case ENCAPSULATE -> getBuryContribution(m / 2.0, Math.max(0, Math.max(blockBox.minY() - y, y - blockBox.maxY())) / 2.0, n / 2.0) * 0.8;
            default -> throw new MatchException(null, null);
         };
      }

      for (JigsawJunction jigsawJunction : this.c2me$junctionArray) {
         int r = x - jigsawJunction.getSourceX();
         int l = y - jigsawJunction.getSourceGroundY();
         int m = z - jigsawJunction.getSourceZ();
         d += getBeardContribution(r, l, m, l) * 0.4;
      }

      return d;
   }

   @Overwrite
   private static double getBuryContribution(double x, double y, double z) {
      double d = Math.sqrt(x * x + y * y + z * z);
      return d > 6.0 ? 0.0 : 1.0 - d / 6.0;
   }
}
