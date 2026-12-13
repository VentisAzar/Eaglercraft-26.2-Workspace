package dev.worldgen.lithostitched.worldgen.poolelement;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.core.Vec3i;
import net.minecraft.data.worldgen.Pools;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.block.entity.JigsawBlockEntity.JointType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElementType;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool.Projection;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.JigsawBlockInfo;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

public class LithostitchedFeaturePoolElement extends StructurePoolElement {
   public static final MapCodec<LithostitchedFeaturePoolElement> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(LithostitchedFeatureConfig.CODEC.forGetter(LithostitchedFeaturePoolElement::config), projectionCodec())
         .apply(i, LithostitchedFeaturePoolElement::new)
   );
   public static final StructurePoolElementType<LithostitchedFeaturePoolElement> TYPE = () -> CODEC;
   private final LithostitchedFeatureConfig config;
   private final CompoundTag defaultJigsawNBT;

   protected LithostitchedFeaturePoolElement(LithostitchedFeatureConfig config, Projection projection) {
      super(projection);
      this.config = config;
      this.defaultJigsawNBT = this.fillDefaultJigsawNBT();
   }

   public LithostitchedFeatureConfig config() {
      return this.config;
   }

   private CompoundTag fillDefaultJigsawNBT() {
      CompoundTag tag = new CompoundTag();
      tag.store("name", Identifier.CODEC, this.config().jigsawName());
      tag.putString("final_state", "minecraft:air");
      tag.store("pool", JigsawBlockEntity.POOL_CODEC, Pools.EMPTY);
      tag.store("target", Identifier.CODEC, this.config().targetName());
      tag.store("joint", JointType.CODEC, JointType.ROLLABLE);
      return tag;
   }

   public Vec3i getSize(StructureTemplateManager structureTemplateManager, Rotation rotation) {
      return Vec3i.ZERO;
   }

   public List<JigsawBlockInfo> getShuffledJigsawBlocks(
      StructureTemplateManager structureTemplateManager, BlockPos position, Rotation rotation, RandomSource random
   ) {
      return List.of(
         JigsawBlockInfo.of(
            new StructureBlockInfo(
               position,
               (BlockState)Blocks.JIGSAW.defaultBlockState().setValue(JigsawBlock.ORIENTATION, FrontAndTop.fromFrontAndTop(Direction.DOWN, Direction.SOUTH)),
               this.defaultJigsawNBT
            )
         )
      );
   }

   public BoundingBox getBoundingBox(StructureTemplateManager structureTemplateManager, BlockPos position, Rotation rotation) {
      Vec3i size = this.getSize(structureTemplateManager, rotation);
      return new BoundingBox(
         position.getX(), position.getY(), position.getZ(), position.getX() + size.getX(), position.getY() + size.getY(), position.getZ() + size.getZ()
      );
   }

   public boolean place(
      StructureTemplateManager structureTemplateManager,
      WorldGenLevel level,
      StructureManager structureManager,
      ChunkGenerator generator,
      BlockPos position,
      BlockPos referencePos,
      Rotation rotation,
      BoundingBox chunkBB,
      RandomSource random,
      LiquidSettings liquidSettings,
      boolean keepJigsaws
   ) {
      return ((PlacedFeature)this.config.feature().value()).place(level, generator, random, position);
   }

   public StructurePoolElementType<?> getType() {
      return TYPE;
   }
}
