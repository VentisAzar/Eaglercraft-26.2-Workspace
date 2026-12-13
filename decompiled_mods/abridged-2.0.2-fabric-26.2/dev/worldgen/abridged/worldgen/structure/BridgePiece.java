package dev.worldgen.abridged.worldgen.structure;

import dev.worldgen.abridged.Abridged;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public class BridgePiece extends TemplateStructurePiece {
   public static final Identifier BEARD_BASE = Abridged.id("beard_base");
   public static final StructurePieceType TYPE = BridgePiece::new;
   public final int width;
   public final Identifier configId;
   public final Identifier processorId;

   public BridgePiece(StructureTemplateManager manager, Identifier id, BlockPos pos, Rotation rotation, Holder<BridgeConfig> config) {
      this(manager, id, pos, rotation, Mirror.NONE, config);
   }

   public BridgePiece(StructureTemplateManager manager, Identifier id, BlockPos pos, Rotation rotation, Mirror mirror, Holder<BridgeConfig> config) {
      super(TYPE, 0, manager, id, id.toString(), new StructurePlaceSettings().setRotation(rotation).setMirror(mirror), pos);
      this.width = ((BridgeConfig)config.value()).width();
      this.configId = ((ResourceKey)config.unwrapKey().get()).identifier();
      this.processorId = ((BridgeConfig)config.value()).getProcessorId();
      if (this.templateName.equals(BEARD_BASE.toString())) {
         this.boundingBox = getBoundingBox(this.width, this.placeSettings(), this.templatePosition);
      }
   }

   public BridgePiece(StructureTemplateManager manager, CompoundTag nbt) {
      super(
         TYPE,
         nbt,
         manager,
         id -> new StructurePlaceSettings()
            .setRotation(Rotation.valueOf(Abridged.getString(nbt, "rotation")))
            .setMirror(Mirror.valueOf(Abridged.getString(nbt, "mirror")))
      );
      this.width = Abridged.getInt(nbt, "width", 5);
      this.configId = Identifier.tryParse(Abridged.getString(nbt, "config"));
      this.processorId = Identifier.tryParse(Abridged.getString(nbt, "processor"));
      if (this.templateName.equals(BEARD_BASE.toString())) {
         this.boundingBox = getBoundingBox(this.width, this.placeSettings(), this.templatePosition);
      }
   }

   protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag nbt) {
      super.addAdditionalSaveData(context, nbt);
      nbt.putString("rotation", this.placeSettings.getRotation().name());
      nbt.putString("mirror", this.placeSettings.getMirror().name());
      nbt.putInt("width", this.width);
      nbt.putString("config", this.configId.toString());
      nbt.putString("processor", this.processorId.toString());
   }

   public void postProcess(
      WorldGenLevel world,
      StructureManager structureAccessor,
      ChunkGenerator chunkGenerator,
      RandomSource random,
      BoundingBox chunkBox,
      ChunkPos chunkPos,
      BlockPos pivot
   ) {
      Optional<StructureProcessorList> processorList = Abridged.getProcessor(structureAccessor.registryAccess(), this.processorId);
      if (processorList.isPresent()) {
         for (StructureProcessor processor : processorList.get().list()) {
            this.placeSettings.addProcessor(processor);
         }
      }

      this.placeSettings.addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK);
      if (this.templateName.equals(BEARD_BASE.toString())) {
         this.boundingBox = getBoundingBox(this.width, this.placeSettings(), this.templatePosition);
      }

      super.postProcess(world, structureAccessor, chunkGenerator, random, chunkBox, chunkPos, pivot);
   }

   protected void handleDataMarker(String metadata, BlockPos pos, ServerLevelAccessor levelAccessor, RandomSource random, BoundingBox boundingBox) {
   }

   private static BoundingBox getBoundingBox(int width, StructurePlaceSettings settings, BlockPos pos) {
      ListTag list = new ListTag();
      list.add(IntTag.valueOf(8));
      list.add(IntTag.valueOf(2));
      list.add(IntTag.valueOf(width));
      CompoundTag root = new CompoundTag();
      root.put("size", list);
      StructureTemplate template = new StructureTemplate();
      template.load(BuiltInRegistries.BLOCK, root);
      return template.getBoundingBox(settings, pos);
   }

   public String getTemplateName() {
      return this.templateName;
   }
}
