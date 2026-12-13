package dev.worldgen.lithostitched.worldgen.structure;

import com.google.common.collect.Lists;
import dev.worldgen.lithostitched.Lithostitched;
import dev.worldgen.lithostitched.api.worldgen.structure.MaxDistanceFromCenter;
import dev.worldgen.lithostitched.duck.StructurePoolAccess;
import dev.worldgen.lithostitched.worldgen.poolelement.DelegatingPoolElement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.Pools;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.SequencedPriorityIterator;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure.GenerationContext;
import net.minecraft.world.level.levelgen.structure.Structure.GenerationStub;
import net.minecraft.world.level.levelgen.structure.pools.DimensionPadding;
import net.minecraft.world.level.levelgen.structure.pools.EmptyPoolElement;
import net.minecraft.world.level.levelgen.structure.pools.JigsawJunction;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool.Projection;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasLookup;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.JigsawBlockInfo;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.phys.AABB;
import org.apache.commons.lang3.mutable.MutableObject;

public class AlternateJigsawGenerator {
   public static Optional<GenerationStub> generate(
      GenerationContext context, AlternateJigsawConfig config, boolean vanilla, int size, BlockPos pos, PoolAliasLookup aliasLookup
   ) {
      RegistryAccess registries = context.registryAccess();
      ChunkGenerator chunkGenerator = context.chunkGenerator();
      StructureTemplateManager structureTemplateManager = context.structureTemplateManager();
      LevelHeightAccessor heightLimitView = context.heightAccessor();
      WorldgenRandom random = context.random();
      Registry<StructureTemplatePool> registry = registries.lookupOrThrow(Registries.TEMPLATE_POOL);
      Rotation rotation = config.fixedRotation() ? Rotation.NONE : Rotation.getRandom(random);
      StructurePoolElement startingElement = config.startPool()
         .unwrapKey()
         .flatMap(resourceKey -> registry.getOptional(aliasLookup.lookup(resourceKey)))
         .orElse((StructureTemplatePool)config.startPool().value())
         .getRandomTemplate(random);
      if (startingElement == EmptyPoolElement.INSTANCE) {
         return Optional.empty();
      }

      Optional<Identifier> startJigsawName = config.startJigsawName();
      BlockPos startPos;
      if (startJigsawName.isPresent()) {
         Identifier identifier = startJigsawName.get();
         Optional<BlockPos> optional = findNamedJigsaw(startingElement, identifier, pos, rotation, structureTemplateManager, random);
         if (optional.isEmpty()) {
            Lithostitched.LOGGER
               .error(
                  "No starting jigsaw {} found in start pool {}",
                  identifier,
                  config.startPool().unwrapKey().map(key -> key.identifier().toString()).orElse("<unregistered>")
               );
            return Optional.empty();
         }

         startPos = optional.get();
      } else {
         startPos = pos;
      }

      Vec3i vec3i = startPos.subtract(pos);
      BlockPos blockPos2 = pos.subtract(vec3i);
      PoolElementStructurePiece piece = new PoolElementStructurePiece(
         structureTemplateManager,
         startingElement,
         blockPos2,
         startingElement.getGroundLevelDelta(),
         rotation,
         startingElement.getBoundingBox(structureTemplateManager, blockPos2, rotation),
         config.liquidSettings()
      );
      BoundingBox blockBox = piece.getBoundingBox();
      int originX = (blockBox.maxX() + blockBox.minX()) / 2;
      int originZ = (blockBox.maxZ() + blockBox.minZ()) / 2;
      Optional<Integer> y = config.startProjection()
         .map(
            either -> (Optional<Integer>)either.map(
               snap -> snap.findY(new BlockPos(originX, blockPos2.getY(), originZ), context, heightLimitView, context.randomState()),
               type -> Optional.of(pos.getY() + chunkGenerator.getFirstFreeHeight(originX, originZ, type, heightLimitView, context.randomState()))
            )
         )
         .orElseGet(() -> Optional.of(blockPos2.getY()));
      if (y.isEmpty()) {
         return Optional.empty();
      }

      int l = blockBox.minY() + piece.getGroundLevelDelta();
      piece.move(0, y.get() - l, 0);
      if (pieceWithinPaddingBounds(heightLimitView, config.dimensionPadding(), piece.getBoundingBox())) {
         return Optional.empty();
      }

      int originY = y.get() + vec3i.getY();
      return Optional.of(
         new GenerationStub(
            new BlockPos(originX, originY, originZ),
            collector -> {
               List<PoolElementStructurePiece> list = Lists.newArrayList();
               list.add(piece);
               if (size > 0) {
                  MaxDistanceFromCenter maxDistance = config.maxDistanceFromCenter();
                  AABB box = new AABB(
                     originX - maxDistance.horizontal(),
                     Math.max(originY - maxDistance.vertical(), heightLimitView.getMinY() + config.dimensionPadding().bottom()),
                     originZ - maxDistance.horizontal(),
                     originX + maxDistance.horizontal() + 1,
                     Math.min(originY + maxDistance.vertical() + 1, heightLimitView.getMaxY() - config.dimensionPadding().top()),
                     originZ + maxDistance.horizontal() + 1
                  );
                  BoxOctree boxOctree = new BoxOctree(box);
                  if (!getConfig(startingElement).otherPiecesCanIntersect()) {
                     boxOctree.addBox(AABB.of(blockBox));
                  }

                  generatePieces(
                     context,
                     vanilla,
                     size,
                     config.useExpansionHack(),
                     chunkGenerator,
                     structureTemplateManager,
                     heightLimitView,
                     random,
                     registry,
                     piece,
                     list,
                     boxOctree,
                     aliasLookup,
                     config.liquidSettings()
                  );
               }

               list.forEach(collector::addPiece);
            }
         )
      );
   }

