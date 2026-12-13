package net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.bsp_tree;

import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntConsumer;
import it.unimi.dsi.fastutil.ints.IntListIterator;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import java.util.Arrays;
import java.util.Random;
import net.caffeinemc.mods.sodium.api.util.ColorMixer;
import net.caffeinemc.mods.sodium.client.model.quad.properties.ModelQuadFacing;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.TranslucentGeometryCollector;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.data.TopoGraphSorting;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.quad.FullTQuad;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.quad.TQuad;
import net.caffeinemc.mods.sodium.client.render.chunk.vertex.format.ChunkVertexEncoder;
import net.caffeinemc.mods.sodium.client.util.MathUtil;
import net.caffeinemc.mods.sodium.client.util.sorting.RadixSort;
import net.minecraft.util.Mth;
import org.joml.Vector3f;
import org.joml.Vector3fc;

abstract class InnerPartitionBSPNode extends BSPNode {
   private static final int NODE_REUSE_THRESHOLD = 30;
   private static final int MAX_INTERSECTION_ATTEMPTS = 500;
   protected static final int UNALIGNED_AXIS = -1;
   final Vector3fc planeNormal;
   final int axis;
   int[] indexMap;
   int fixedIndexOffset = Integer.MIN_VALUE;
   final InnerPartitionBSPNode.NodeReuseData reuseData;
   private static final int INTERVAL_START = 2;
   private static final int INTERVAL_END = 0;
   private static final int INTERVAL_SIDE = 1;

   InnerPartitionBSPNode(InnerPartitionBSPNode.NodeReuseData reuseData, int axis) {
      this.planeNormal = ModelQuadFacing.ALIGNED_NORMALS[axis];
      this.axis = axis;
      this.reuseData = reuseData;
   }

   InnerPartitionBSPNode(InnerPartitionBSPNode.NodeReuseData reuseData, Vector3fc planeNormal) {
      this.planeNormal = planeNormal;
      this.axis = -1;
      this.reuseData = reuseData;
   }

   abstract void addPartitionPlanes(BSPWorkspace var1);

   static InnerPartitionBSPNode.NodeReuseData prepareNodeReuse(BSPWorkspace workspace, IntArrayList indexes, int depth) {
      if (workspace.prepareNodeReuse && depth == 1 && indexes.size() > 30) {
         int quadHash = 1;
         int maxIndex = -1;

         for (int i = 0; i < indexes.size(); i++) {
            int index = indexes.getInt(i);
            TQuad quad = (TQuad)workspace.get(index);
            quadHash = quadHash * 31 + quad.getQuadHash();
            maxIndex = Math.max(maxIndex, index);
         }

         return new InnerPartitionBSPNode.NodeReuseData(quadHash, BSPSortState.compressIndexes(indexes, false), indexes.size(), maxIndex);
      } else {
         return null;
      }
   }

   static InnerPartitionBSPNode attemptNodeReuse(BSPWorkspace workspace, IntArrayList newIndexes, InnerPartitionBSPNode oldNode) {
      if (oldNode != null && workspace.allowNodeReuse) {
         oldNode.indexMap = null;
         oldNode.fixedIndexOffset = Integer.MIN_VALUE;
         InnerPartitionBSPNode.NodeReuseData reuseData = oldNode.reuseData;
         if (reuseData == null) {
            return null;
         }

         if (reuseData.indexCount != newIndexes.size()) {
            return null;
         }

         int newQuadHash = 1;

         for (int i = 0; i < newIndexes.size(); i++) {
            int index = newIndexes.getInt(i);
            TQuad quad = (TQuad)workspace.get(index);
            newQuadHash = newQuadHash * 31 + quad.getQuadHash();
         }

         if (newQuadHash != reuseData.quadHash) {
            return null;
         }

         InnerPartitionBSPNode.IndexRemapper remapper = new InnerPartitionBSPNode.IndexRemapper(reuseData.maxIndex + 1, newIndexes);
         BSPSortState.decompressOrRead(reuseData.indexes, remapper);
         if (remapper.hasFixedOffset()) {
            oldNode.fixedIndexOffset = remapper.firstOffset;
         } else {
            oldNode.indexMap = remapper.indexMap;
         }

         oldNode.addPartitionPlanes(workspace);
         return oldNode;
      } else {
         return null;
      }
   }

   private static long encodeIntervalPoint(float distance, int quadIndex, int type) {
      return (long)MathUtil.floatToComparableInt(distance) << 32 | (long)type << 30 | quadIndex;
   }

   private static float decodeDistance(long encoded) {
      return MathUtil.comparableIntToFloat((int)(encoded >>> 32));
   }

   private static int decodeQuadIndex(long encoded) {
      return (int)(encoded & 1073741823L);
   }

