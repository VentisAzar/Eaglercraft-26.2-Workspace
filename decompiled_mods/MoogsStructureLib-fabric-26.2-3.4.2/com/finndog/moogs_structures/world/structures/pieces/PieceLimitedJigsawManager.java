package com.finndog.moogs_structures.world.structures.pieces;

import com.finndog.moogs_structures.MoogsStructuresCommon;
import com.finndog.moogs_structures.misc.structurepiececounter.StructurePieceCountsManager;
import com.finndog.moogs_structures.mixins.structures.SinglePoolElementAccessor;
import com.finndog.moogs_structures.mixins.structures.StructurePoolAccessor;
import com.finndog.moogs_structures.utils.BoxOctree;
import com.finndog.moogs_structures.utils.GeneralUtils;
import com.finndog.moogs_structures.world.structures.GenericJigsawStructure;
import com.google.common.collect.Queues;
import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.Pools;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure.GenerationContext;
import net.minecraft.world.level.levelgen.structure.Structure.GenerationStub;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.pools.EmptyPoolElement;
import net.minecraft.world.level.levelgen.structure.pools.JigsawJunction;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool.Projection;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.JigsawBlockInfo;
import net.minecraft.world.phys.AABB;
import org.apache.commons.lang3.mutable.MutableObject;

