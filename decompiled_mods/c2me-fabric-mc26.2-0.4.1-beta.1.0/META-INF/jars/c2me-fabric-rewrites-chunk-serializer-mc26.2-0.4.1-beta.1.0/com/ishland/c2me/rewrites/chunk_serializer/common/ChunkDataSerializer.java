package com.ishland.c2me.rewrites.chunk_serializer.common;

import com.ishland.c2me.base.mixin.access.IBelowZeroRetrogen;
import com.ishland.c2me.base.mixin.access.IStructurePiece;
import com.ishland.c2me.base.mixin.access.IStructureStart;
import it.unimi.dsi.fastutil.longs.LongCollection;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.shorts.ShortList;
import it.unimi.dsi.fastutil.shorts.ShortListIterator;
import java.util.BitSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.stream.LongStream;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.PalettedContainerRO;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.chunk.ChunkAccess.PackedTicks;
import net.minecraft.world.level.chunk.PalettedContainerRO.PackedData;
import net.minecraft.world.level.chunk.status.ChunkType;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import net.minecraft.world.level.chunk.storage.SerializableChunkData.ChunkReadException;
import net.minecraft.world.level.chunk.storage.SerializableChunkData.SectionData;
import net.minecraft.world.level.levelgen.BelowZeroRetrogen;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.blending.BlendingData.Packed;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.ticks.SavedTick;
import net.minecraft.world.ticks.ScheduledTick;
import net.minecraft.world.ticks.TickPriority;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Contract;