   private static int decodeType(long encoded) {
      return (int)(encoded >>> 30) & 3;
   }

   public static void validateQuadCount(int quadCount) {
      if (quadCount * 2 > 1073741823) {
         throw new IllegalArgumentException("Too many quads: " + quadCount);
      }
   }

   static BSPNode build(BSPWorkspace workspace, IntArrayList indexes, int depth, BSPNode oldNode) {
      if (oldNode instanceof InnerPartitionBSPNode oldInnerNode) {
         InnerPartitionBSPNode reusedNode = attemptNodeReuse(workspace, indexes, oldInnerNode);
         if (reusedNode != null) {
            return reusedNode;
         }
      }

      ReferenceArrayList<Partition> partitions = new ReferenceArrayList();
      LongArrayList points = new LongArrayList((int)(indexes.size() * 1.5));
      IntArrayList bestSplittingGroup = null;
      IntArrayList splittingGroup = null;
      boolean canSplitQuads = workspace.canSplitQuads();
      if (canSplitQuads) {
         bestSplittingGroup = new IntArrayList(5);
         splittingGroup = new IntArrayList(5);
      }

      for (int axisCount = 0; axisCount < 3; axisCount++) {
         int axis = (axisCount + depth + 1) % 3;
         int oppositeDirection = axis + 3;
         int alignedFacingBitmap = 0;
         boolean onlyIntervalSide = true;
         int positiveSignCount = 0;
         points.clear();
         int i = 0;

         for (int size = indexes.size(); i < size; i++) {
            int quadIndex = indexes.getInt(i);
            TQuad quad = (TQuad)workspace.get(quadIndex);
            float[] extents = quad.getExtents();
            float posExtent = extents[axis];
            float negExtent = extents[oppositeDirection];
            if (posExtent == negExtent) {
               points.add(encodeIntervalPoint(posExtent, quadIndex, 1));
            } else {
               points.add(encodeIntervalPoint(posExtent, quadIndex, 0));
               points.add(encodeIntervalPoint(negExtent, quadIndex, 2));
               onlyIntervalSide = false;
            }

            ModelQuadFacing facing = quad.getFacing();
            if (facing.getSign() > 0) {
               positiveSignCount++;
            }

            alignedFacingBitmap |= 1 << facing.ordinal();
         }

         if (!ModelQuadFacing.bitmapHasUnassigned(alignedFacingBitmap)) {
            i = Integer.bitCount(alignedFacingBitmap);
            if (i == 1 || i == 2 && ModelQuadFacing.bitmapIsOpposingAligned(alignedFacingBitmap)) {
               if (onlyIntervalSide) {
                  return buildSNRLeafNodeFromPoints(workspace, points, positiveSignCount);
               }

               return buildSNRLeafNodeFromQuads(workspace, indexes);
            }
         }

         Arrays.sort(points.elements(), 0, points.size());
         float distance = Float.NaN;
         IntArrayList quadsBefore = null;
         IntArrayList quadsOn = null;
         int thickness = 0;
         partitions.clear();
         if (canSplitQuads) {
            splittingGroup.clear();
         }

         float splitDistance = Float.NaN;
         int ix = 0;

         for (int size = points.size(); ix < size; ix++) {
            long point = points.getLong(ix);
            switch (decodeType(point)) {
               case 0:
                  thickness--;
                  if (quadsOn == null) {
                     distance = decodeDistance(point);
                  }
                  break;
               case 1:
                  int pointQuadIndex = decodeQuadIndex(point);
                  if (thickness == 0) {
                     float pointDistance = decodeDistance(point);
                     if (quadsOn == null) {
                        quadsOn = new IntArrayList();
                        distance = pointDistance;
                     } else if (distance != pointDistance) {
                        partitions.add(new Partition(distance, quadsBefore, quadsOn));
                        distance = pointDistance;
                        quadsBefore = null;
                        quadsOn = new IntArrayList();
                     }

                     quadsOn.add(pointQuadIndex);
                  } else {
                     if (quadsBefore == null) {
                        throw new IllegalStateException("there must be started intervals here");
                     }

                     quadsBefore.add(pointQuadIndex);
                     if (canSplitQuads) {
                        float ownDistance = decodeDistance(point);
                        if (ownDistance != splitDistance && !Float.isNaN(splitDistance)) {
                           flushBestSplittingGroup(splittingGroup, bestSplittingGroup, axis);
                        } else {
                           splittingGroup.add(pointQuadIndex);
                        }

                        splitDistance = ownDistance;
                     }
                  }
                  break;
               case 2:
                  if (thickness == 0 && (quadsBefore != null || quadsOn != null)) {
                     partitions.add(new Partition(distance, quadsBefore, quadsOn));
                     distance = Float.NaN;
                     quadsBefore = null;
                     quadsOn = null;
                  }

                  thickness++;
                  if (quadsOn != null) {
                     if (Float.isNaN(distance)) {
                        throw new IllegalStateException("distance not set");
                     }

                     partitions.add(new Partition(distance, quadsBefore, quadsOn));
                     distance = Float.NaN;
                     quadsOn = null;
                  }

                  if (quadsBefore == null) {
                     quadsBefore = new IntArrayList();
                  }

                  quadsBefore.add(decodeQuadIndex(point));
            }
         }

         if (canSplitQuads) {
            flushBestSplittingGroup(splittingGroup, bestSplittingGroup, axis);
         }

         if (quadsBefore == null || quadsBefore.size() != indexes.size()) {
            boolean endsWithPlane = quadsOn != null;
            if (quadsBefore != null || quadsOn != null) {
               partitions.add(new Partition(endsWithPlane ? distance : Float.NaN, quadsBefore, quadsOn));
            }

            if (partitions.size() <= 2) {
               Partition inside = (Partition)partitions.get(0);
               Partition outside = partitions.size() == 2 ? (Partition)partitions.get(1) : null;
               if (outside == null || !endsWithPlane) {
                  return InnerBinaryPartitionBSPNode.buildFromPartitions(workspace, indexes, depth, oldNode, inside, outside, axis);
               }
            }

            return InnerMultiPartitionBSPNode.buildFromPartitions(workspace, indexes, depth, oldNode, partitions, axis, endsWithPlane);
         }
      }

      if (canSplitQuads) {
         BSPNode multiLeafNode = buildTopoMultiLeafNode(workspace, indexes, true);
         return multiLeafNode != null ? multiLeafNode : handleUnsortableBySplitting(workspace, indexes, depth, oldNode, bestSplittingGroup);
      } else {
         BSPNode intersectingHandling = handleIntersecting(workspace, indexes, depth, oldNode);
         if (intersectingHandling != null) {
            return intersectingHandling;
         } else {
            BSPNode multiLeafNode = buildTopoMultiLeafNode(workspace, indexes, false);
            if (multiLeafNode == null) {
               throw new BSPBuildFailureException("No partition found but not intersecting and can't be statically topo sorted");
            } else {
               return multiLeafNode;
            }
         }
      }
   }

