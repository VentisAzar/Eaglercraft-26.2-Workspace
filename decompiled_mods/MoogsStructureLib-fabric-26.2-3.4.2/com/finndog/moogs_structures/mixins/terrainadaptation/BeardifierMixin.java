package com.finndog.moogs_structures.mixins.terrainadaptation;

import com.finndog.moogs_structures.world.structures.terrainadaptation.beardifier.EnhancedBeardifierData;
import com.finndog.moogs_structures.world.structures.terrainadaptation.beardifier.EnhancedBeardifierHelper;
import com.finndog.moogs_structures.world.structures.terrainadaptation.beardifier.EnhancedBeardifierRigid;
import com.finndog.moogs_structures.world.structures.terrainadaptation.beardifier.EnhancedJigsawJunction;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import it.unimi.dsi.fastutil.objects.ObjectList;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.levelgen.Beardifier;
import net.minecraft.world.level.levelgen.DensityFunction.FunctionContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = Beardifier.class, priority = 900)
public class BeardifierMixin implements EnhancedBeardifierData {
   @Unique
   private ObjectList<EnhancedJigsawJunction> moogs_structures_enhancedJunctions;
   @Unique
   private ObjectList<EnhancedBeardifierRigid> moogs_structures_enhancedPieces;

   @WrapMethod(method = "forStructuresInChunk")
   private static Beardifier moogs_structures_supportEnhancedTerrainAdaptations(
      StructureManager structureManager, ChunkPos chunkPos, Operation<Beardifier> original
   ) {
      return EnhancedBeardifierHelper.forStructuresInChunk(structureManager, chunkPos, (Beardifier)original.call(new Object[]{structureManager, chunkPos}));
   }

   @WrapMethod(method = "compute")
   private double moogs_structures_calculateDensity(FunctionContext ctx, Operation<Double> original) {
      return EnhancedBeardifierHelper.computeDensity(ctx, (Double)original.call(new Object[]{ctx}), this);
   }

   @Unique
   @Override
   public ObjectList<EnhancedBeardifierRigid> moogs_structures_getEnhancedPieces() {
      return this.moogs_structures_enhancedPieces;
   }

   @Unique
   @Override
   public void moogs_structures_setEnhancedPieces(ObjectList<EnhancedBeardifierRigid> pieces) {
      this.moogs_structures_enhancedPieces = pieces;
   }

   @Unique
   @Override
   public ObjectList<EnhancedJigsawJunction> moogs_structures_getEnhancedJunctions() {
      return this.moogs_structures_enhancedJunctions;
   }

   @Unique
   @Override
   public void moogs_structures_setEnhancedJunctions(ObjectList<EnhancedJigsawJunction> junctions) {
      this.moogs_structures_enhancedJunctions = junctions;
   }
}