public final class ChunkDataSerializer {
   private static final Logger LOGGER = LogManager.getLogger();
   private static final byte[] STRING_DATA_VERSION = NbtWriter.getAsciiStringBytes("DataVersion");
   private static final byte[] STRING_X_POS = NbtWriter.getAsciiStringBytes("xPos");
   private static final byte[] STRING_Y_POS = NbtWriter.getAsciiStringBytes("yPos");
   private static final byte[] STRING_Z_POS = NbtWriter.getAsciiStringBytes("zPos");
   private static final byte[] STRING_LAST_UPDATE = NbtWriter.getAsciiStringBytes("LastUpdate");
   private static final byte[] STRING_INHABITED_TIME = NbtWriter.getAsciiStringBytes("InhabitedTime");
   private static final byte[] STRING_STATUS = NbtWriter.getAsciiStringBytes("Status");
   private static final byte[] STRING_BLENDING_DATA = NbtWriter.getAsciiStringBytes("blending_data");
   private static final byte[] STRING_BELOW_ZERO_RETROGEN = NbtWriter.getAsciiStringBytes("below_zero_retrogen");
   private static final byte[] STRING_UPGRADE_DATA = NbtWriter.getAsciiStringBytes("UpgradeData");
   private static final byte[] STRING_IS_LIGHT_ON = NbtWriter.getAsciiStringBytes("isLightOn");
   private static final byte[] STRING_BLOCK_ENTITIES = NbtWriter.getAsciiStringBytes("block_entities");
   private static final byte[] STRING_PALETTE = NbtWriter.getAsciiStringBytes("palette");
   private static final byte[] STRING_DATA = NbtWriter.getAsciiStringBytes("data");
   private static final byte[] STRING_SECTIONS = NbtWriter.getAsciiStringBytes("sections");
   private static final byte[] STRING_BLOCK_STATES = NbtWriter.getAsciiStringBytes("block_states");
   private static final byte[] STRING_BIOMES = NbtWriter.getAsciiStringBytes("biomes");
   private static final byte[] STRING_BLOCK_LIGHT = NbtWriter.getAsciiStringBytes("BlockLight");
   private static final byte[] STRING_SKY_LIGHT = NbtWriter.getAsciiStringBytes("SkyLight");
   private static final byte[] STRING_OLD_NOISE = NbtWriter.getAsciiStringBytes("old_noise");
   private static final byte[] STRING_HEIGHTS = NbtWriter.getAsciiStringBytes("heights");
   private static final byte[] STRING_MIN_SECTION = NbtWriter.getAsciiStringBytes("min_section");
   private static final byte[] STRING_MAX_SECTION = NbtWriter.getAsciiStringBytes("max_section");
   private static final byte[] STRING_TARGET_STATUS = NbtWriter.getAsciiStringBytes("target_status");
   private static final byte[] STRING_MISSING_BEDROCK = NbtWriter.getAsciiStringBytes("missing_bedrock");
   private static final byte[] STRING_INDICES = NbtWriter.getAsciiStringBytes("Indices");
   private static final byte[] STRING_SIDES = NbtWriter.getAsciiStringBytes("Sides");
   private static final byte[] STRING_ENTITIES = NbtWriter.getAsciiStringBytes("entities");
   private static final byte[] STRING_LIGHTS = NbtWriter.getAsciiStringBytes("Lights");
   private static final byte[] STRING_CARVING_MASK = NbtWriter.getAsciiStringBytes("carving_mask");
   private static final byte[] STRING_HEIGHTMAPS = NbtWriter.getAsciiStringBytes("Heightmaps");
   private static final byte[] STRING_POST_PROCESSING = NbtWriter.getAsciiStringBytes("PostProcessing");
   private static final byte[] STRING_BLOCK_TICKS = NbtWriter.getAsciiStringBytes("block_ticks");
   private static final byte[] STRING_FLUID_TICKS = NbtWriter.getAsciiStringBytes("fluid_ticks");
   private static final byte[] STRING_STRUCTURES = NbtWriter.getAsciiStringBytes("structures");
   private static final byte[] STRING_STARTS = NbtWriter.getAsciiStringBytes("starts");
   private static final byte[] STRING_BIG_REFERENCES = NbtWriter.getAsciiStringBytes("References");
   private static final byte[] STRING_ID = NbtWriter.getAsciiStringBytes("id");
   private static final byte[] STRING_CHUNK_X = NbtWriter.getAsciiStringBytes("ChunkX");
   private static final byte[] STRING_CHUNK_Z = NbtWriter.getAsciiStringBytes("ChunkZ");
   private static final byte[] STRING_SMALL_REFERENCES = NbtWriter.getAsciiStringBytes("references");
   private static final byte[] STRING_CHILDREN = NbtWriter.getAsciiStringBytes("Children");
   private static final byte[] STRING_INVALID = NbtWriter.getAsciiStringBytes("INVALID");
   private static final byte[] STRING_BB = NbtWriter.getAsciiStringBytes("BB");
   private static final byte[] STRING_O = NbtWriter.getAsciiStringBytes("O");
   private static final byte[] STRING_GD = NbtWriter.getAsciiStringBytes("GD");
   private static final byte[] STRING_NAME = NbtWriter.getAsciiStringBytes("Name");
   private static final byte[] STRING_PROPERTIES = NbtWriter.getAsciiStringBytes("Properties");
   private static final byte[] STRING_CHAR_BIG_Y = NbtWriter.getAsciiStringBytes("Y");
   private static final byte[] STRING_CHAR_SMALL_I = NbtWriter.getAsciiStringBytes("i");
   private static final byte[] STRING_CHAR_SMALL_P = NbtWriter.getAsciiStringBytes("p");
   private static final byte[] STRING_CHAR_SMALL_T = NbtWriter.getAsciiStringBytes("t");
   private static final byte[] STRING_CHAR_SMALL_X = NbtWriter.getAsciiStringBytes("x");
   private static final byte[] STRING_CHAR_SMALL_Y = NbtWriter.getAsciiStringBytes("y");
   private static final byte[] STRING_CHAR_SMALL_Z = NbtWriter.getAsciiStringBytes("z");
   private static final byte[] STRING_C2ME = NbtWriter.getAsciiStringBytes("C2ME");
   private static final byte[] STRING_KROPPEB = NbtWriter.getAsciiStringBytes("Kroppeb was here :); Version: 0.3.0");
   private static final byte[] STRING_C2ME_MARK_A = NbtWriter.getAsciiStringBytes("C2ME::MarkA");
   private static final byte[] STRING_MARKER_FLUID_PROTO = NbtWriter.getAsciiStringBytes("fluid:proto");
   private static final byte[] STRING_MARKER_FLUID_FULL = NbtWriter.getAsciiStringBytes("fluid:full");
   private static final byte[] STRING_MARKER_FLUID_FALLBACK = NbtWriter.getAsciiStringBytes("fluid:fallback");