   static void flushBestSplittingGroup(IntArrayList splittingGroup, IntArrayList bestSplittingGroup, int axis) {
      int currentSize = splittingGroup.size();
      int newSize = bestSplittingGroup.size();
      if (currentSize > newSize || currentSize == newSize && axis == 1) {
         bestSplittingGroup.clear();
         bestSplittingGroup.addAll(splittingGroup);
      }

      splittingGroup.clear();
   }

   private static boolean floatEquals(float a, float b) {
      return Float.floatToIntBits(a) == Float.floatToIntBits(b) || Math.abs(a - b) <= 1.0E-5F;
   }

   private static BSPNode handleUnsortableBySplitting(BSPWorkspace workspace, IntArrayList indexes, int depth, BSPNode oldNode, IntArrayList splittingGroup) {
      int representativeIndex;
      if (splittingGroup.isEmpty()) {
         representativeIndex = indexes.getInt(0);
         splittingGroup.add(representativeIndex);
      } else {
         representativeIndex = splittingGroup.getInt(0);
      }

      FullTQuad representative = (FullTQuad)workspace.get(representativeIndex);
      ModelQuadFacing representativeFacing = representative.getFacing();
      int initialSplittingGroupSize = splittingGroup.size();
      Vector3fc splitPlane = representative.getVeryAccurateNormal();
      float splitDistance = representative.getAccurateDotProduct();
      Vector3f splitPlaneNeg = splitPlane.negate(new Vector3f());
      float splitDistanceNeg = -splitDistance;
      boolean splitPlaneIsAligned = representativeFacing.isAligned();
      IntArrayList inside = new IntArrayList();
      IntArrayList outside = new IntArrayList();
      IntListIterator facing = indexes.iterator();

      while (facing.hasNext()) {
         int candidateIndex = (Integer)facing.next();
         boolean isInSplittingGroup = false;

         for (int i = 0; i < initialSplittingGroupSize; i++) {
            if (candidateIndex == splittingGroup.getInt(i)) {
               isInSplittingGroup = true;
            }
         }

         if (!isInSplittingGroup) {
            FullTQuad insideQuad = (FullTQuad)workspace.get(candidateIndex);
            ModelQuadFacing quadFacing = insideQuad.getFacing();
            if (quadFacing == representativeFacing) {
               Vector3fc accurateNormal = insideQuad.getVeryAccurateNormal();
               float accurateDotProduct = insideQuad.getAccurateDotProduct();
               boolean coplanar = floatEquals(accurateDotProduct, splitDistance) && (splitPlaneIsAligned || accurateNormal.equals(splitPlane, 1.0E-5F));
               boolean antiCoplanar = coplanar
                  || floatEquals(accurateDotProduct, splitDistanceNeg) && (splitPlaneIsAligned || accurateNormal.equals(splitPlaneNeg, 1.0E-5F));
               if (coplanar || antiCoplanar) {
                  splittingGroup.add(candidateIndex);
                  continue;
               }
            }

            splitCandidate(workspace, splittingGroup, candidateIndex, insideQuad, splitPlane, splitDistance, outside, inside);
         }
      }

      ModelQuadFacing facingx;
      Vector3fc normal;
      float dotProduct;
      if (workspace.quantizeTriggerNormals) {
         facingx = representative.useQuantizedFacing();
         normal = representative.getQuantizedNormal();
         dotProduct = representative.getQuantizedDotProduct();
      } else {
         facingx = representativeFacing;
         normal = splitPlane;
         dotProduct = splitDistance;
      }

      int axis = -1;
      if (facingx.isAligned()) {
         axis = facingx.getAxis();
      }

      return InnerBinaryPartitionBSPNode.buildFromParts(workspace, indexes, depth, oldNode, inside, outside, splittingGroup, axis, normal, dotProduct);
   }