   private static boolean pieceWithinPaddingBounds(LevelHeightAccessor levelHeightAccessor, DimensionPadding dimensionPadding, BoundingBox boundingBox) {
      if (dimensionPadding == DimensionPadding.ZERO) {
         return false;
      }

      int minY = levelHeightAccessor.getMinY() + dimensionPadding.bottom();
      int maxY = levelHeightAccessor.getMaxY() - dimensionPadding.top();
      return boundingBox.minY() < minY || boundingBox.maxY() > maxY;
   }

   private static Optional<BlockPos> findNamedJigsaw(
      StructurePoolElement pool, Identifier name, BlockPos pos, Rotation rotation, StructureTemplateManager structureManager, WorldgenRandom random
   ) {
      for (JigsawBlockInfo jigsawBlock : pool.getShuffledJigsawBlocks(structureManager, pos, rotation, random)) {
         if (name.equals(jigsawBlock.name())) {
            return Optional.of(jigsawBlock.info().pos());
         }
      }

      return Optional.empty();
   }

   private static void generatePieces(
      GenerationContext context,
      boolean vanilla,
      int maxSize,
      boolean useExpansionHack,
      ChunkGenerator chunkGenerator,
      StructureTemplateManager structureTemplateManager,
      LevelHeightAccessor heightLimitView,
      RandomSource random,
      Registry<StructureTemplatePool> structurePoolRegistry,
      PoolElementStructurePiece firstPiece,
      List<PoolElementStructurePiece> pieces,
      BoxOctree boxOctree,
      PoolAliasLookup aliasLookup,
      LiquidSettings liquidSettings
   ) {
      AlternateJigsawGenerator.StructurePoolGenerator generator = new AlternateJigsawGenerator.StructurePoolGenerator(
         context, vanilla, structurePoolRegistry, maxSize, chunkGenerator, structureTemplateManager, pieces, random
      );
      generator.generatePiece(firstPiece, boxOctree, 0, useExpansionHack, heightLimitView, aliasLookup, liquidSettings);

      while (generator.pieces.hasNext()) {
         AlternateJigsawGenerator.PieceState pieceState = (AlternateJigsawGenerator.PieceState)generator.pieces.next();
         generator.generatePiece(pieceState.piece, pieceState.octree, pieceState.currentSize, useExpansionHack, heightLimitView, aliasLookup, liquidSettings);
      }
   }