   public static void write(SerializableChunkData serializable, NbtWriter writer) {
      ChunkPos chunkPos = serializable.chunkPos();
      writer.putString(STRING_C2ME, STRING_KROPPEB);
      writer.putInt(STRING_DATA_VERSION, SharedConstants.getCurrentVersion().dataVersion().version());
      writer.putInt(STRING_X_POS, chunkPos.x());
      writer.putInt(STRING_Y_POS, serializable.minSectionY());
      writer.putInt(STRING_Z_POS, chunkPos.z());
      writer.putLong(STRING_LAST_UPDATE, serializable.lastUpdateTime());
      writer.putLong(STRING_INHABITED_TIME, serializable.inhabitedTime());
      writer.putString(STRING_STATUS, ((ChunkStatusAccessor)serializable.chunkStatus()).getIdBytes());
      Packed blendingData = serializable.blendingData();
      if (blendingData != null) {
         writer.startCompound(STRING_BLENDING_DATA);
         writeBlendingData(writer, blendingData);
         writer.finishCompound();
      }

      BelowZeroRetrogen belowZeroRetrogen = serializable.belowZeroRetrogen();
      if (belowZeroRetrogen != null) {
         writer.startCompound(STRING_BELOW_ZERO_RETROGEN);
         writeBelowZeroRetrogen(writer, (IBelowZeroRetrogen)belowZeroRetrogen);
         writer.finishCompound();
      }

      UpgradeData upgradeData = serializable.upgradeData();
      if (!upgradeData.isEmpty()) {
         writer.putElement(STRING_UPGRADE_DATA, upgradeData.write());
      }

      List<SectionData> sectionData = serializable.sectionData();
      PalettedContainerFactory containerFactory = serializable.containerFactory();
      checkLightFlag(serializable.lightCorrect(), writer);
      writeSectionData(writer, chunkPos, sectionData, containerFactory);
      writer.startFixedList(STRING_BLOCK_ENTITIES, serializable.blockEntities().size(), (byte)10);

      for (CompoundTag blockEntity : serializable.blockEntities()) {
         writer.putElementEntry(blockEntity);
      }

      if (serializable.chunkStatus().getChunkType() == ChunkType.PROTOCHUNK) {
         List<CompoundTag> entities = serializable.entities();
         writer.startFixedList(STRING_ENTITIES, entities.size(), (byte)10);

         for (CompoundTag entity : entities) {
            writer.putElementEntry(entity);
         }

         if (serializable.carvingMask() != null) {
            writer.putLongArray(STRING_CARVING_MASK, serializable.carvingMask());
         }
      }

      serializeTicks(writer, serializable.packedTicks());
      ShortList[] postProcessingLists = serializable.postProcessingSections();
      putShortListArray(postProcessingLists, writer, STRING_POST_PROCESSING);
      writer.startCompound(STRING_HEIGHTMAPS);

      for (Entry<Types, long[]> entry : serializable.heightmaps().entrySet()) {
         writer.putLongArray(((HeightMapTypeAccessor)entry.getKey()).getNameBytes(), entry.getValue());
      }

      writer.finishCompound();
      writer.getVisitor().visit(STRING_STRUCTURES, serializable.structureData());
   }

   private static void checkLightFlag(boolean lightCorrect, NbtWriter writer) {
      if (lightCorrect) {
         writer.putBoolean(STRING_IS_LIGHT_ON, true);
      }
   }

   private static void putShortListArray(ShortList[] data, NbtWriter writer, byte[] name) {
      writer.startFixedList(name, data.length, (byte)9);

      for (ShortList shortList : data) {
         if (shortList != null) {
            writer.startFixedListEntry(shortList.size(), (byte)2);
            ShortListIterator iter = shortList.iterator();

            while (iter.hasNext()) {
               writer.putShortEntry(iter.nextShort());
            }
         } else {
            writer.startFixedListEntry(0, (byte)2);
         }
      }
   }

   private static void writeSectionData(NbtWriter writer, ChunkPos chunkPos, List<SectionData> sectionData, PalettedContainerFactory containerFactory) {
      writeSectionDataVanilla(writer, chunkPos, sectionData, containerFactory);
   }

   private static void writeSectionDataVanilla(NbtWriter writer, ChunkPos chunkPos, List<SectionData> sectionData, PalettedContainerFactory containerFactory) {
      long sectionsStart = writer.startList(STRING_SECTIONS, (byte)10);
      int sectionCount = 0;
      int __i = 0;

      for (int sectionDataSize = sectionData.size(); __i < sectionDataSize; __i++) {
         SectionData sectionDatum = sectionData.get(__i);
         boolean hasInner = false;
         if (sectionDatum.chunkSection() != null) {
            if (!hasInner) {
               hasInner = true;
               writer.compoundEntryStart();
            }

            writeBlockStates(writer, sectionDatum.chunkSection().getStates(), containerFactory);
            writeBiomes(writer, sectionDatum.chunkSection().getBiomes(), containerFactory);
         }

         if (sectionDatum.blockLight() != null) {
            if (!hasInner) {
               hasInner = true;
               writer.compoundEntryStart();
            }

            writer.putByteArray(STRING_BLOCK_LIGHT, sectionDatum.blockLight().getData());
         }

         if (sectionDatum.skyLight() != null) {
            if (!hasInner) {
               hasInner = true;
               writer.compoundEntryStart();
            }

            writer.putByteArray(STRING_SKY_LIGHT, sectionDatum.skyLight().getData());
         }

         if (hasInner) {
            writer.putByte(STRING_CHAR_BIG_Y, (byte)sectionDatum.y());
            writer.finishCompound();
            sectionCount++;
         }
      }

      writer.finishList(sectionsStart, sectionCount);
   }