   private static void splitCandidate(
      BSPWorkspace workspace,
      IntArrayList splittingGroup,
      int candidateIndex,
      FullTQuad insideQuad,
      Vector3fc splitPlane,
      float splitDistance,
      IntArrayList outside,
      IntArrayList inside
   ) {
      int uniqueVertexMap = insideQuad.getUniqueVertexMap();
      int uniqueVertices = Integer.bitCount(uniqueVertexMap);
      if (uniqueVertices < 3) {
         throw new IllegalStateException("Unexpected quad with less than 3 unique vertices");
      }

      ChunkVertexEncoder.Vertex[] vertices = insideQuad.getVertices();
      int insideMapUnmasked = 0;
      int onPlaneMapUnmasked = 0;

      for (int i = 0; i < 4; i++) {
         ChunkVertexEncoder.Vertex vertex = vertices[i];
         float dot = splitPlane.dot(vertex.x, vertex.y, vertex.z);
         float delta = dot - splitDistance;
         if (Math.abs(delta) < 1.0E-5F) {
            onPlaneMapUnmasked |= 1 << i;
         } else if (delta < 0.0F) {
            insideMapUnmasked |= 1 << i;
         }
      }

      int insideMap = insideMapUnmasked & uniqueVertexMap;
      int onPlaneMap = onPlaneMapUnmasked & uniqueVertexMap;
      if (onPlaneMap == uniqueVertexMap) {
         splittingGroup.add(candidateIndex);
      } else if (insideMap == 0) {
         outside.add(candidateIndex);
      } else if ((insideMap | onPlaneMap) == uniqueVertexMap) {
         inside.add(candidateIndex);
      } else {
         int onPlaneCount = Integer.bitCount(onPlaneMap);
         int insideCount = Integer.bitCount(insideMap);
         if (!workspace.canSplitQuads()) {
            int outsideCount = 4 - insideCount - onPlaneCount;
            if (onPlaneCount >= insideCount && onPlaneCount >= outsideCount) {
               splittingGroup.add(candidateIndex);
            } else if (insideCount >= outsideCount) {
               inside.add(candidateIndex);
            } else {
               outside.add(candidateIndex);
            }
         } else {
            FullTQuad outsideQuad = FullTQuad.splittingCopy(insideQuad);
            FullTQuad secondOutsideQuad = null;
            FullTQuad secondInsideQuad = null;
            if (uniqueVertices == 3) {
               int sameVertexMap = insideQuad.getSameVertexMap();
               if (onPlaneCount == 1) {
                  int duplicateIndex = -1;
                  boolean duplicateIsInside = false;
                  if ((onPlaneMapUnmasked & sameVertexMap) == 0) {
                     duplicateIsInside = (sameVertexMap & insideMapUnmasked) != 0;
                     duplicateIndex = Integer.numberOfTrailingZeros(sameVertexMap);
                  }

                  int insideIndex = Integer.numberOfTrailingZeros(insideMap);
                  int outsideIndex = Integer.numberOfTrailingZeros(~(insideMap | onPlaneMap) & uniqueVertexMap);
                  splitTriangleVertex(insideIndex, outsideIndex, duplicateIndex, duplicateIsInside, insideQuad, outsideQuad, splitPlane, splitDistance);
               } else if (Integer.bitCount(insideMapUnmasked) == 2) {
                  splitQuadEven(insideMapUnmasked, insideQuad, outsideQuad, splitPlane, splitDistance);
               } else if (insideCount == 1) {
                  int cornerIndex = Integer.numberOfTrailingZeros(insideMap);
                  splitTriangleCorner(cornerIndex, insideQuad, outsideQuad, splitPlane, splitDistance);
               } else {
                  int cornerIndex = Integer.numberOfTrailingZeros(~insideMapUnmasked);
                  splitTriangleCorner(cornerIndex, outsideQuad, insideQuad, splitPlane, splitDistance);
               }
            } else {
               if (onPlaneCount == 2 && onPlaneMap == 5) {
                  insideMap |= 1;
                  insideCount = 2;
               } else if (onPlaneCount == 2 && onPlaneMap == 10) {
                  insideMap |= 2;
                  insideCount = 2;
               } else if (onPlaneCount == 1 && insideCount == 1) {
                  insideMap |= onPlaneMap;
                  insideCount = 2;
               }

               if (insideCount == 2) {
                  splitQuadEven(insideMap, insideQuad, outsideQuad, splitPlane, splitDistance);
               } else if (insideCount == 3) {
                  int cornerIndex = Integer.numberOfTrailingZeros(~insideMap);
                  secondInsideQuad = FullTQuad.splittingCopy(insideQuad);
                  splitQuadOdd(cornerIndex, outsideQuad, secondInsideQuad, insideQuad, splitPlane, splitDistance);
               } else {
                  int cornerIndex = Integer.numberOfTrailingZeros(insideMap);
                  secondOutsideQuad = FullTQuad.splittingCopy(insideQuad);
                  splitQuadOdd(cornerIndex, insideQuad, secondOutsideQuad, outsideQuad, splitPlane, splitDistance);
               }
            }

            addQuadIndex(inside, workspace.updateQuad(insideQuad, candidateIndex));
            addQuadIndex(outside, workspace.pushQuad(outsideQuad));
            addQuadIndex(inside, workspace.pushQuad(secondInsideQuad));
            addQuadIndex(outside, workspace.pushQuad(secondOutsideQuad));
         }
      }
   }