   private static dev.worldgen.lithostitched.worldgen.poolelement.DelegatingConfig getConfig(StructurePoolElement element) {
      return element instanceof DelegatingPoolElement delegating
         ? delegating.config()
         : new dev.worldgen.lithostitched.worldgen.poolelement.DelegatingConfig(element);
   }

   private record PieceState(PoolElementStructurePiece piece, BoxOctree octree, int currentSize) {
   }

   static final class StructurePoolGenerator {
      private final GenerationContext context;
      private final boolean vanilla;
      private final Registry<StructureTemplatePool> registry;
      private final int maxSize;
      private final ChunkGenerator chunkGenerator;
      private final StructureTemplateManager structureTemplateManager;
      private final List<? super PoolElementStructurePiece> piecesToPlace;
      private final RandomSource random;
      private final Map<Identifier, Integer> groupCounts = new HashMap<>();
      final SequencedPriorityIterator<AlternateJigsawGenerator.PieceState> pieces = new SequencedPriorityIterator();

      private StructurePoolGenerator(
         GenerationContext context,
         boolean vanilla,
         Registry<StructureTemplatePool> registry,
         int maxSize,
         ChunkGenerator chunkGenerator,
         StructureTemplateManager structureTemplateManager,
         List<? super PoolElementStructurePiece> children,
         RandomSource random
      ) {
         this.context = context;
         this.vanilla = vanilla;
         this.registry = registry;
         this.maxSize = maxSize;
         this.chunkGenerator = chunkGenerator;
         this.structureTemplateManager = structureTemplateManager;
         this.piecesToPlace = children;
         this.random = random;
      }

      private void generatePiece(
         PoolElementStructurePiece parentPiece,
         BoxOctree parentOctree,
         int depth,
         boolean useExpansionHack,
         LevelHeightAccessor world,
         PoolAliasLookup aliasLookup,
         LiquidSettings liquidSettings
      ) {
         StructurePoolElement anchorElement = parentPiece.getElement();
         BoundingBox parentBoundingBox = parentPiece.getBoundingBox();
         BoxOctree directParentOctree = null;

         for (JigsawBlockInfo anchorJigsaw : anchorElement.getShuffledJigsawBlocks(
            this.structureTemplateManager, parentPiece.getPosition(), parentPiece.getRotation(), this.random
         )) {
            StructureBlockInfo anchorInfo = anchorJigsaw.info();
            BlockPos candidateConnectorPos = adjustJigsawPos(anchorInfo);
            Holder<StructureTemplatePool> poolEntry = this.getTemplatePoolHolder(aliasLookup.lookup(anchorJigsaw.pool()), candidateConnectorPos);
            if (poolEntry != null) {
               boolean connectorInParentBoundingBox = parentBoundingBox.isInside(candidateConnectorPos);
               BoxOctree octree;
               if (connectorInParentBoundingBox && !AlternateJigsawGenerator.getConfig(anchorElement).otherPiecesCanIntersect()) {
                  if (directParentOctree == null) {
                     directParentOctree = new BoxOctree(AABB.of(parentBoundingBox));
                  }

                  octree = directParentOctree;
               } else {
                  octree = parentOctree;
               }

               MutableObject<List<ResourceKey<StructureTemplatePool>>> checkedPools = new MutableObject(new ArrayList());
               this.findAndTestChildCandidates(
                  poolEntry, checkedPools, parentPiece, anchorJigsaw, octree, -1, depth, useExpansionHack, world, true, aliasLookup, liquidSettings
               );
            }
         }
      }