   private static void writeBlockStates(NbtWriter writer, PalettedContainer<BlockState> blockStateContainer, PalettedContainerFactory containerFactory) {
      writer.startCompound(STRING_BLOCK_STATES);
      PackedData<BlockState> data = blockStateContainer.pack(containerFactory.blockStatesStrategy());
      List<BlockState> paletteEntries = data.paletteEntries();
      writer.startFixedList(STRING_PALETTE, paletteEntries.size(), (byte)10);

      for (BlockState paletteEntry : paletteEntries) {
         writer.compoundEntryStart();
         writer.putRegistry(STRING_NAME, BuiltInRegistries.BLOCK, paletteEntry.getBlock());
         if (!paletteEntry.isSingletonState()) {
            writer.putElement(
               STRING_PROPERTIES,
               (Tag)paletteEntry.getBlock()
                  .getStateDefinition()
                  .propertiesCodec()
                  .codec()
                  .encodeStart(NbtOps.INSTANCE, paletteEntry)
                  .getOrThrow(ChunkReadException::new)
            );
         }

         writer.finishCompound();
      }

      Optional<LongStream> storage = data.storage();
      if (storage.isPresent()) {
         writer.putLongArray(STRING_DATA, storage.get().toArray());
      }

      writer.finishCompound();
   }

   private static void writeBiomes(NbtWriter writer, PalettedContainerRO<Holder<Biome>> biomeContainer, PalettedContainerFactory containerFactory) {
      writer.startCompound(STRING_BIOMES);
      PackedData<Holder<Biome>> data = biomeContainer.pack(containerFactory.biomeStrategy());
      List<Holder<Biome>> paletteEntries = data.paletteEntries();
      writer.startFixedList(STRING_PALETTE, paletteEntries.size(), (byte)8);

      for (Holder<Biome> paletteEntry : paletteEntries) {
         writer.putRegistryEntry(paletteEntry);
      }

      Optional<LongStream> storage = data.storage();
      if (storage.isPresent()) {
         writer.putLongArray(STRING_DATA, storage.get());
      }

      writer.finishCompound();
   }

   private static void writeBlendingData(NbtWriter writer, Packed blendingData) {
      writer.putInt(STRING_MIN_SECTION, blendingData.minSection());
      writer.putInt(STRING_MAX_SECTION, blendingData.maxSection());
      double[] heights = (double[])blendingData.heights().orElse(null);
      if (heights != null) {
         writer.putDoubles(STRING_HEIGHTS, heights);
      }
   }

   private static void writeBelowZeroRetrogen(NbtWriter writer, IBelowZeroRetrogen belowZeroRetrogen) {
      writer.putRegistry(STRING_TARGET_STATUS, BuiltInRegistries.CHUNK_STATUS, belowZeroRetrogen.invokeGetTargetStatus());
      BitSet missingBedrock = belowZeroRetrogen.getMissingBedrock();
      if (!missingBedrock.isEmpty()) {
         writer.putLongArray(STRING_MISSING_BEDROCK, missingBedrock.toLongArray());
      }
   }

   @Deprecated
   public static ListTag toNbt(ShortList[] lists) {
      ListTag nbtList = new ListTag();

      for (ShortList shortList : lists) {
         ListTag nbtList2 = new ListTag();
         if (shortList != null) {
            ShortListIterator iter = shortList.iterator();

            while (iter.hasNext()) {
               nbtList2.add(ShortTag.valueOf(iter.nextShort()));
            }
         }

         nbtList.add(nbtList2);
      }

      return nbtList;
   }

   private static void serializeTicks(NbtWriter writer, PackedTicks tickSchedulers) {
      writeTicks(writer, tickSchedulers.blocks(), BuiltInRegistries.BLOCK, STRING_BLOCK_TICKS);
      writeTicks(writer, tickSchedulers.fluids(), BuiltInRegistries.FLUID, STRING_FLUID_TICKS);
   }

   private static <T> void writeTicks(NbtWriter writer, List<SavedTick<T>> scheduledTicks, DefaultedRegistry<T> reg, byte[] key) {
      writer.startFixedList(key, scheduledTicks.size(), (byte)10);

      for (SavedTick<T> scheduledTick : scheduledTicks) {
         writeTick(writer, scheduledTick, reg);
      }
   }