   private static void addQuadIndex(IntArrayList list, int index) {
      if (index >= 0) {
         list.add(index);
      }
   }

   private static void splitQuadEven(int vertexInsideMap, FullTQuad insideQuad, FullTQuad outsideQuad, Vector3fc splitPlane, float splitDistance) {
      ChunkVertexEncoder.Vertex[] insideVertices = insideQuad.getVertices();
      ChunkVertexEncoder.Vertex[] outsideVertices = outsideQuad.getVertices();

      for (int indexA = 0; indexA < 4; indexA++) {
         int indexB = indexA + 1 & 3;
         boolean insideA = (vertexInsideMap & 1 << indexA) != 0;
         boolean insideB = (vertexInsideMap & 1 << indexB) != 0;
         if (insideA != insideB) {
            int insideIndex;
            int outsideIndex;
            if (insideA) {
               insideIndex = indexA;
               outsideIndex = indexB;
            } else {
               insideIndex = indexB;
               outsideIndex = indexA;
            }

            interpolateAttributes(
               splitDistance,
               splitPlane,
               insideVertices[insideIndex],
               outsideVertices[outsideIndex],
               insideVertices[outsideIndex],
               outsideVertices[insideIndex]
            );
         }
      }

      insideQuad.updateSplitQuadAfterVertexModification();
      outsideQuad.updateSplitQuadAfterVertexModification();
   }

   private static void splitQuadOdd(int cornerIndex, FullTQuad cornerQuad, FullTQuad cutQuad, FullTQuad bulkQuad, Vector3fc splitPlane, float splitDistance) {
      ChunkVertexEncoder.Vertex[] cornerVertices = cornerQuad.getVertices();
      ChunkVertexEncoder.Vertex[] cutVertices = cutQuad.getVertices();
      ChunkVertexEncoder.Vertex[] bulkVertices = bulkQuad.getVertices();
      int prevIndex = cornerIndex - 1 & 3;
      int nextIndex = cornerIndex + 1 & 3;
      int oppositeIndex = cornerIndex + 2 & 3;
      ChunkVertexEncoder.Vertex cornerVertex = cornerVertices[cornerIndex];
      interpolateAttributes(
         splitDistance, splitPlane, cornerVertex, bulkVertices[nextIndex], cornerVertices[nextIndex], cutVertices[nextIndex], bulkVertices[cornerIndex]
      );
      interpolateAttributes(
         splitDistance, splitPlane, cornerVertex, bulkVertices[prevIndex], cornerVertices[prevIndex], cornerVertices[oppositeIndex], cutVertices[cornerIndex]
      );
      ChunkVertexEncoder.Vertex.copyVertexTo(cutVertices[prevIndex], cutVertices[oppositeIndex]);
      cornerQuad.updateSplitQuadAfterVertexModification();
      cutQuad.updateSplitQuadAfterVertexModification();
      bulkQuad.updateSplitQuadAfterVertexModification();
   }

