package com.finndog.moogs_structures.world.structures.terrainadaptation.beardifier;

import com.finndog.moogs_structures.mixins.terrainadaptation.BeardifierAccessor;
import com.finndog.moogs_structures.world.structures.terrainadaptation.EnhancedTerrainAdaptation;
import com.finndog.moogs_structures.world.structures.terrainadaptation.EnhancedTerrainAdaptationStructure;
import com.finndog.moogs_structures.world.structures.terrainadaptation.PoolElementAdaptationOverride;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Beardifier;
import net.minecraft.world.level.levelgen.DensityFunction.FunctionContext;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pools.JigsawJunction;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool.Projection;

public class EnhancedBeardifierHelper {
   public static Beardifier forStructuresInChunk(StructureManager structureManager, ChunkPos chunkPos, Beardifier original) {
      ObjectList<EnhancedBeardifierRigid> enhancedBeardifierRigidList = new ObjectArrayList(10);
      ObjectList<EnhancedJigsawJunction> enhancedJunctionList = new ObjectArrayList(10);
      int chunkMinBlockX = chunkPos.getMinBlockX();
      int chunkMinBlockZ = chunkPos.getMinBlockZ();

      for (StructureStart structureStart : structureManager.startsForStructure(chunkPos, structure -> structure instanceof EnhancedTerrainAdaptationStructure)) {
         EnhancedTerrainAdaptation structureAdaptation = ((EnhancedTerrainAdaptationStructure)structureStart.getStructure()).getEnhancedTerrainAdaptation();
         int kernelRadius = structureAdaptation.getKernelRadius();

         for (StructurePiece structurePiece : structureStart.getPieces()) {
            if (structurePiece instanceof PoolElementStructurePiece poolPiece
               && poolPiece.getElement() instanceof PoolElementAdaptationOverride override
               && override.moogs_structures_getAdaptationOverride().isPresent()) {
               kernelRadius = Math.max(kernelRadius, override.moogs_structures_getAdaptationOverride().get().getKernelRadius());
            }
         }

         int maxKernelRadius = kernelRadius;
         if (maxKernelRadius > 0) {
            for (StructurePiece nearbyPiece : structureStart.getPieces()
               .stream()
               .filter(structurePiece -> structurePiece.isCloseToChunk(chunkPos, maxKernelRadius))
               .toList()) {
               if (nearbyPiece instanceof PoolElementStructurePiece poolElementPiece) {
                  Projection projection = poolElementPiece.getElement().getProjection();
                  EnhancedTerrainAdaptation pieceAdaptation = structureAdaptation;
                  if (poolElementPiece.getElement() instanceof PoolElementAdaptationOverride override
                     && override.moogs_structures_getAdaptationOverride().isPresent()) {
                     pieceAdaptation = override.moogs_structures_getAdaptationOverride().get();
                  }

                  if (pieceAdaptation != EnhancedTerrainAdaptation.NONE) {
                     int pieceKernelRadius = pieceAdaptation.getKernelRadius();
                     if (projection == Projection.RIGID) {
                        enhancedBeardifierRigidList.add(
                           new EnhancedBeardifierRigid(
                              poolElementPiece.getBoundingBox(), pieceAdaptation, poolElementPiece.getGroundLevelDelta(), poolElementPiece.getRotation()
                           )
                        );
                     } else {
                        for (JigsawJunction jigsawJunction : poolElementPiece.getJunctions()) {
                           int sourceX = jigsawJunction.getSourceX();
                           int sourceZ = jigsawJunction.getSourceZ();
                           if (sourceX > chunkMinBlockX - pieceKernelRadius
                              && sourceZ > chunkMinBlockZ - pieceKernelRadius
                              && sourceX < chunkMinBlockX + 15 + pieceKernelRadius
                              && sourceZ < chunkMinBlockZ + 15 + pieceKernelRadius) {
                              enhancedJunctionList.add(new EnhancedJigsawJunction(jigsawJunction, pieceAdaptation));
                           }
                        }
                     }
                  }
               } else if (structureAdaptation != EnhancedTerrainAdaptation.NONE) {
                  enhancedBeardifierRigidList.add(new EnhancedBeardifierRigid(nearbyPiece.getBoundingBox(), structureAdaptation, 0, Rotation.NONE));
               }
            }
         }
      }

      Beardifier target = original;
      if (target == Beardifier.EMPTY) {
         if (enhancedBeardifierRigidList.isEmpty() && enhancedJunctionList.isEmpty()) {
            return original;
         }

         target = new Beardifier(List.of(), List.of(), null);
      }

      BeardifierAccessor accessor = (BeardifierAccessor)target;
      accessor.setAffectedBox(computeEnhancedAffectedBox(enhancedBeardifierRigidList, enhancedJunctionList, accessor.getAffectedBox()));
      EnhancedBeardifierData enhancedBeardifier = (EnhancedBeardifierData)target;
      enhancedBeardifier.moogs_structures_setEnhancedPieces(enhancedBeardifierRigidList);
      enhancedBeardifier.moogs_structures_setEnhancedJunctions(enhancedJunctionList);
      return target;
   }

