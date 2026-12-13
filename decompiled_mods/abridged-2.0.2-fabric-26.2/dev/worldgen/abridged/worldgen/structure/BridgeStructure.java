package dev.worldgen.abridged.worldgen.structure;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.worldgen.abridged.Abridged;
import dev.worldgen.abridged.config.ConfigState;
import dev.worldgen.lithostitched.api.util.WeightedList;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Holder.Reference;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.DensityFunction.SinglePointContext;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.Structure.GenerationContext;
import net.minecraft.world.level.levelgen.structure.Structure.GenerationStub;
import net.minecraft.world.level.levelgen.structure.Structure.StructureSettings;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public class BridgeStructure extends Structure {
   public static final MapCodec<BridgeStructure> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(settingsCodec(instance), Codec.INT.fieldOf("max_chunk_radius").forGetter(BridgeStructure::maxChunkRadius))
         .apply(instance, BridgeStructure::new)
   );
   public static final StructureType<BridgeStructure> TYPE = () -> CODEC;
   private final int maxChunkRadius;

   protected BridgeStructure(StructureSettings baseSettings, int maxChunkRadius) {
      super(baseSettings);
      this.maxChunkRadius = maxChunkRadius;
   }

   public int maxChunkRadius() {
      return this.maxChunkRadius;
   }

   public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
      if (context.random().nextFloat() > ((ConfigState)Abridged.CONFIG.getState()).frequency) {
         return Optional.empty();
      }

      BlockPos origin = new BlockPos(context.chunkPos().getMiddleBlockX(), 90, context.chunkPos().getMiddleBlockZ());
      BridgeStructure.Heightmaps heightmaps = this.buildHeightmapData(context, origin);
      List<Reference<BridgeConfig>> configs = context.registryAccess().lookupOrThrow(BridgeConfig.KEY).listElements().toList();

      for (int index : Util.toShuffledList(IntStream.rangeClosed(0, configs.size() - 1), context.random())) {
         Holder<BridgeConfig> config = (Holder<BridgeConfig>)configs.get(index);
         BridgeStructure.BridgeData bridgeData = this.getBridgeData(context, origin, heightmaps, (BridgeConfig)config.value());
         if (bridgeData != null) {
            BlockPos pos = new BlockPos(context.chunkPos().getMiddleBlockX(), bridgeData.getHeight(), context.chunkPos().getMiddleBlockZ());
            return onTopOfChunkCenter(
               context, Types.OCEAN_FLOOR_WG, collector -> addPieces(context.structureTemplateManager(), context.random(), pos, collector, bridgeData, config)
            );
         }
      }

      return Optional.empty();
   }

   private BridgeStructure.BridgeData getBridgeData(GenerationContext context, BlockPos pos, BridgeStructure.Heightmaps heightmaps, BridgeConfig config) {
      if (!config.condition().test(context, pos)) {
         return null;
      }

      BridgeStructure.BridgeData xBridgeData = this.findValidSegmentLayout(Direction.EAST, heightmaps, config);
      return xBridgeData != null ? xBridgeData : this.findValidSegmentLayout(Direction.SOUTH, heightmaps, config);
   }

   private BridgeStructure.BridgeData findValidSegmentLayout(Direction direction, BridgeStructure.Heightmaps heightmaps, BridgeConfig config) {
      List<Integer> leftHeights = heightmaps.heights().get(direction.getOpposite());
      List<Integer> rightHeights = heightmaps.heights().get(direction);
      Integer negativeHeight = null;
      Integer positiveHeight = null;
      Integer chunkOffset = null;
      Integer totalSegments = null;

      for (int k = 0; k < leftHeights.size(); k++) {
         Integer leftHeight = leftHeights.get(k);
         if (config.height().isValueInRange(leftHeight)) {
            for (int l = 0; l < rightHeights.size(); l++) {
               Integer rightHeight = rightHeights.get(l);
               if (config.height().isValueInRange(rightHeight)) {
                  int segments = k + l + 2;
                  if (Math.abs(leftHeight - rightHeight) <= config.maxHeightDifference() && config.segments().isValueInRange(segments)) {
                     negativeHeight = leftHeight;
                     positiveHeight = rightHeight;
                     chunkOffset = -k - 1;
                     totalSegments = segments;
                     return negativeHeight == null
                        ? null
                        : new BridgeStructure.BridgeData(negativeHeight, positiveHeight, chunkOffset, totalSegments, direction);
                  }
               }
            }
         }
      }

      return negativeHeight == null ? null : new BridgeStructure.BridgeData(negativeHeight, positiveHeight, chunkOffset, totalSegments, direction);
   }

   private BridgeStructure.Heightmaps buildHeightmapData(GenerationContext context, BlockPos pos) {
      return new BridgeStructure.Heightmaps(
         new EnumMap<>(
            Map.of(
               Direction.NORTH,
               this.buildHeightmapList(context, pos, Direction.NORTH),
               Direction.EAST,
               this.buildHeightmapList(context, pos, Direction.EAST),
               Direction.SOUTH,
               this.buildHeightmapList(context, pos, Direction.SOUTH),
               Direction.WEST,
               this.buildHeightmapList(context, pos, Direction.WEST)
            )
         )
      );
   }

   private List<Integer> buildHeightmapList(GenerationContext context, BlockPos pos, Direction direction) {
      List<Integer> heights = new ArrayList<>();

      for (int j = 1; j <= this.maxChunkRadius; j++) {
         int height = getHeightmap(pos.relative(direction, 16 * j), context);
         if (j != 1 && heights.getLast() > height) {
            break;
         }

         heights.add(height);
      }

      return heights;
   }

   private static int getHeightmap(BlockPos pos, GenerationContext context) {
      ChunkGenerator generator = context.chunkGenerator();
      if (generator instanceof NoiseBasedChunkGenerator && !((ConfigState)Abridged.CONFIG.getState()).directlySampleHeightmap) {
         double depthAtSeaLevel = context.randomState().router().depth().compute(new SinglePointContext(pos.getX(), 64, pos.getZ()));
         return (int)((depthAtSeaLevel + 0.5) * 128.0) + 2;
      } else {
         return generator.getFirstFreeHeight(pos.getX(), pos.getZ(), Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
      }
   }

   public static void addPieces(
      StructureTemplateManager manager,
      RandomSource random,
      BlockPos pos,
      StructurePieceAccessor pieceAccessor,
      BridgeStructure.BridgeData bridgeData,
      Holder<BridgeConfig> holder
   ) {
      BridgeConfig config = (BridgeConfig)holder.value();

      for (int i = 0; i < bridgeData.totalSegments(); i++) {
         if (i == 0) {
            pieceAccessor.addPiece(
               new BridgePiece(
                  manager,
                  getId(config.edge().negative(), random),
                  pos.relative(bridgeData.direction(), (bridgeData.chunkOffset() + i) * 16),
                  bridgeData.getRotation(),
                  holder
               )
            );
         } else if (i == bridgeData.totalSegments() - 1) {
            pieceAccessor.addPiece(
               new BridgePiece(
                  manager,
                  getId(config.edge().positive(), random),
                  pos.relative(bridgeData.direction(), (bridgeData.chunkOffset() + i) * 16 + 15),
                  bridgeData.getRotation(),
                  Mirror.FRONT_BACK,
                  holder
               )
            );
         } else {
            pieceAccessor.addPiece(
               new BridgePiece(
                  manager,
                  getId(config.base(), random),
                  pos.relative(bridgeData.direction(), (bridgeData.chunkOffset() + i) * 16),
                  bridgeData.getRotation(),
                  holder
               )
            );
         }
      }

      pieceAccessor.addPiece(
         new BridgePiece(
            manager,
            BridgePiece.BEARD_BASE,
            pos.relative(bridgeData.direction(), bridgeData.chunkOffset() * 16).relative(Direction.DOWN, -1),
            bridgeData.getRotation(),
            holder
         )
      );
      pieceAccessor.addPiece(
         new BridgePiece(
            manager,
            BridgePiece.BEARD_BASE,
            pos.relative(bridgeData.direction(), (bridgeData.chunkOffset() + bridgeData.totalSegments()) * 16 - 8).relative(Direction.DOWN, -1),
            bridgeData.getRotation(),
            holder
         )
      );
   }

   private static Identifier getId(WeightedList<Identifier> ids, RandomSource random) {
      return (Identifier)ids.getRandomOrThrow(random);
   }

   public void afterPlace(
      WorldGenLevel level,
      StructureManager structureAccessor,
      ChunkGenerator chunkGenerator,
      RandomSource random,
      BoundingBox box,
      ChunkPos chunkPos,
      PiecesContainer piecesContainer
   ) {
      MutableBlockPos pos = new MutableBlockPos();
      int minY = level.dimensionType().minY();
      BoundingBox blockBox = piecesContainer.calculateBoundingBox();
      int baseY = blockBox.minY();
      List<StructurePiece> pieces = piecesContainer.pieces();
      if (!pieces.isEmpty() && pieces.getFirst() instanceof BridgePiece) {
         Identifier configId = ((BridgePiece)pieces.getFirst()).configId;
         Optional<Reference<BridgeConfig>> config = level.registryAccess().lookupOrThrow(BridgeConfig.KEY).get(ResourceKey.create(BridgeConfig.KEY, configId));
         if (!config.isEmpty()) {
            for (int x = box.minX(); x <= box.maxX(); x++) {
               for (int z = box.minZ(); z <= box.maxZ(); z++) {
                  pos.set(x, baseY, z);
                  BlockState state = level.getBlockState(pos);

                  for (BridgeConfig.Extension extension : ((BridgeConfig)config.get().value()).extensions()) {
                     if (state.is(extension.blocks()) && blockBox.isInside(pos) && piecesContainer.isInsidePiece(pos)) {
                        for (int y = baseY - 1; y > minY; y--) {
                           pos.setY(y);
                           if (!level.isEmptyBlock(pos) && !level.getBlockState(pos).liquid() && !level.getBlockState(pos).is(BlockTags.DIRT)) {
                              break;
                           }

                           level.setBlock(pos, extension.extendedState().getState(level, random, pos), 3);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public StructureType<?> type() {
      return TYPE;
   }

   public record BridgeData(Integer leftHeight, Integer rightHeight, Integer chunkOffset, Integer totalSegments, Direction direction) {
      public Rotation getRotation() {
         return this.direction.getAxis() == Axis.X ? Rotation.NONE : Rotation.CLOCKWISE_90;
      }

      public Integer getHeight() {
         return Math.min(this.leftHeight, this.rightHeight);
      }
   }

   public record Heightmaps(EnumMap<Direction, List<Integer>> heights) {
   }
}