   private static void splitTriangleCorner(int cornerIndex, FullTQuad cornerQuad, FullTQuad bulkQuad, Vector3fc splitPlane, float splitDistance) {
      ChunkVertexEncoder.Vertex[] cornerVertices = cornerQuad.getVertices();
      ChunkVertexEncoder.Vertex[] bulkVertices = bulkQuad.getVertices();
      int prevIndex = cornerIndex - 1 & 3;
      int nextIndex = cornerIndex + 1 & 3;
      int oppositeIndex = cornerIndex + 2 & 3;
      ChunkVertexEncoder.Vertex cornerVertex = cornerVertices[cornerIndex];
      interpolateAttributes(
         splitDistance, splitPlane, cornerVertex, bulkVertices[nextIndex], cornerVertices[nextIndex], cornerVertices[oppositeIndex], bulkVertices[cornerIndex]
      );
      ChunkVertexEncoder.Vertex.copyVertexTo(bulkVertices[prevIndex], bulkVertices[oppositeIndex]);
      interpolateAttributes(splitDistance, splitPlane, cornerVertex, bulkVertices[prevIndex], cornerVertices[prevIndex], bulkVertices[prevIndex]);
      cornerQuad.updateSplitQuadAfterVertexModification();
      bulkQuad.updateSplitQuadAfterVertexModification();
   }

   private static void splitTriangleVertex(
      int insideIndex,
      int outsideIndex,
      int duplicateIndex,
      boolean duplicateIsInside,
      FullTQuad insideQuad,
      FullTQuad outsideQuad,
      Vector3fc splitPlane,
      float splitDistance
   ) {
      ChunkVertexEncoder.Vertex[] insideVertices = insideQuad.getVertices();
      ChunkVertexEncoder.Vertex[] outsideVertices = outsideQuad.getVertices();
      ChunkVertexEncoder.Vertex duplicateTarget = null;
      if (duplicateIndex != -1) {
         if (duplicateIsInside) {
            duplicateTarget = outsideVertices[duplicateIndex];
         } else {
            duplicateTarget = insideVertices[duplicateIndex];
         }
      }

      interpolateAttributes(
         splitDistance,
         splitPlane,
         insideVertices[insideIndex],
         outsideVertices[outsideIndex],
         insideVertices[outsideIndex],
         outsideVertices[insideIndex],
         duplicateTarget
      );
      insideQuad.updateSplitQuadAfterVertexModification();
      outsideQuad.updateSplitQuadAfterVertexModification();
   }

   private static void interpolateAttributes(
      float splitDistance,
      Vector3fc splitPlane,
      ChunkVertexEncoder.Vertex inside,
      ChunkVertexEncoder.Vertex outside,
      ChunkVertexEncoder.Vertex targetA,
      ChunkVertexEncoder.Vertex targetB
   ) {
      interpolateAttributes(splitDistance, splitPlane, inside, outside, targetA, targetB, null);
   }

   private static void interpolateAttributes(
      float splitDistance,
      Vector3fc splitPlane,
      ChunkVertexEncoder.Vertex inside,
      ChunkVertexEncoder.Vertex outside,
      ChunkVertexEncoder.Vertex targetA,
      ChunkVertexEncoder.Vertex targetB,
      ChunkVertexEncoder.Vertex targetC
   ) {
      float insideToOutsideX = outside.x - inside.x;
      float insideToOutsideY = outside.y - inside.y;
      float insideToOutsideZ = outside.z - inside.z;
      if (Math.abs(insideToOutsideX) < 1.0E-5F && Math.abs(insideToOutsideY) < 1.0E-5F && Math.abs(insideToOutsideZ) < 1.0E-5F) {
         copyVertexToMultiple(inside, targetA, targetB, targetC);
      } else {
         float splitPlaneEdgeDot = splitPlane.dot(insideToOutsideX, insideToOutsideY, insideToOutsideZ);
         if (splitPlaneEdgeDot == 0.0F) {
            throw new IllegalStateException("Quad with an edge in the split plane should have been handled earlier");
         }

         float outsideAmount = (splitDistance - splitPlane.dot(inside.x, inside.y, inside.z)) / splitPlaneEdgeDot;
         if (outsideAmount >= 1.0F) {
            copyVertexToMultiple(outside, targetA, targetB, targetC);
         } else if (outsideAmount <= 0.0F) {
            copyVertexToMultiple(inside, targetA, targetB, targetC);
         } else {
            float newX = inside.x + insideToOutsideX * outsideAmount;
            float newY = inside.y + insideToOutsideY * outsideAmount;
            float newZ = inside.z + insideToOutsideZ * outsideAmount;
            int newColor = ColorMixer.mix(inside.color, outside.color, outsideAmount);
            float newAo = Mth.lerp(outsideAmount, inside.ao, outside.ao);
            float newU = Mth.lerp(outsideAmount, inside.u, outside.u);
            float newV = Mth.lerp(outsideAmount, inside.v, outside.v);
            float newLightBl = Mth.lerp(outsideAmount, inside.light & 0xFF, outside.light & 0xFF);
            float newLightSl = Mth.lerp(outsideAmount, inside.light >> 16, outside.light >> 16);
            int newLight = ((int)newLightSl & 0xFF) << 16 | (int)newLightBl & 0xFF;
            ChunkVertexEncoder.Vertex.writeVertex(targetA, newX, newY, newZ, newColor, newAo, newU, newV, newLight);
            ChunkVertexEncoder.Vertex.writeVertex(targetB, newX, newY, newZ, newColor, newAo, newU, newV, newLight);
            if (targetC != null) {
               ChunkVertexEncoder.Vertex.writeVertex(targetC, newX, newY, newZ, newColor, newAo, newU, newV, newLight);
            }
         }
      }
   }