   private static <T> void writeOrderedTick(NbtWriter writer, ScheduledTick<T> orderedTick, long time, Registry<T> reg) {
      writer.compoundEntryStart();
      writer.putRegistry(STRING_CHAR_SMALL_I, reg, orderedTick.type());
      writeGenericTickData(writer, orderedTick.pos(), (int)(orderedTick.triggerTick() - time), orderedTick.priority());
      writer.finishCompound();
   }

   private static <T> void writeTick(NbtWriter writer, SavedTick<T> scheduledTick, Registry<T> reg) {
      writer.compoundEntryStart();
      writer.putRegistry(STRING_CHAR_SMALL_I, reg, scheduledTick.type());
      writeGenericTickData(writer, scheduledTick);
      writer.finishCompound();
   }

   private static void writeGenericTickData(NbtWriter writer, SavedTick<?> scheduledTick) {
      writeGenericTickData(writer, scheduledTick.pos(), scheduledTick.delay(), scheduledTick.priority());
   }

   private static void writeGenericTickData(NbtWriter writer, BlockPos pos, int delay, TickPriority priority) {
      writer.putInt(STRING_CHAR_SMALL_X, pos.getX());
      writer.putInt(STRING_CHAR_SMALL_Y, pos.getY());
      writer.putInt(STRING_CHAR_SMALL_Z, pos.getZ());
      writer.putInt(STRING_CHAR_SMALL_T, delay);
      writer.putInt(STRING_CHAR_SMALL_P, priority.getValue());
   }

   private static void writeStructures(
      NbtWriter writer, StructurePieceSerializationContext context, ChunkPos pos, Map<Structure, StructureStart> starts, Map<Structure, LongSet> references
   ) {
      writer.startCompound(STRING_STRUCTURES);
      writer.startCompound(STRING_STARTS);
      Registry<Structure> configuredStructureFeatureRegistry = context.registryAccess().lookupOrThrow(Registries.STRUCTURE);

      for (Entry<Structure, StructureStart> entry : starts.entrySet()) {
         writer.startCompound(NbtWriter.getNameBytesFromRegistry(configuredStructureFeatureRegistry, entry.getKey()));
         IStructureStart value = cast(entry.getValue());
         writeStructureStart(writer, value, context, pos);
         writer.finishCompound();
      }

      writer.finishCompound();
      writer.startCompound(STRING_BIG_REFERENCES);

      for (Entry<Structure, LongSet> entry : references.entrySet()) {
         if (!entry.getValue().isEmpty()) {
            writer.putLongArray(NbtWriter.getNameBytesFromRegistry(configuredStructureFeatureRegistry, entry.getKey()), (LongCollection)entry.getValue());
         }
      }

      writer.finishCompound();
      writer.finishCompound();
   }

   private static void writeStructureStart(NbtWriter writer, IStructureStart structureStart, StructurePieceSerializationContext context, ChunkPos pos) {
      PiecesContainer children = structureStart.getChildren();
      if (children.isEmpty()) {
         writer.putString(STRING_ID, STRING_INVALID);
      } else {
         writer.putRegistry(STRING_ID, context.registryAccess().lookupOrThrow(Registries.STRUCTURE), structureStart.getStructure());
         writer.putInt(STRING_CHUNK_X, pos.x());
         writer.putInt(STRING_CHUNK_Z, pos.z());
         writer.putInt(STRING_SMALL_REFERENCES, structureStart.getReferences());
         writer.startFixedList(STRING_CHILDREN, children.pieces().size(), (byte)10);

         for (StructurePiece piece : children.pieces()) {
            writer.putElementEntry(piece.createTag(context));
         }
      }
   }

   private static void writeStructurePiece(NbtWriter writer, IStructurePiece structurePiece, StructurePieceSerializationContext context) {
      writer.compoundEntryStart();
      writer.putRegistry(STRING_ID, BuiltInRegistries.STRUCTURE_PIECE, structurePiece.getType());
      Optional<Tag> optional = BoundingBox.CODEC.encodeStart(NbtOps.INSTANCE, structurePiece.getBoundingBox()).resultOrPartial(LOGGER::error);
      if (optional.isPresent()) {
         writer.putElement(STRING_BB, optional.get());
      }

      Direction direction = structurePiece.getFacing();
      writer.putInt(STRING_O, direction == null ? -1 : direction.get2DDataValue());
      writer.putInt(STRING_GD, structurePiece.getChainLength());
      writer.finishCompound();
   }

   @Contract("null -> null; !null -> !null")
   private static <T> T cast(Object entry) {
      return (T)entry;
   }
}