public class PieceLimitedJigsawManager {
   public static Optional<GenerationStub> assembleJigsawStructure(
      GenerationContext context,
      Holder<StructureTemplatePool> startPoolHolder,
      int size,
      Identifier structureID,
      BlockPos startPos,
      boolean doBoundaryAdjustments,
      Optional<Types> heightmapType,
      int maxY,
      int minY,
      Set<Identifier> poolsThatIgnoreBounds,
      Optional<Integer> maxDistanceFromCenter,
      Optional<GenericJigsawStructure.BURYING_TYPE> buryingType,
      LiquidSettings liquidSettings,
      BiConsumer<StructurePiecesBuilder, List<PoolElementStructurePiece>> structureBoundsAdjuster
   ) {
      HolderGetter<StructureTemplatePool> poolLookup = context.registryAccess().lookupOrThrow(Registries.TEMPLATE_POOL);
      WorldgenRandom random = new WorldgenRandom(new LegacyRandomSource(0L));
      random.setLargeFeatureSeed(context.seed(), context.chunkPos().x(), context.chunkPos().z());
      Rotation rotation = Rotation.getRandom(random);
      StructureTemplatePool startPool = (StructureTemplatePool)startPoolHolder.value();
      if (startPool.size() == 0) {
         Identifier startKey = startPoolHolder.unwrapKey().<Identifier>map(ResourceKey::identifier).orElse(structureID);
         MoogsStructuresCommon.LOGGER.warn("Moog's Structure Lib: Empty or nonexistent start pool in structure: {}  Crash is imminent", startKey);
         throw new RuntimeException("Moog's Structure Lib: Empty or nonexistent start pool in structure: " + startKey + " Crash is imminent");
      } else {
         StructurePoolElement startPieceBlueprint = startPool.getRandomTemplate(random);
         if (startPieceBlueprint == EmptyPoolElement.INSTANCE) {
            return Optional.empty();
         } else {
            PoolElementStructurePiece startPiece = new PoolElementStructurePiece(
               context.structureTemplateManager(),
               startPieceBlueprint,
               startPos,
               startPieceBlueprint.getGroundLevelDelta(),
               rotation,
               startPieceBlueprint.getBoundingBox(context.structureTemplateManager(), startPos, rotation),
               liquidSettings
            );
            BoundingBox pieceBoundingBox = startPiece.getBoundingBox();
            int pieceCenterX = (pieceBoundingBox.maxX() + pieceBoundingBox.minX()) / 2;
            int pieceCenterZ = (pieceBoundingBox.maxZ() + pieceBoundingBox.minZ()) / 2;
            int pieceCenterY = heightmapType.<Integer>map(
                  types -> startPos.getY()
                     + GeneralUtils.getCachedFreeHeight(
                        context.chunkGenerator(), pieceCenterX, pieceCenterZ, types, context.heightAccessor(), context.randomState()
                     )
               )
               .orElseGet(startPos::getY);
            if (!heightmapType.isPresent() || pieceCenterY <= maxY && pieceCenterY >= minY) {
               int yAdjustment = pieceBoundingBox.minY() + startPiece.getGroundLevelDelta();
               startPiece.move(0, pieceCenterY - yAdjustment, 0);
               return !context.validBiome()
                     .test(
                        context.chunkGenerator()
                           .getBiomeSource()
                           .getNoiseBiome(
                              QuartPos.fromBlock(pieceCenterX),
                              QuartPos.fromBlock(pieceCenterY),
                              QuartPos.fromBlock(pieceCenterZ),
                              context.randomState().sampler()
                           )
                     )
                  ? Optional.empty()
                  : Optional.of(
                     new GenerationStub(
                        new BlockPos(pieceCenterX, pieceCenterY, pieceCenterZ),
                        structurePiecesBuilder -> {
                           List<PoolElementStructurePiece> components = new ArrayList<>();
                           components.add(startPiece);
                           Map<Identifier, StructurePieceCountsManager.RequiredPieceNeeds> requiredPieces = StructurePieceCountsManager.STRUCTURE_PIECE_COUNTS_MANAGER
                              .getRequirePieces(structureID);
                           boolean runOnce = requiredPieces == null || requiredPieces.isEmpty();
                           Map<Identifier, Integer> currentPieceCounter = new HashMap<>();

                           for (int attempts = 0; runOnce || doesNotHaveAllRequiredPieces(components, requiredPieces, currentPieceCounter); attempts++) {
                              if (attempts == 100) {
                                 Identifier startKey = startPoolHolder.unwrapKey().<Identifier>map(ResourceKey::identifier).orElse(structureID);
                                 MoogsStructuresCommon.LOGGER
                                    .error(
                                       "\n-------------------------------------------------------------------\nMoog's Structure Lib: Failed to create valid structure with all required pieces starting from this pool file: {}. Required pieces failed to generate the required amount are: {}\n  This can happen if a structure has a required piece but the structure size is set too low.\n  However, this is most likely caused by a structure unable to spawn properly due to hitting the world's min y or max y build thresholds or a broken MoogsStructures datapack.\n  Try teleporting to: {} and see if the structure generated fine with the required structure piece or if it is indeed missing it.\n  Please report the issue to Moog's Structure Lib's dev with latest.log file if the structure is not cut off by world min/max y build thresholds.\n\n",
                                       startKey,
                                       Arrays.toString(currentPieceCounter.entrySet().stream().filter(e -> e.getValue() > 0).toArray()),
                                       new BlockPos(pieceCenterX, pieceCenterY, pieceCenterZ)
                                    );
                                 break;
                              }

                              PoolElementStructurePiece startPieceToUse = startPiece;
                              if (attempts > 0) {
                                 StructurePoolElement startPieceBlueprintNew = startPool.getRandomTemplate(random);
                                 startPieceToUse = new PoolElementStructurePiece(
                                    context.structureTemplateManager(),
                                    startPieceBlueprintNew,
                                    startPiece.getPosition(),
                                    startPieceBlueprintNew.getGroundLevelDelta(),
                                    startPiece.getRotation(),
                                    startPieceBlueprintNew.getBoundingBox(
                                       context.structureTemplateManager(), startPiece.getPosition(), startPiece.getRotation()
                                    ),
                                    liquidSettings
                                 );
                              }

                              components.clear();
                              components.add(startPiece);
                              if (size > 0) {
                                 int boxRange = maxDistanceFromCenter.orElse(80);
                                 AABB axisAlignedBB = new AABB(
                                    pieceCenterX - boxRange,
                                    pieceCenterY - 120,
                                    pieceCenterZ - boxRange,
                                    pieceCenterX + boxRange + 1,
                                    pieceCenterY + 180 + 1,
                                    pieceCenterZ + boxRange + 1
                                 );
                                 BoxOctree boxOctree = new BoxOctree(axisAlignedBB);
                                 boxOctree.addBox(AABB.of(pieceBoundingBox));
                                 PieceLimitedJigsawManager.Entry startPieceEntry = new PieceLimitedJigsawManager.Entry(
                                    startPieceToUse, new MutableObject(boxOctree), pieceCenterY + 80, 0
                                 );
                                 PieceLimitedJigsawManager.Assembler assembler = new PieceLimitedJigsawManager.Assembler(
                                    structureID,
                                    poolLookup,
                                    size,
                                    context,
                                    components,
                                    random,
                                    requiredPieces,
                                    buryingType.isEmpty() ? maxY : Integer.MAX_VALUE,
                                    buryingType.isEmpty() ? minY : Integer.MIN_VALUE,
                                    poolsThatIgnoreBounds,
                                    liquidSettings
                                 );
                                 assembler.availablePieces.addLast(startPieceEntry);

                                 while (!assembler.availablePieces.isEmpty()) {
                                    PieceLimitedJigsawManager.Entry entry = assembler.availablePieces.removeFirst();
                                    assembler.generatePiece(
                                       entry.piece, entry.boxOctreeMutableObject, entry.topYLimit, entry.depth, doBoundaryAdjustments, context.heightAccessor()
                                    );
                                 }
                              }

                              if (runOnce) {
                                 break;
                              }
                           }

                           components.forEach(structurePiecesBuilder::addPiece);
                           structureBoundsAdjuster.accept(structurePiecesBuilder, components);
                           if (structurePiecesBuilder.getBoundingBox().maxY() > context.heightAccessor().getMaxY()) {
                              structurePiecesBuilder.clear();
                           }
                        }
                     )
                  );
            } else {
               return Optional.empty();
            }
         }
      }
   }