      private void findAndTestChildCandidates(
         Holder<StructureTemplatePool> entry,
         MutableObject<List<ResourceKey<StructureTemplatePool>>> checkedPools,
         PoolElementStructurePiece parentPiece,
         JigsawBlockInfo anchorJigsawInfo,
         BoxOctree octree,
         int k,
         int depth,
         boolean useExpansionHack,
         LevelHeightAccessor world,
         boolean firstIteration,
         PoolAliasLookup aliasLookup,
         LiquidSettings liquidSettings
      ) {
         List<StructurePoolElement> childCandidates = this.getPoolElements(entry.unwrapKey().orElse(Pools.EMPTY), checkedPools, depth, firstIteration);
         if (!childCandidates.isEmpty()) {
            boolean foundChild = this.findValidChildPiece(
               childCandidates, parentPiece, anchorJigsawInfo, octree, k, depth, useExpansionHack, world, aliasLookup, liquidSettings
            );
            if (!foundChild) {
               this.findAndTestChildCandidates(
                  ((StructureTemplatePool)entry.value()).getFallback(),
                  checkedPools,
                  parentPiece,
                  anchorJigsawInfo,
                  octree,
                  k,
                  depth,
                  useExpansionHack,
                  world,
                  false,
                  aliasLookup,
                  liquidSettings
               );
            }
         }
      }

      private List<StructurePoolElement> getPoolElements(
         ResourceKey<StructureTemplatePool> poolKey, MutableObject<List<ResourceKey<StructureTemplatePool>>> checkedPools, int depth, boolean firstIteration
      ) {
         if (poolKey == Pools.EMPTY) {
            return List.of();
         }

         if (Lithostitched.breaksSeedParity() || !this.vanilla) {
            if (!((List)checkedPools.get()).contains(poolKey)) {
               ((List)checkedPools.get()).add(poolKey);
               Holder<StructureTemplatePool> pool = (Holder<StructureTemplatePool>)this.registry.get(poolKey).orElseThrow();
               if (depth == this.maxSize && firstIteration) {
                  pool = ((StructureTemplatePool)pool.value()).getFallback();
               }

               return ((StructurePoolAccess)pool.value()).getLithostitchedTemplates().shuffle(this.random);
            } else {
               StringBuilder stringBuilder = new StringBuilder();

               for (ResourceKey<StructureTemplatePool> checkedPoolKey : (List)checkedPools.get()) {
                  stringBuilder.append(checkedPoolKey.identifier()).append(" -> ");
               }

               stringBuilder.append(poolKey.identifier());
               Lithostitched.debug("Template pool fallback chain found: {}", stringBuilder);
               return List.of();
            }
         } else {
            if (!firstIteration) {
               return List.of();
            }

            Holder<StructureTemplatePool> pool = (Holder<StructureTemplatePool>)this.registry.get(poolKey).orElseThrow();
            Holder<StructureTemplatePool> fallback = ((StructureTemplatePool)pool.value()).getFallback();
            List<StructurePoolElement> elements = new ArrayList<>();
            if (depth != this.maxSize) {
               elements.addAll(((StructureTemplatePool)pool.value()).getShuffledTemplates(this.random));
            }

            elements.addAll(((StructureTemplatePool)fallback.value()).getShuffledTemplates(this.random));
            return elements;
         }
      }