   private static void copyVertexToMultiple(
      ChunkVertexEncoder.Vertex from, ChunkVertexEncoder.Vertex targetA, ChunkVertexEncoder.Vertex targetB, ChunkVertexEncoder.Vertex targetC
   ) {
      ChunkVertexEncoder.Vertex.copyVertexTo(from, targetA);
      ChunkVertexEncoder.Vertex.copyVertexTo(from, targetB);
      if (targetC != null) {
         ChunkVertexEncoder.Vertex.copyVertexTo(from, targetC);
      }
   }

   private static BSPNode handleIntersecting(BSPWorkspace workspace, IntArrayList indexes, int depth, BSPNode oldNode) {
      Int2IntOpenHashMap intersectionCounts = null;
      IntOpenHashSet primaryIntersectorIndexes = null;
      int primaryIntersectorThreshold = Mth.clamp(indexes.size() / 2, 2, 4);
      int i = -1;
      int j = 0;
      int quadCount = indexes.size();
      int stepSize = Math.max(1, quadCount * (quadCount - 1) / 2 / 500);
      int variance = 0;
      Random random = null;
      if (stepSize > 1) {
         int half = stepSize / 2;
         stepSize = Math.max(1, stepSize - half);
         variance = stepSize;
         random = new Random();
      }

      while (true) {
         i += stepSize;
         if (variance > 0) {
            i += random.nextInt(variance);
         }

         while (i >= j) {
            i -= j;
            j++;
         }

         if (j >= indexes.size()) {
            if (primaryIntersectorIndexes != null) {
               IntArrayList nonPrimaryIntersectors = new IntArrayList(indexes.size() - primaryIntersectorIndexes.size());
               IntArrayList primaryIntersectorQuadIndexes = new IntArrayList(primaryIntersectorIndexes.size());

               for (int k = 0; k < indexes.size(); k++) {
                  if (primaryIntersectorIndexes.contains(k)) {
                     primaryIntersectorQuadIndexes.add(indexes.getInt(k));
                  } else {
                     nonPrimaryIntersectors.add(indexes.getInt(k));
                  }
               }

               return InnerFixedDoubleBSPNode.buildFromParts(workspace, indexes, depth, oldNode, nonPrimaryIntersectors, primaryIntersectorQuadIndexes);
            }

            return null;
         }

         TQuad quadA = (TQuad)workspace.get(indexes.getInt(i));
         TQuad quadB = (TQuad)workspace.get(indexes.getInt(j));
         if (TQuad.extentsIntersect(quadA, quadB)) {
            if (intersectionCounts == null) {
               intersectionCounts = new Int2IntOpenHashMap();
            }

            int aCount = intersectionCounts.get(i) + 1;
            intersectionCounts.put(i, aCount);
            int bCount = intersectionCounts.get(j) + 1;
            intersectionCounts.put(j, bCount);
            if (aCount >= primaryIntersectorThreshold) {
               if (primaryIntersectorIndexes == null) {
                  primaryIntersectorIndexes = new IntOpenHashSet(2);
               }

               primaryIntersectorIndexes.add(i);
            }

            if (bCount >= primaryIntersectorThreshold) {
               if (primaryIntersectorIndexes == null) {
                  primaryIntersectorIndexes = new IntOpenHashSet(2);
               }

               primaryIntersectorIndexes.add(j);
            }

            if (primaryIntersectorIndexes != null && primaryIntersectorIndexes.size() == indexes.size()) {
               return new LeafMultiBSPNode(BSPSortState.compressIndexes(indexes));
            }
         }
      }
   }