   private static boolean doesNotHaveAllRequiredPieces(
      List<? extends StructurePiece> components,
      Map<Identifier, StructurePieceCountsManager.RequiredPieceNeeds> requiredPieces,
      Map<Identifier, Integer> counter
   ) {
      counter.clear();
      requiredPieces.forEach((key, value) -> counter.put(key, value.getRequiredAmount()));

      for (Object piece : components) {
         if (piece instanceof PoolElementStructurePiece p) {
            StructurePoolElement poolElement = p.getElement();
            if (poolElement instanceof SinglePoolElement spe) {
               Identifier pieceID = (Identifier)((SinglePoolElementAccessor)poolElement).moogs_structures_getTemplate().left().orElse(null);
               if (pieceID != null && counter.containsKey(pieceID)) {
                  counter.put(pieceID, counter.get(pieceID) - 1);
               }
            }
         }
      }

      return counter.values().stream().anyMatch(count -> count > 0);
   }

   public static final class Assembler {
      private final HolderGetter<StructureTemplatePool> poolLookup;
      private final int maxDepth;
      private final GenerationContext context;
      private final List<? super PoolElementStructurePiece> structurePieces;
      private final RandomSource random;
      public final Deque<PieceLimitedJigsawManager.Entry> availablePieces = Queues.newArrayDeque();
      private final Map<Identifier, Integer> currentPieceCounts;
      private final Map<Identifier, Integer> maximumPieceCounts;
      private final Map<Identifier, StructurePieceCountsManager.RequiredPieceNeeds> requiredPieces;
      private final int maxY;
      private final int minY;
      private final Set<Identifier> poolsThatIgnoreBounds;
      private final LiquidSettings liquidSettings;