      private boolean findValidChildPiece(
         List<StructurePoolElement> elements,
         PoolElementStructurePiece parentPiece,
         JigsawBlockInfo anchorJigsaw,
         BoxOctree octree,
         int k,
         int depth,
         boolean useExpansionHack,
         LevelHeightAccessor world,
         PoolAliasLookup aliasLookup,
         LiquidSettings liquidSettings
      ) {
         StructureBlockInfo anchorInfo = anchorJigsaw.info();
         BlockPos anchorPos = anchorInfo.pos();
         BlockPos candidateConnectorPos = adjustJigsawPos(anchorInfo);
         int parentMinY = parentPiece.getBoundingBox().minY();
         int anchorDistanceToFloor = anchorPos.getY() - parentMinY;
         Projection parentProjection = parentPiece.getElement().getProjection();
         boolean parentRigid = parentProjection == Projection.RIGID;
         Iterator var18 = elements.iterator();

         while (true) {
            StructurePoolElement element;
            dev.worldgen.lithostitched.worldgen.poolelement.DelegatingConfig config;
            boolean isDelegating;
            do {
               if (!var18.hasNext()) {
                  return false;
               }

               element = (StructurePoolElement)var18.next();
               if (element == EmptyPoolElement.INSTANCE) {
                  return true;
               }

               config = new dev.worldgen.lithostitched.worldgen.poolelement.DelegatingConfig(element);
               isDelegating = false;
               if (!(element instanceof DelegatingPoolElement delegating)) {
                  break;
               }

               config = delegating.config();
               isDelegating = true;
            } while (config.shouldCancelPlacement(this.context, candidateConnectorPos, depth, this.groupCounts.getOrDefault(config.getName(), 0)));

            for (Rotation rotation : Rotation.getShuffled(this.random)) {
               List<JigsawBlockInfo> connectorJigsaws = element.getShuffledJigsawBlocks(this.structureTemplateManager, BlockPos.ZERO, rotation, this.random);
               BoundingBox connectorBoundingBox = element.getBoundingBox(this.structureTemplateManager, BlockPos.ZERO, rotation);
               int l;
               if (useExpansionHack && connectorBoundingBox.getYSpan() <= 16) {
                  l = connectorJigsaws.stream().mapToInt(jigsawInfo -> {
                     StructureBlockInfo blockInfo = jigsawInfo.info();
                     if (!connectorBoundingBox.isInside(adjustJigsawPos(blockInfo))) {
                        return 0;
                     }

                     ResourceKey<StructureTemplatePool> registryKey2 = aliasLookup.lookup(jigsawInfo.pool());
                     Optional<? extends Holder<StructureTemplatePool>> optional1 = this.registry.get(registryKey2);
                     Optional<Holder<StructureTemplatePool>> optional2 = optional1.map(entry -> ((StructureTemplatePool)entry.value()).getFallback());
                     int i2 = optional1.<Integer>map(entry -> ((StructureTemplatePool)entry.value()).getMaxSize(this.structureTemplateManager)).orElse(0);
                     int j2 = optional2.<Integer>map(entry -> ((StructureTemplatePool)entry.value()).getMaxSize(this.structureTemplateManager)).orElse(0);
                     return Math.max(i2, j2);
                  }).max().orElse(0);
               } else {
                  l = 0;
               }

               for (JigsawBlockInfo connectorJigsawInfo : connectorJigsaws) {
                  if (JigsawBlock.canAttach(anchorJigsaw, connectorJigsawInfo)) {
                     BlockPos connectorPos = connectorJigsawInfo.info().pos();
                     BlockPos blockPos5 = candidateConnectorPos.subtract(connectorPos);
                     BoundingBox blockBox3 = element.getBoundingBox(this.structureTemplateManager, blockPos5, rotation);
                     int m = blockBox3.minY();
                     Projection connectorProjection = element.getProjection();
                     boolean connectorProjectionRigid = connectorProjection == Projection.RIGID;
                     int connectorY = connectorPos.getY();
                     int o = anchorDistanceToFloor - connectorY + JigsawBlock.getFrontFacing(anchorInfo.state()).getStepY();
                     int p;
                     if (parentRigid && connectorProjectionRigid) {
                        p = parentMinY + o;
                     } else {
                        if (k == -1) {
                           k = this.chunkGenerator
                              .getFirstFreeHeight(anchorPos.getX(), anchorPos.getZ(), config.terrainMatchingHeightmap(), world, this.context.randomState());
                        }

                        p = k - connectorY;
                     }

                     int q = p - m;
                     BoundingBox blockBox4 = blockBox3.moved(0, q, 0);
                     BlockPos blockPos6 = blockPos5.offset(0, q, 0);
                     if (l > 0) {
                        int r = Math.max(l + 1, blockBox4.maxY() - blockBox4.minY());
                        blockBox4.encapsulate(new BlockPos(blockBox4.minX(), blockBox4.minY() + r, blockBox4.minZ()));
                     }

                     if (config.allowBoundingBoxCollisions() || octree.withinBoundsButNotIntersectingChildren(AABB.of(blockBox4).deflate(0.25))) {
                        if (isDelegating) {
                           this.groupCounts.put(config.getName(), this.groupCounts.getOrDefault(config.getName(), 0) + 1);
                        }

                        if (!config.otherPiecesCanIntersect()) {
                           octree.addBox(AABB.of(blockBox4));
                        }

                        int r = parentPiece.getGroundLevelDelta();
                        int s;
                        if (connectorProjectionRigid) {
                           s = r - o;
                        } else {
                           s = element.getGroundLevelDelta();
                        }

                        PoolElementStructurePiece poolStructurePiece = new PoolElementStructurePiece(
                           this.structureTemplateManager, element, blockPos6, s, rotation, blockBox4, liquidSettings
                        );
                        int t;
                        if (parentRigid) {
                           t = parentMinY + anchorDistanceToFloor;
                        } else if (connectorProjectionRigid) {
                           t = p + connectorY;
                        } else {
                           if (k == -1) {
                              k = this.chunkGenerator
                                 .getFirstFreeHeight(anchorPos.getX(), anchorPos.getZ(), config.terrainMatchingHeightmap(), world, this.context.randomState());
                           }

                           t = k + o / 2;
                        }

                        parentPiece.addJunction(
                           new JigsawJunction(candidateConnectorPos.getX(), t - anchorDistanceToFloor + r, candidateConnectorPos.getZ(), o, connectorProjection)
                        );
                        poolStructurePiece.addJunction(new JigsawJunction(anchorPos.getX(), t - connectorY + s, anchorPos.getZ(), -o, parentProjection));
                        this.piecesToPlace.add(poolStructurePiece);
                        if (depth + 1 <= this.maxSize) {
                           AlternateJigsawGenerator.PieceState pieceState = new AlternateJigsawGenerator.PieceState(poolStructurePiece, octree, depth + 1);
                           this.pieces.add(pieceState, anchorJigsaw.placementPriority());
                        }

                        return true;
                     }
                  }
               }
            }
         }
      }

      private Holder<StructureTemplatePool> getTemplatePoolHolder(ResourceKey<StructureTemplatePool> key, BlockPos pos) {
         Optional<? extends Holder<StructureTemplatePool>> optional = this.registry.get(key);
         if (optional.isEmpty()) {
            Lithostitched.LOGGER.warn("Couldn't find template pool reference: {} (Jigsaw block location: {})", key.identifier(), pos.toShortString());
         } else {
            Holder<StructureTemplatePool> regularPool = (Holder<StructureTemplatePool>)optional.get();
            if (((StructureTemplatePool)regularPool.value()).size() != 0) {
               return regularPool;
            }

            if (!regularPool.is(Pools.EMPTY)) {
               Lithostitched.LOGGER.warn("Referenced template pool is empty: {} (Jigsaw block location: {})", key.identifier(), pos.toShortString());
            }
         }

         return null;
      }

      private static BlockPos adjustJigsawPos(StructureBlockInfo jigsawInfo) {
         return jigsawInfo.pos().relative(JigsawBlock.getFrontFacing(jigsawInfo.state()));
      }
   }
}