   private static BSPNode buildTopoMultiLeafNode(BSPWorkspace workspace, IntArrayList indexes, boolean failOnIntersection) {
      int quadCount = indexes.size();
      if (quadCount > TranslucentGeometryCollector.STATIC_TOPO_UNKNOWN_FALLBACK_LIMIT) {
         return null;
      }

      TQuad[] quads = new TQuad[quadCount];
      int[] activeToRealIndex = new int[quadCount];

      for (int i = 0; i < indexes.size(); i++) {
         int quadIndex = indexes.getInt(i);
         quads[i] = (TQuad)workspace.get(quadIndex);
         activeToRealIndex[i] = quadIndex;
      }

      InnerPartitionBSPNode.QuadIndexConsumerIntoArray indexWriter = new InnerPartitionBSPNode.QuadIndexConsumerIntoArray(quadCount);
      return !TopoGraphSorting.topoGraphSort(indexWriter, quads, quads.length, activeToRealIndex, null, null, failOnIntersection)
         ? null
         : new LeafMultiBSPNode(BSPSortState.compressIndexesInPlace(indexWriter.indexes, false));
   }

   private static BSPNode buildSNRLeafNodeFromQuads(BSPWorkspace workspace, IntArrayList indexes) {
      int[] indexBuffer = indexes.elements();
      int indexCount = indexes.size();
      int[] keys = new int[indexCount];
      int[] perm = new int[indexCount];

      for (int i = 0; i < indexCount; perm[i] = i++) {
         TQuad quad = (TQuad)workspace.get(indexBuffer[i]);
         keys[i] = MathUtil.floatToComparableInt(quad.getAccurateDotProduct());
      }

      RadixSort.sortIndirect(perm, keys, true);

      for (int i = 0; i < indexCount; i++) {
         perm[i] = indexBuffer[perm[i]];
      }

      return new LeafMultiBSPNode(BSPSortState.compressIndexes(IntArrayList.wrap(perm), false));
   }

   private static BSPNode buildSNRLeafNodeFromPoints(BSPWorkspace workspace, LongArrayList points, int positiveSignCount) {
      int pointCount = points.size();
      if (positiveSignCount < pointCount) {
         for (int i = 0; i < pointCount; i++) {
            long point = points.getLong(i);
            int quadIndex = decodeQuadIndex(point);
            if (((TQuad)workspace.get(quadIndex)).getFacing().getSign() == -1) {
               points.set(i, point ^ -4294967296L);
            }
         }
      }

      Arrays.sort(points.elements(), 0, pointCount);
      int[] quadIndexes = new int[pointCount];
      int positive = 0;
      int negative = positiveSignCount;

      for (int i = 0; i < pointCount; i++) {
         int quadIndex = decodeQuadIndex(points.getLong(i));
         if (((TQuad)workspace.get(quadIndex)).getFacing().getSign() == 1) {
            quadIndexes[positive++] = quadIndex;
         } else {
            quadIndexes[negative++] = quadIndex;
         }
      }

      return new LeafMultiBSPNode(BSPSortState.compressIndexes(IntArrayList.wrap(quadIndexes), false));
   }

   private static class IndexRemapper implements IntConsumer {
      private final int[] indexMap;
      private final IntArrayList newIndexes;
      private int index = 0;
      private int firstOffset = 0;
      private static final int OFFSET_CHANGED = Integer.MIN_VALUE;

      IndexRemapper(int length, IntArrayList newIndexes) {
         this.indexMap = new int[length];
         this.newIndexes = newIndexes;
      }

      public void accept(int oldIndex) {
         int newIndex = this.newIndexes.getInt(this.index);
         this.indexMap[oldIndex] = newIndex;
         int newOffset = newIndex - oldIndex;
         if (this.index == 0) {
            this.firstOffset = newOffset;
         } else if (this.firstOffset != newOffset) {
            this.firstOffset = Integer.MIN_VALUE;
         }

         this.index++;
      }

      boolean hasFixedOffset() {
         return this.firstOffset != Integer.MIN_VALUE;
      }
   }

   record NodeReuseData(int quadHash, int[] indexes, int indexCount, int maxIndex) {
   }

   private static class QuadIndexConsumerIntoArray implements IntConsumer {
      final int[] indexes;
      private int index = 0;

      QuadIndexConsumerIntoArray(int size) {
         this.indexes = new int[size];
      }

      public void accept(int value) {
         this.indexes[this.index++] = value;
      }
   }
}