      public Assembler(
         Identifier structureID,
         HolderGetter<StructureTemplatePool> poolLookup,
         int maxDepth,
         GenerationContext context,
         List<? super PoolElementStructurePiece> structurePieces,
         RandomSource random,
         Map<Identifier, StructurePieceCountsManager.RequiredPieceNeeds> requiredPieces,
         int maxY,
         int minY,
         Set<Identifier> poolsThatIgnoreBounds,
         LiquidSettings liquidSettings
      ) {
         this.poolLookup = poolLookup;
         this.maxDepth = maxDepth;
         this.context = context;
         this.structurePieces = structurePieces;
         this.random = random;
         this.maxY = maxY;
         this.minY = minY;
         this.requiredPieces = requiredPieces == null ? new HashMap<>() : new HashMap<>(requiredPieces);
         this.maximumPieceCounts = new HashMap<>(StructurePieceCountsManager.STRUCTURE_PIECE_COUNTS_MANAGER.getMaximumCountForPieces(structureID));
         this.poolsThatIgnoreBounds = poolsThatIgnoreBounds;
         this.liquidSettings = liquidSettings;
         this.currentPieceCounts = new HashMap<>();
         this.requiredPieces.forEach((key, value) -> this.currentPieceCounts.putIfAbsent(key, 0));
         this.maximumPieceCounts.forEach((key, value) -> this.currentPieceCounts.putIfAbsent(key, 0));
      }

      public void generatePiece(
         PoolElementStructurePiece piece,
         MutableObject<BoxOctree> boxOctree,
         int minY,
         int depth,
         boolean doBoundaryAdjustments,
         LevelHeightAccessor heightLimitView
      ) {
         StructurePoolElement pieceBlueprint = piece.getElement();
         BlockPos piecePos = piece.getPosition();
         Rotation pieceRotation = piece.getRotation();
         BoundingBox pieceBoundingBox = piece.getBoundingBox();
         int pieceMinY = pieceBoundingBox.minY();
         MutableObject<BoxOctree> parentOctree = new MutableObject();

         for (JigsawBlockInfo jigsawBlock : pieceBlueprint.getShuffledJigsawBlocks(
            this.context.structureTemplateManager(), piecePos, pieceRotation, this.random
         )) {
            Direction direction = JigsawBlock.getFrontFacing(jigsawBlock.info().state());
            BlockPos jigsawBlockPos = jigsawBlock.info().pos();
            BlockPos jigsawBlockTargetPos = jigsawBlockPos.relative(direction);
            String poolStr = (String)jigsawBlock.info().nbt().getString("pool").get();
            Identifier poolId = Identifier.tryParse(poolStr);
            if (poolId == null) {
               MoogsStructuresCommon.LOGGER.warn("Invalid pool id in jigsaw NBT: '{}'", poolStr);
            } else {
               ResourceKey<StructureTemplatePool> poolKey = ResourceKey.create(Registries.TEMPLATE_POOL, poolId);
               Optional<Reference<StructureTemplatePool>> optPoolRef = this.poolLookup.get(poolKey);
               if (optPoolRef.isEmpty()) {
                  MoogsStructuresCommon.LOGGER
                     .warn(
                        "Moog's Structure Lib: Missing pool {} called from {}",
                        poolId,
                        pieceBlueprint instanceof SinglePoolElement spe
                           ? ((SinglePoolElementAccessor)pieceBlueprint).moogs_structures_getTemplate().left().orElse(null)
                           : "not SinglePoolElement"
                     );
               } else {
                  StructureTemplatePool pool = (StructureTemplatePool)optPoolRef.get().value();
                  boolean isEmptyPool = pool.size() == 0;
                  boolean isExplicitEmpty = poolKey.identifier().equals(Pools.EMPTY.identifier());
                  if (isEmptyPool && !isExplicitEmpty) {
                     MoogsStructuresCommon.LOGGER
                        .warn(
                           "Moog's Structure Lib: Empty pool {} called from {}",
                           poolId,
                           pieceBlueprint instanceof SinglePoolElement spe
                              ? ((SinglePoolElementAccessor)pieceBlueprint).moogs_structures_getTemplate().left().orElse(null)
                              : "not SinglePoolElement"
                        );
                  } else {
                     Holder<StructureTemplatePool> jigsawBlockFallback = pool.getFallback();
                     boolean isTargetInsideCurrentPiece = pieceBoundingBox.isInside(jigsawBlockTargetPos);
                     int targetPieceBoundsTop;
                     MutableObject<BoxOctree> octreeToUse;
                     if (isTargetInsideCurrentPiece) {
                        octreeToUse = parentOctree;
                        targetPieceBoundsTop = pieceMinY;
                        if (parentOctree.getValue() == null) {
                           parentOctree.setValue(new BoxOctree(AABB.of(pieceBoundingBox)));
                        }
                     } else {
                        octreeToUse = boxOctree;
                        targetPieceBoundsTop = minY;
                     }

                     if (depth != this.maxDepth) {
                        List<Pair<StructurePoolElement, Integer>> elements = new ArrayList<>(((StructurePoolAccessor)pool).moogs_structures_getRawTemplates());
                        StructurePoolElement generatedPiece = this.processList(
                           elements,
                           doBoundaryAdjustments,
                           jigsawBlock,
                           jigsawBlockTargetPos,
                           pieceMinY,
                           jigsawBlockPos,
                           octreeToUse,
                           piece,
                           depth,
                           targetPieceBoundsTop,
                           heightLimitView,
                           false
                        );
                        if (generatedPiece != null) {
                           continue;
                        }
                     }

                     boolean ignoreBounds = false;
                     if (this.poolsThatIgnoreBounds != null) {
                        Identifier fallbackPoolId = jigsawBlockFallback.unwrapKey().<Identifier>map(ResourceKey::identifier).orElse(null);
                        if (fallbackPoolId != null) {
                           ignoreBounds = this.poolsThatIgnoreBounds.contains(fallbackPoolId);
                        }
                     }

                     StructureTemplatePool fallbackPool = (StructureTemplatePool)jigsawBlockFallback.value();
                     List<Pair<StructurePoolElement, Integer>> fallbackElements = new ArrayList<>(
                        ((StructurePoolAccessor)fallbackPool).moogs_structures_getRawTemplates()
                     );
                     this.processList(
                        fallbackElements,
                        doBoundaryAdjustments,
                        jigsawBlock,
                        jigsawBlockTargetPos,
                        pieceMinY,
                        jigsawBlockPos,
                        octreeToUse,
                        piece,
                        depth,
                        targetPieceBoundsTop,
                        heightLimitView,
                        ignoreBounds
                     );
                  }
               }
            }
         }
      }