   private static BoundingBox computeEnhancedAffectedBox(
      ObjectList<EnhancedBeardifierRigid> rigids, ObjectList<EnhancedJigsawJunction> junctions, BoundingBox originalBox
   ) {
      BoundingBox box = originalBox;
      ObjectListIterator var4 = rigids.iterator();

      while (var4.hasNext()) {
         EnhancedBeardifierRigid rigid = (EnhancedBeardifierRigid)var4.next();
         int radius = Math.max(1, rigid.pieceTerrainAdaptation().getKernelRadius());
         BoundingBox pieceBox = rigid.pieceBoundingBox().inflatedBy(radius);
         box = box == null ? pieceBox : BoundingBox.encapsulating(box, pieceBox);
      }

      var4 = junctions.iterator();

      while (var4.hasNext()) {
         EnhancedJigsawJunction junction = (EnhancedJigsawJunction)var4.next();
         JigsawJunction jigsawJunction = junction.jigsawJunction();
         int radius = Math.max(1, junction.pieceTerrainAdaptation().getKernelRadius());
         BoundingBox junctionBox = new BoundingBox(new BlockPos(jigsawJunction.getSourceX(), jigsawJunction.getSourceGroundY(), jigsawJunction.getSourceZ()))
            .inflatedBy(radius);
         box = box == null ? junctionBox : BoundingBox.encapsulating(box, junctionBox);
      }

      return box;
   }

   public static double computeDensity(FunctionContext ctx, double density, EnhancedBeardifierData data) {
      int x = ctx.blockX();
      int y = ctx.blockY();
      int z = ctx.blockZ();
      ObjectList<EnhancedBeardifierRigid> pieces = data.moogs_structures_getEnhancedPieces();
      if (pieces != null) {
         ObjectListIterator junctions = pieces.iterator();

         while (junctions.hasNext()) {
            EnhancedBeardifierRigid rigid = (EnhancedBeardifierRigid)junctions.next();
            BoundingBox originalBox = rigid.pieceBoundingBox();
            BoundingBox pieceBoundingBox = originalBox;
            EnhancedTerrainAdaptation adaptation = rigid.pieceTerrainAdaptation();
            Rotation pieceRotation = rigid.rotation();
            Optional<EnhancedTerrainAdaptation.Band> bandOpt = adaptation.getBand();
            if (!bandOpt.isPresent() || !bandOpt.get().pieceHeights().isPresent() || bandOpt.get().pieceHeights().get().contains(originalBox.getYSpan())) {
               pieceBoundingBox = pieceBoundingBox.moved(0, (int)adaptation.getBottomOffset(), 0);
               Axis xPaddingDirection = pieceRotation.rotate(Direction.EAST).getAxis();
               int xPadding = xPaddingDirection == Axis.X ? adaptation.getPadding().x() : adaptation.getPadding().z();
               int zPadding = xPaddingDirection == Axis.X ? adaptation.getPadding().z() : adaptation.getPadding().x();
               pieceBoundingBox = pieceBoundingBox.inflatedBy(xPadding, 0, zPadding);
               if (bandOpt.isPresent()) {
                  EnhancedTerrainAdaptation.Band band = bandOpt.get();
                  int floor = originalBox.minY() + (int)adaptation.getBottomOffset();
                  pieceBoundingBox = new BoundingBox(
                     pieceBoundingBox.minX(),
                     floor + band.bottom(),
                     pieceBoundingBox.minZ(),
                     pieceBoundingBox.maxX(),
                     floor + band.top(),
                     pieceBoundingBox.maxZ()
                  );
               } else {
                  if (adaptation.getPadding().top() != 0) {
                     pieceBoundingBox = new BoundingBox(
                        pieceBoundingBox.minX(),
                        pieceBoundingBox.minY(),
                        pieceBoundingBox.minZ(),
                        pieceBoundingBox.maxX(),
                        pieceBoundingBox.maxY() + adaptation.getPadding().top(),
                        pieceBoundingBox.maxZ()
                     );
                  }

                  if (adaptation.getPadding().bottom() != 0) {
                     pieceBoundingBox = new BoundingBox(
                        pieceBoundingBox.minX(),
                        pieceBoundingBox.minY() - adaptation.getPadding().bottom(),
                        pieceBoundingBox.minZ(),
                        pieceBoundingBox.maxX(),
                        pieceBoundingBox.maxY(),
                        pieceBoundingBox.maxZ()
                     );
                  }
               }

               int xDistanceToBoundingBox = Math.max(0, Math.max(pieceBoundingBox.minX() - x, x - pieceBoundingBox.maxX()));
               int yDistanceToBoundingBox = Math.max(0, Math.max(pieceBoundingBox.minY() - y, y - pieceBoundingBox.maxY()));
               int zDistanceToBoundingBox = Math.max(0, Math.max(pieceBoundingBox.minZ() - z, z - pieceBoundingBox.maxZ()));
               int yDistanceToPieceBottom = y - pieceBoundingBox.minY();
               double densityFactor = adaptation.computeDensityFactor(
                     xDistanceToBoundingBox, yDistanceToBoundingBox, zDistanceToBoundingBox, yDistanceToPieceBottom
                  )
                  * 0.8;
               density += densityFactor;
            }
         }
      }

      ObjectList<EnhancedJigsawJunction> junctions = data.moogs_structures_getEnhancedJunctions();
      if (junctions != null) {
         ObjectListIterator var25 = junctions.iterator();

         while (var25.hasNext()) {
            EnhancedJigsawJunction enhancedJigsawJunction = (EnhancedJigsawJunction)var25.next();
            JigsawJunction jigsawJunction = enhancedJigsawJunction.jigsawJunction();
            EnhancedTerrainAdaptation adaptation = enhancedJigsawJunction.pieceTerrainAdaptation();
            if (!adaptation.getBand().isPresent()) {
               int groundY = jigsawJunction.getSourceGroundY() + (int)adaptation.getBottomOffset();
               int xDistanceToJunction = x - jigsawJunction.getSourceX();
               int yDistanceToJunction = y - groundY;
               int zDistanceToJunction = z - jigsawJunction.getSourceZ();
               double densityFactor = adaptation.computeDensityFactor(xDistanceToJunction, yDistanceToJunction, zDistanceToJunction, yDistanceToJunction) * 0.4;
               density += densityFactor;
            }
         }
      }

      return density;
   }
}
