package com.lion.nyctophobia.world.structures;

import com.lion.nyctophobia.init.NStructures;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.Structure.GenerationContext;
import net.minecraft.world.level.levelgen.structure.Structure.GenerationStub;
import net.minecraft.world.level.levelgen.structure.Structure.StructureSettings;
import net.minecraft.world.level.levelgen.structure.pools.DimensionPadding;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasLookup;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure.MaxDistance;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;

public class MushroomStructure extends Structure {
   public static final MapCodec<MushroomStructure> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            settingsCodec(instance),
            StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter(structure -> structure.startPool),
            Identifier.CODEC.optionalFieldOf("start_jigsaw_name").forGetter(structure -> structure.startJigsawName),
            Codec.intRange(0, 30).fieldOf("size").forGetter(structure -> structure.size),
            HeightProvider.CODEC.fieldOf("start_height").forGetter(structure -> structure.startHeight),
            Types.CODEC.optionalFieldOf("project_start_to_heightmap").forGetter(structure -> structure.projectStartToHeightmap),
            Codec.intRange(1, 128).fieldOf("max_distance_from_center").forGetter(structure -> structure.maxDistanceFromCenter)
         )
         .apply(instance, MushroomStructure::new)
   );
   private final Holder<StructureTemplatePool> startPool;
   private final Optional<Identifier> startJigsawName;
   private final int size;
   private final HeightProvider startHeight;
   private final Optional<Types> projectStartToHeightmap;
   private final int maxDistanceFromCenter;

   public MushroomStructure(
      StructureSettings config,
      Holder<StructureTemplatePool> startPool,
      Optional<Identifier> startJigsawName,
      int size,
      HeightProvider startHeight,
      Optional<Types> projectStartToHeightmap,
      int maxDistanceFromCenter
   ) {
      super(config);
      this.startPool = startPool;
      this.startJigsawName = startJigsawName;
      this.size = size;
      this.startHeight = startHeight;
      this.projectStartToHeightmap = projectStartToHeightmap;
      this.maxDistanceFromCenter = maxDistanceFromCenter;
   }

   private static boolean extraSpawningChecks(GenerationContext context) {
      ChunkPos chunkpos = context.chunkPos();
      return context.chunkGenerator()
            .getFirstOccupiedHeight(
               chunkpos.getMinBlockX(), chunkpos.getMinBlockZ(), Types.MOTION_BLOCKING_NO_LEAVES, context.heightAccessor(), context.randomState()
            )
         > 64;
   }

   public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
      if (!extraSpawningChecks(context)) {
         return Optional.empty();
      }

      int startY = this.startHeight.sample(context.random(), new WorldGenerationContext(context.chunkGenerator(), context.heightAccessor()));
      ChunkPos chunkPos = context.chunkPos();
      BlockPos blockPos = new BlockPos(chunkPos.getMinBlockX(), startY, chunkPos.getMinBlockZ());
      return JigsawPlacement.addPieces(
         context,
         this.startPool,
         this.startJigsawName,
         this.size,
         blockPos,
         false,
         this.projectStartToHeightmap,
         new MaxDistance(this.maxDistanceFromCenter),
         PoolAliasLookup.EMPTY,
         DimensionPadding.ZERO,
         LiquidSettings.APPLY_WATERLOGGING
      );
   }

   public StructureType<?> type() {
      return NStructures.MUSHROOM_STRUCTURE.get();
   }
}