      private StructurePoolElement processList(
         List<Pair<StructurePoolElement, Integer>> candidatePieces,
         boolean doBoundaryAdjustments,
         JigsawBlockInfo jigsawBlock,
         BlockPos jigsawBlockTargetPos,
         int pieceMinY,
         BlockPos jigsawBlockPos,
         MutableObject<BoxOctree> boxOctreeMutableObject,
         PoolElementStructurePiece piece,
         int depth,
         int targetPieceBoundsTop,
         LevelHeightAccessor heightLimitView,
         boolean ignoreBounds
      ) {
         Projection piecePlacementBehavior = piece.getElement().getProjection();
         boolean isPieceRigid = piecePlacementBehavior == Projection.RIGID;
         boolean isPieceOceanFloor = piece.getElement() instanceof LegacyOceanBottomSinglePoolElement;
         int jigsawBlockRelativeY = jigsawBlockPos.getY() - pieceMinY;
         int surfaceHeight = -1;
         int totalCount = candidatePieces.stream().mapToInt(Pair::getSecond).reduce(0, Integer::sum);

         while (candidatePieces.size() > 0) {
            Pair<StructurePoolElement, Integer> chosenPiecePair = null;
            Optional<Identifier> pieceNeededToSpawn = this.requiredPieces.keySet().stream().filter(key -> {
               int currentCount = this.currentPieceCounts.get(key);
               StructurePieceCountsManager.RequiredPieceNeeds needs = this.requiredPieces.get(key);
               int requireCount = needs == null ? 0 : needs.getRequiredAmount();
               return currentCount < requireCount;
            }).findFirst();
            if (pieceNeededToSpawn.isPresent()) {
               for (int i = 0; i < candidatePieces.size(); i++) {
                  Pair<StructurePoolElement, Integer> candidatePiecePair = candidatePieces.get(i);
                  StructurePoolElement candidatePiece = (StructurePoolElement)candidatePiecePair.getFirst();
                  if (candidatePiece instanceof SinglePoolElement
                     && ((SinglePoolElementAccessor)candidatePiece).moogs_structures_getTemplate().left().orElse(null) != null
                     && ((Identifier)((SinglePoolElementAccessor)candidatePiece).moogs_structures_getTemplate().left().get()).equals(pieceNeededToSpawn.get())) {
                     if (depth >= Math.min(this.maxDepth - 1, this.requiredPieces.get(pieceNeededToSpawn.get()).getMinDistanceFromCenter())) {
                        chosenPiecePair = candidatePiecePair;
                     } else {
                        totalCount -= candidatePiecePair.getSecond();
                        candidatePieces.remove(candidatePiecePair);
                     }
                     break;
                  }
               }
            }

            if (chosenPiecePair == null) {
               int chosenWeight = this.random.nextInt(totalCount) + 1;

               for (Pair<StructurePoolElement, Integer> candidate : candidatePieces) {
                  chosenWeight -= candidate.getSecond();
                  if (chosenWeight <= 0) {
                     chosenPiecePair = candidate;
                     break;
                  }
               }
            }

            StructurePoolElement candidatePiece = (StructurePoolElement)chosenPiecePair.getFirst();
            if (candidatePiece == EmptyPoolElement.INSTANCE) {
               return null;
            }

            Identifier pieceName = null;
            if (candidatePiece instanceof SinglePoolElement) {
               pieceName = (Identifier)((SinglePoolElementAccessor)candidatePiece).moogs_structures_getTemplate().left().orElse(null);
               if (pieceName != null
                  && this.currentPieceCounts.containsKey(pieceName)
                  && this.maximumPieceCounts.containsKey(pieceName)
                  && this.currentPieceCounts.get(pieceName) >= this.maximumPieceCounts.get(pieceName)) {
                  totalCount -= chosenPiecePair.getSecond();
                  candidatePieces.remove(chosenPiecePair);
                  continue;
               }
            }

            for (Rotation rotation : Rotation.getShuffled(this.random)) {
               List<JigsawBlockInfo> candidateJigsawBlocks = candidatePiece.getShuffledJigsawBlocks(
                  this.context.structureTemplateManager(), BlockPos.ZERO, rotation, this.random
               );
               BoundingBox tempCandidateBoundingBox = candidatePiece.getBoundingBox(this.context.structureTemplateManager(), BlockPos.ZERO, rotation);
               int candidateHeightAdjustments;
               if (doBoundaryAdjustments && tempCandidateBoundingBox.getYSpan() <= 16) {
                  candidateHeightAdjustments = candidateJigsawBlocks.stream()
                     .mapToInt(
                        pieceCandidateJigsawBlock -> {
                           if (!tempCandidateBoundingBox.isInside(
                              pieceCandidateJigsawBlock.info().pos().relative(JigsawBlock.getFrontFacing(pieceCandidateJigsawBlock.info().state()))
                           )) {
                              return 0;
                           } else {
                              String tgt = (String)pieceCandidateJigsawBlock.info().nbt().getString("pool").get();
                              Identifier targetPoolId = Identifier.tryParse(tgt);
                              if (targetPoolId == null) {
                                 return 0;
                              } else {
                                 ResourceKey<StructureTemplatePool> targetKey = ResourceKey.create(Registries.TEMPLATE_POOL, targetPoolId);
                                 Optional<Reference<StructureTemplatePool>> candOpt = this.poolLookup.get(targetKey);
                                 if (candOpt.isEmpty()) {
                                    MoogsStructuresCommon.LOGGER
                                       .warn(
                                          "Moog's Structure Lib: Non-existent child pool attempted to be spawned: {} which is being called from {}. Let Moog's Structure Lib dev (FinnDog) know about this log entry.",
                                          targetPoolId,
                                          candidatePiece instanceof SinglePoolElement spe
                                             ? ((SinglePoolElementAccessor)candidatePiece).moogs_structures_getTemplate().left().orElse(null)
                                             : "not SinglePoolElement"
                                       );
                                    return 0;
                                 } else {
                                    StructureTemplatePool candPool = (StructureTemplatePool)candOpt.get().value();
                                    int tallestFallback = ((StructureTemplatePool)candPool.getFallback().value())
                                       .getMaxSize(this.context.structureTemplateManager());
                                    int tallestPool = candPool.getMaxSize(this.context.structureTemplateManager());
                                    return Math.max(tallestPool, tallestFallback);
                                 }
                              }
                           }
                        }
                     )
                     .max()
                     .orElse(0);
               } else {
                  candidateHeightAdjustments = 0;
               }

               for (JigsawBlockInfo candidateJigsawBlock : candidateJigsawBlocks) {
                  if (GeneralUtils.canJigsawsAttach(jigsawBlock.info(), candidateJigsawBlock.info())) {
                     BlockPos candidateJigsawBlockPos = candidateJigsawBlock.info().pos();
                     BlockPos candidateJigsawBlockRelativePos = new BlockPos(
                        jigsawBlockTargetPos.getX() - candidateJigsawBlockPos.getX(),
                        jigsawBlockTargetPos.getY() - candidateJigsawBlockPos.getY(),
                        jigsawBlockTargetPos.getZ() - candidateJigsawBlockPos.getZ()
                     );
                     BoundingBox candidateBoundingBox = candidatePiece.getBoundingBox(
                        this.context.structureTemplateManager(), candidateJigsawBlockRelativePos, rotation
                     );
                     Projection candidatePlacementBehavior = candidatePiece.getProjection();
                     boolean isCandidateRigid = candidatePlacementBehavior == Projection.RIGID;
                     boolean isCandidatePieceOceanFloor = candidatePiece instanceof LegacyOceanBottomSinglePoolElement;
                     int candidateJigsawBlockRelativeY = candidateJigsawBlockPos.getY();
                     int candidateJigsawYOffsetNeeded = jigsawBlockRelativeY
                        - candidateJigsawBlockRelativeY
                        + JigsawBlock.getFrontFacing(jigsawBlock.info().state()).getStepY();
                     int adjustedCandidatePieceMinY;
                     if (isPieceRigid && !isPieceOceanFloor && isCandidateRigid && !isCandidatePieceOceanFloor) {
                        adjustedCandidatePieceMinY = pieceMinY + candidateJigsawYOffsetNeeded;
                     } else {
                        if (surfaceHeight == -1) {
                           surfaceHeight = GeneralUtils.getCachedFreeHeight(
                              this.context.chunkGenerator(),
                              jigsawBlockPos.getX(),
                              jigsawBlockPos.getZ(),
                              !isCandidatePieceOceanFloor && !isPieceOceanFloor ? Types.WORLD_SURFACE_WG : Types.OCEAN_FLOOR_WG,
                              heightLimitView,
                              this.context.randomState()
                           );
                        }

                        adjustedCandidatePieceMinY = surfaceHeight - candidateJigsawBlockRelativeY;
                     }

                     int candidatePieceYOffsetNeeded = adjustedCandidatePieceMinY - candidateBoundingBox.minY();
                     BoundingBox adjustedCandidateBoundingBox = candidateBoundingBox.moved(0, candidatePieceYOffsetNeeded, 0);
                     BlockPos adjustedCandidateJigsawBlockRelativePos = candidateJigsawBlockRelativePos.offset(0, candidatePieceYOffsetNeeded, 0);
                     if (candidateHeightAdjustments > 0) {
                        int k2 = Math.max(candidateHeightAdjustments + 1, adjustedCandidateBoundingBox.getYSpan());
                        adjustedCandidateBoundingBox.encapsulate(
                           new BlockPos(adjustedCandidateBoundingBox.minX(), adjustedCandidateBoundingBox.minY() + k2, adjustedCandidateBoundingBox.minZ())
                        );
                     }

                     if (adjustedCandidateBoundingBox.maxY() <= this.maxY && adjustedCandidateBoundingBox.minY() >= this.minY) {
                        AABB axisAlignedBB = AABB.of(adjustedCandidateBoundingBox);
                        AABB axisAlignedBBDeflated = axisAlignedBB.deflate(0.25);
                        boolean validBounds = false;
                        if (ignoreBounds
                           || ((BoxOctree)boxOctreeMutableObject.getValue()).boundaryContains(axisAlignedBBDeflated)
                              && !((BoxOctree)boxOctreeMutableObject.getValue()).intersectsAnyBox(axisAlignedBBDeflated)) {
                           ((BoxOctree)boxOctreeMutableObject.getValue()).addBox(axisAlignedBB);
                           validBounds = true;
                        }

                        if (validBounds) {
                           int newPieceGroundLevelDelta = piece.getGroundLevelDelta();
                           int groundLevelDelta;
                           if (isCandidateRigid && !isCandidatePieceOceanFloor) {
                              groundLevelDelta = newPieceGroundLevelDelta - candidateJigsawYOffsetNeeded;
                           } else {
                              groundLevelDelta = candidatePiece.getGroundLevelDelta();
                           }

                           PoolElementStructurePiece newPiece = new PoolElementStructurePiece(
                              this.context.structureTemplateManager(),
                              candidatePiece,
                              adjustedCandidateJigsawBlockRelativePos,
                              groundLevelDelta,
                              rotation,
                              adjustedCandidateBoundingBox,
                              this.liquidSettings
                           );
                           int candidateJigsawBlockY;
                           if (isPieceRigid && !isPieceOceanFloor) {
                              candidateJigsawBlockY = pieceMinY + jigsawBlockRelativeY;
                           } else if (isCandidateRigid && !isCandidatePieceOceanFloor) {
                              candidateJigsawBlockY = adjustedCandidatePieceMinY + candidateJigsawBlockRelativeY;
                           } else {
                              if (surfaceHeight == -1) {
                                 surfaceHeight = GeneralUtils.getCachedFreeHeight(
                                    this.context.chunkGenerator(),
                                    jigsawBlockPos.getX(),
                                    jigsawBlockPos.getZ(),
                                    !isCandidatePieceOceanFloor && !isPieceOceanFloor ? Types.WORLD_SURFACE_WG : Types.OCEAN_FLOOR_WG,
                                    heightLimitView,
                                    this.context.randomState()
                                 );
                              }

                              candidateJigsawBlockY = surfaceHeight + candidateJigsawYOffsetNeeded / 2;
                           }

                           piece.addJunction(
                              new JigsawJunction(
                                 jigsawBlockTargetPos.getX(),
                                 candidateJigsawBlockY - jigsawBlockRelativeY + newPieceGroundLevelDelta,
                                 jigsawBlockTargetPos.getZ(),
                                 candidateJigsawYOffsetNeeded,
                                 piecePlacementBehavior
                              )
                           );
                           newPiece.addJunction(
                              new JigsawJunction(
                                 jigsawBlockPos.getX(),
                                 candidateJigsawBlockY - candidateJigsawBlockRelativeY + groundLevelDelta,
                                 jigsawBlockPos.getZ(),
                                 -candidateJigsawYOffsetNeeded,
                                 piecePlacementBehavior
                              )
                           );
                           this.structurePieces.add(newPiece);
                           if (depth + 1 <= this.maxDepth) {
                              this.availablePieces
                                 .addLast(new PieceLimitedJigsawManager.Entry(newPiece, boxOctreeMutableObject, targetPieceBoundsTop, depth + 1));
                           }

                           if (pieceName != null && this.currentPieceCounts.containsKey(pieceName)) {
                              this.currentPieceCounts.put(pieceName, this.currentPieceCounts.get(pieceName) + 1);
                           }

                           return candidatePiece;
                        }
                     }
                  }
               }
            }

            totalCount -= chosenPiecePair.getSecond();
            candidatePieces.remove(chosenPiecePair);
         }

         return null;
      }
   }

   public record Entry(PoolElementStructurePiece piece, MutableObject<BoxOctree> boxOctreeMutableObject, int topYLimit, int depth) {
   }
}
