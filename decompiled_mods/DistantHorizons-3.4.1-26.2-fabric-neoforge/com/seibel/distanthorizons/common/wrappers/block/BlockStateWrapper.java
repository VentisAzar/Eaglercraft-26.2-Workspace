package com.seibel.distanthorizons.common.wrappers.block;

import com.seibel.distanthorizons.api.enums.rendering.EDhApiBlockMaterial;
import com.seibel.distanthorizons.api.methods.events.abstractEvents.DhApiBlockStateWrapperCreatedEvent;
import com.seibel.distanthorizons.common.wrappers.McObjectConverter;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.config.types.ConfigEntry;
import com.seibel.distanthorizons.core.enums.EDhDirection;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.util.LodUtil;
import com.seibel.distanthorizons.core.wrapperInterfaces.block.IBlockStateWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.ILevelWrapper;
import com.seibel.distanthorizons.coreapi.DependencyInjection.ApiEventInjector;
import com.seibel.distanthorizons.coreapi.util.ColorUtil;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.awt.Color;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BeaconBeamBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class BlockStateWrapper implements IBlockStateWrapper {
   public static final String RESOURCE_LOCATION_SEPARATOR = ":";
   public static final String STATE_STRING_SEPARATOR = "_STATE_";
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   public static final ConcurrentHashMap<BlockState, BlockStateWrapper> WRAPPER_BY_BLOCK_STATE = new ConcurrentHashMap<>();
   public static final ConcurrentHashMap<String, BlockStateWrapper> WRAPPER_BY_RESOURCE_LOCATION = new ConcurrentHashMap<>();
   private static final HashSet<Identifier> BROKEN_RESOURCE_LOCATIONS = new HashSet<>();
   public static final String AIR_STRING = "AIR";
   public static final BlockStateWrapper AIR = new BlockStateWrapper(null, null, null);
   private static final String WATER_RESOURCE_LOCATION_STRING = "minecraft:water";
   private static BlockStateWrapper waterBlock = null;
   private static final String DIRT_RESOURCE_LOCATION_STRING = "minecraft:dirt";
   private static BlockStateWrapper dirtBlock = null;
   private static final String ICE_RESOURCE_LOCATION_STRING = "minecraft:ice";
   private static BlockStateWrapper iceBlock = null;
   private static final String SNOW_RESOURCE_LOCATION_STRING = "minecraft:snow";
   private static BlockStateWrapper snowBlock = null;
   private static ObjectOpenHashSet<IBlockStateWrapper> rendererIgnoredBlocks = null;
   private static ObjectOpenHashSet<IBlockStateWrapper> rendererIgnoredCaveBlocks = null;
   private static ObjectOpenHashSet<IBlockStateWrapper> waterSubsurfaceReplacementBlocks = null;
   private static ObjectOpenHashSet<IBlockStateWrapper> waterSurfaceReplacementBlocks = null;
   @Nullable
   public final BlockState blockState;
   private String serialString;
   private final int hashCode;
   private final int opacity;
   private byte blockMaterialId = 0;
   private final boolean isBeaconBlock;
   private final boolean isBeaconBaseBlock;
   private final boolean isIceBlock;
   private final boolean allowsBeaconBeamPassage;
   private final boolean renderTexture;
   private final boolean renderModel;
   private final boolean useBottomTextureForSides;
   private final boolean alwaysRasterizeTexture;
   private final boolean isSolid;
   private final boolean isFullBlock;
   private final boolean[] isFaceFullByFaceIndex = new boolean[6];
   private final float maxHorizontalModelOffset;
   private final float maxVerticalModelOffset;
   private final boolean isLiquid;
   private final boolean allowApiColorOverride;
   private final boolean allowApiTextureOverride;
   private final boolean allowApiModelOverride;
   private final Color beaconTintColor;
   private final Color mapColor;

   public static BlockStateWrapper fromBlockState(BlockState blockState, ILevelWrapper levelWrapper, IBlockStateWrapper guess) {
      if (guess == null) {
         return fromBlockState(blockState, levelWrapper);
      }

      BlockStateWrapper wrapperGuess = (BlockStateWrapper)guess;
      BlockState guessBlockState;
      if (isAir(wrapperGuess.blockState)) {
         guessBlockState = null;
      } else {
         guessBlockState = (BlockState)guess.getWrappedMcObject();
      }

      BlockState inputBlockState;
      if (isAir(blockState)) {
         inputBlockState = null;
      } else {
         inputBlockState = blockState;
      }

      return Objects.equals(guessBlockState, inputBlockState) ? (BlockStateWrapper)guess : fromBlockState(blockState, levelWrapper);
   }

   public static BlockStateWrapper fromBlockState(@Nullable BlockState blockState, ILevelWrapper levelWrapper) {
      if (isAir(blockState)) {
         return AIR;
      }

      BlockStateWrapper existingWrapper = WRAPPER_BY_BLOCK_STATE.get(blockState);
      if (existingWrapper != null) {
         return existingWrapper;
      }

      synchronized (WRAPPER_BY_BLOCK_STATE) {
         existingWrapper = WRAPPER_BY_BLOCK_STATE.get(blockState);
         if (existingWrapper != null) {
            return existingWrapper;
         } else {
            BlockStateWrapper apiWrapper = new BlockStateWrapper(blockState, levelWrapper, null);
            DhApiBlockStateWrapperCreatedEvent.EventParam eventParam = new DhApiBlockStateWrapperCreatedEvent.EventParam(apiWrapper);
            ApiEventInjector.INSTANCE.fireAllEvents(DhApiBlockStateWrapperCreatedEvent.class, eventParam);
            if (!eventParam.getOverridesSet()) {
               WRAPPER_BY_BLOCK_STATE.putIfAbsent(blockState, apiWrapper);
               return apiWrapper;
            } else {
               BlockStateWrapper returnWrapper = new BlockStateWrapper(blockState, levelWrapper, eventParam);
               WRAPPER_BY_BLOCK_STATE.putIfAbsent(blockState, returnWrapper);
               return returnWrapper;
            }
         }
      }
   }

   private BlockStateWrapper(
      @Nullable BlockState blockState, ILevelWrapper levelWrapper, @Nullable DhApiBlockStateWrapperCreatedEvent.EventParam overrideEventParam
   ) {
      this.blockState = blockState;
      this.serialString = serialize(blockState, levelWrapper);
      this.hashCode = Objects.hash(this.serialString);
      String lowerCaseSerial = this.serialString.toLowerCase();
      if (!this.isAir() && this.blockState != null) {
         this.isLiquid = !this.blockState.getFluidState().isEmpty();
      } else {
         this.isLiquid = false;
      }

      if (overrideEventParam != null && overrideEventParam.getBlockMaterial() != null) {
         this.blockMaterialId = overrideEventParam.getBlockMaterial().index;
      } else {
         this.blockMaterialId = calculateEDhApiBlockMaterialId(this.blockState, lowerCaseSerial, this.isLiquid).index;
      }

      if (overrideEventParam != null && overrideEventParam.getOpacity() != null) {
         this.opacity = overrideEventParam.getOpacity();
      } else {
         this.opacity = calculateOpacity(this.blockState, isAir(this.blockState), this.isLiquid);
      }

      if (overrideEventParam != null && overrideEventParam.getAllowApiColorOverride() != null) {
         this.allowApiColorOverride = overrideEventParam.getAllowApiColorOverride();
      } else {
         this.allowApiColorOverride = false;
      }

      if (overrideEventParam != null && overrideEventParam.getAllowApiTextureOverride() != null) {
         this.allowApiTextureOverride = overrideEventParam.getAllowApiTextureOverride();
      } else {
         this.allowApiTextureOverride = false;
      }

      if (overrideEventParam != null && overrideEventParam.getAllowApiModelOverride() != null) {
         this.allowApiModelOverride = overrideEventParam.getAllowApiModelOverride();
      } else {
         this.allowApiModelOverride = false;
      }

      if (blockState != null) {
         this.isBeaconBaseBlock = blockTagInCsv(blockState, "beacon_base_blocks");
      } else {
         this.isBeaconBaseBlock = false;
      }

      this.isBeaconBlock = lowerCaseSerial.contains("minecraft:beacon");
      Color beaconTintColor = null;
      if (this.blockState != null && !this.isBeaconBlock) {
         Block block = this.blockState.getBlock();
         if (block instanceof BeaconBeamBlock) {
            int colorInt = ((BeaconBeamBlock)block).getColor().getMapColor().col;
            beaconTintColor = ColorUtil.toColorObjRGB(colorInt);
         }
      }

      this.beaconTintColor = beaconTintColor;
      boolean allowsBeaconBeamPassage;
      if (this.blockState != null) {
         boolean canOcclude = getCanOcclude(this.blockState);
         boolean propagatesSkyLightDown = getPropagatesSkyLightDown(this.blockState);
         if (lowerCaseSerial.contains("minecraft:bedrock")) {
            allowsBeaconBeamPassage = true;
         } else if (lowerCaseSerial.contains("minecraft:tinted_glass")) {
            allowsBeaconBeamPassage = false;
         } else if (!propagatesSkyLightDown && canOcclude) {
            allowsBeaconBeamPassage = this.opacity != 16;
         } else {
            allowsBeaconBeamPassage = true;
         }
      } else {
         allowsBeaconBeamPassage = true;
      }

      this.allowsBeaconBeamPassage = allowsBeaconBeamPassage;
      String dontTextureNamesCsv = Config.Client.Advanced.Graphics.Texture.blocksDontRenderTextureCsv.get();
      this.renderTexture = !blockSerialInCsv(lowerCaseSerial, dontTextureNamesCsv);
      String sideBlockNamesCsv = Config.Client.Advanced.Graphics.Texture.blocksDontUseSideTextureCsv.get();
      allowsBeaconBeamPassage = blockSerialInCsv(lowerCaseSerial, sideBlockNamesCsv);
      String dontUseSideTextureTagsCsv = Config.Client.Advanced.Graphics.Texture.blockTagsDontUseSideTextureCsv.get();
      boolean hasSideIgnoreTags = blockTagInCsv(blockState, dontUseSideTextureTagsCsv);
      this.useBottomTextureForSides = hasSideIgnoreTags || allowsBeaconBeamPassage;
      String alwaysRasterNamesCsv = Config.Client.Advanced.Graphics.Texture.blocksAlwaysRasterizeTextureCsv.get();
      this.alwaysRasterizeTexture = blockSerialInCsv(lowerCaseSerial, alwaysRasterNamesCsv);
      String dontModelNamesCsv = Config.Client.Advanced.Graphics.Model.blocksDontRenderModelCsv.get();
      this.renderModel = !blockSerialInCsv(lowerCaseSerial, dontModelNamesCsv);
      if (this.blockState != null) {
         int mcColor = 0;
         int var15 = this.blockState.getMapColor(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).col;
         this.mapColor = ColorUtil.toColorObjRGB(var15);
      } else {
         this.mapColor = new Color(0, 0, 0, 0);
      }

      if (!this.isAir() && this.blockState != null) {
         this.isSolid = !this.blockState.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).isEmpty();
      } else {
         this.isSolid = false;
      }

      if (!this.isAir() && this.blockState != null) {
         this.isFullBlock = Block.isShapeFullBlock(this.blockState.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO))
            && (this.isSolid || getCanOcclude(this.blockState) || lowerCaseSerial.contains("minecraft:powder_snow"));

         for (EDhDirection direction : EDhDirection.ALL) {
            Direction mcDirection = McObjectConverter.convert(direction);
            this.isFaceFullByFaceIndex[direction.faceIndex] = Block.isFaceFull(this.blockState.getFaceOcclusionShape(mcDirection), mcDirection);
         }
      } else {
         this.isFullBlock = false;
      }

      Vec3 largestOffset = Vec3.ZERO;
      if (this.blockState != null) {
         largestOffset = this.blockState.getOffset(BlockPos.ZERO);
      }

      this.maxHorizontalModelOffset = (float)Math.abs(largestOffset.x);
      this.maxVerticalModelOffset = (float)Math.abs(largestOffset.y);
      this.isIceBlock = lowerCaseSerial.contains("minecraft:ice");
   }

   private static EDhApiBlockMaterial calculateEDhApiBlockMaterialId(@Nullable BlockState blockState, String lowercaseSerialString, boolean isLiquid) {
      if (isAir(blockState)) {
         return EDhApiBlockMaterial.AIR;
      }

      boolean isLeafBlock = blockState.is(BlockTags.LEAVES);
      if (!isLeafBlock
         && !lowercaseSerialString.contains("minecraft:bamboo_state_")
         && !lowercaseSerialString.contains("minecraft:bamboo_sapling")
         && !lowercaseSerialString.contains("cactus")
         && !lowercaseSerialString.contains("chorus_flower")
         && !lowercaseSerialString.contains("mushroom")) {
         boolean isLavaBlock = blockState.is(Blocks.LAVA);
         if (isLavaBlock) {
            return EDhApiBlockMaterial.LAVA;
         }

         boolean isWaterBlock = blockState.is(Blocks.WATER);
         if (!isLiquid && !isWaterBlock) {
            boolean isWoodSoundingBlock = blockState.getSoundType() == SoundType.WOOD;
            boolean isCherryWood = blockState.getSoundType() == SoundType.CHERRY_WOOD;
            if (!isWoodSoundingBlock && !lowercaseSerialString.contains("root") && !isCherryWood) {
               boolean isMetalSoundingBlock = blockState.getSoundType() == SoundType.METAL;
               boolean isCopperSounding = blockState.getSoundType() == SoundType.COPPER
                  || blockState.getSoundType() == SoundType.COPPER_BULB
                  || blockState.getSoundType() == SoundType.COPPER_GRATE;
               if (!isMetalSoundingBlock && !isCopperSounding) {
                  boolean isGrassBlock = lowercaseSerialString.contains("grass_block");
                  if (isGrassBlock
                     || lowercaseSerialString.contains("grass_slab")
                     || lowercaseSerialString.contains("podzol")
                     || lowercaseSerialString.contains("mycelium")) {
                     return EDhApiBlockMaterial.GRASS;
                  }

                  if (!lowercaseSerialString.contains("dirt") && !lowercaseSerialString.contains("gravel") && !lowercaseSerialString.contains("mud")) {
                     if (blockState.getSoundType() != SoundType.DEEPSLATE
                        && blockState.getSoundType() != SoundType.DEEPSLATE_BRICKS
                        && blockState.getSoundType() != SoundType.DEEPSLATE_TILES
                        && blockState.getSoundType() != SoundType.POLISHED_DEEPSLATE
                        && !lowercaseSerialString.contains("deepslate")) {
                        boolean isNetherRack = blockState.is(BlockTags.BASE_STONE_NETHER);
                        if (isNetherRack || lowercaseSerialString.contains("nylium")) {
                           return EDhApiBlockMaterial.NETHER_STONE;
                        } else if (lowercaseSerialString.contains("snow")) {
                           return EDhApiBlockMaterial.SNOW;
                        } else if (lowercaseSerialString.contains("sand")) {
                           return EDhApiBlockMaterial.SAND;
                        } else if (lowercaseSerialString.contains("terracotta")) {
                           return EDhApiBlockMaterial.TERRACOTTA;
                        } else if (lowercaseSerialString.contains("stone") || lowercaseSerialString.contains("ore")) {
                           return EDhApiBlockMaterial.STONE;
                        } else {
                           return getLightEmission(blockState) > 0 ? EDhApiBlockMaterial.ILLUMINATED : EDhApiBlockMaterial.UNKNOWN;
                        }
                     } else {
                        return EDhApiBlockMaterial.DEEPSLATE;
                     }
                  } else {
                     return EDhApiBlockMaterial.DIRT;
                  }
               } else {
                  return EDhApiBlockMaterial.METAL;
               }
            } else {
               return EDhApiBlockMaterial.WOOD;
            }
         } else {
            return EDhApiBlockMaterial.WATER;
         }
      } else {
         return EDhApiBlockMaterial.LEAVES;
      }
   }

   private static int calculateOpacity(@Nullable BlockState blockState, boolean isAir, boolean isLiquid) {
      boolean canOcclude = getCanOcclude(blockState);
      boolean propagatesSkyLightDown = getPropagatesSkyLightDown(blockState);
      int opacity;
      if (isAir) {
         opacity = 0;
      } else if (isLiquid && !canOcclude) {
         opacity = 1;
      } else if (propagatesSkyLightDown && !canOcclude) {
         opacity = 0;
      } else {
         opacity = 16;
      }

      return opacity;
   }

   private static boolean getCanOcclude(@Nullable BlockState blockState) {
      boolean canOcclude = false;
      if (blockState != null) {
         canOcclude = blockState.canOcclude();
      }

      return canOcclude;
   }

   private static boolean getPropagatesSkyLightDown(@Nullable BlockState blockState) {
      boolean propagatesSkyLightDown = true;
      if (blockState != null) {
         propagatesSkyLightDown = blockState.propagatesSkylightDown();
      }

      return propagatesSkyLightDown;
   }

   private static boolean blockTagInCsv(@Nullable BlockState blockState, String blockTagsCsv) {
      if (blockState == null) {
         return false;
      }

      Stream<TagKey<Block>> tags = blockState.tags();
      blockTagsCsv = blockTagsCsv.toLowerCase();
      List<String> sideBlockTagList = Arrays.asList(blockTagsCsv.split(","));
      return tags.anyMatch(tag -> {
         String lowerTag = tag.location().getPath().toLowerCase();

         for (int i = 0; i < sideBlockTagList.size(); i++) {
            String sideBlockTag = sideBlockTagList.get(i);
            if (lowerTag.contains(sideBlockTag)) {
               return true;
            }
         }

         return false;
      });
   }

   private static boolean blockSerialInCsv(String lowerCaseSerial, String blockNameCsv) {
      boolean blockMatches = false;
      blockNameCsv = blockNameCsv.toLowerCase();
      List<String> blockNameList = Arrays.asList(blockNameCsv.split(","));

      for (int i = 0; i < blockNameList.size(); i++) {
         String baseBlockName = blockNameList.get(i);
         if (!baseBlockName.trim().isEmpty() && lowerCaseSerial.contains(baseBlockName)) {
            blockMatches = true;
            break;
         }
      }

      return blockMatches;
   }

   public static ObjectOpenHashSet<IBlockStateWrapper> getRendererIgnoredBlocks(ILevelWrapper levelWrapper) {
      if (rendererIgnoredBlocks != null) {
         return rendererIgnoredBlocks;
      }

      ObjectOpenHashSet<String> baseIgnoredBlock = new ObjectOpenHashSet();
      baseIgnoredBlock.add("AIR");
      rendererIgnoredBlocks = getAllBlockWrappers(Config.Client.Advanced.Graphics.Culling.ignoredRenderBlockCsv, baseIgnoredBlock, levelWrapper);
      return rendererIgnoredBlocks;
   }

   public static ObjectOpenHashSet<IBlockStateWrapper> getRendererIgnoredCaveBlocks(ILevelWrapper levelWrapper) {
      if (rendererIgnoredCaveBlocks != null) {
         return rendererIgnoredCaveBlocks;
      }

      ObjectOpenHashSet<String> baseIgnoredBlock = new ObjectOpenHashSet();
      baseIgnoredBlock.add("AIR");
      rendererIgnoredCaveBlocks = getAllBlockWrappers(Config.Client.Advanced.Graphics.Culling.ignoredRenderCaveBlockCsv, baseIgnoredBlock, levelWrapper);
      return rendererIgnoredCaveBlocks;
   }

   public static ObjectOpenHashSet<IBlockStateWrapper> getWaterSurfaceReplacementBlocks(ILevelWrapper levelWrapper) {
      if (waterSurfaceReplacementBlocks != null) {
         return waterSurfaceReplacementBlocks;
      }

      ObjectOpenHashSet<String> baseIgnoredBlockResourceSet = new ObjectOpenHashSet();
      ObjectOpenHashSet<IBlockStateWrapper> replacementBlocks = getAllBlockWrappers(
         Config.Client.Advanced.Graphics.Culling.waterSurfaceBlockReplacementCsv, baseIgnoredBlockResourceSet, levelWrapper
      );
      replacementBlocks.remove(AIR);
      waterSurfaceReplacementBlocks = replacementBlocks;
      return replacementBlocks;
   }

   public static ObjectOpenHashSet<IBlockStateWrapper> getWaterSubsurfaceReplacementBlocks(ILevelWrapper levelWrapper) {
      if (waterSubsurfaceReplacementBlocks != null) {
         return waterSubsurfaceReplacementBlocks;
      }

      ObjectOpenHashSet<String> baseIgnoredBlockResourceSet = new ObjectOpenHashSet();
      ObjectOpenHashSet<IBlockStateWrapper> replacementBlocks = getAllBlockWrappers(
         Config.Client.Advanced.Graphics.Culling.waterSubSurfaceBlockReplacementCsv, baseIgnoredBlockResourceSet, levelWrapper
      );
      replacementBlocks.remove(AIR);
      waterSubsurfaceReplacementBlocks = replacementBlocks;
      return replacementBlocks;
   }

   public static BlockStateWrapper getWaterBlockStateWrapper(ILevelWrapper levelWrapper) {
      if (waterBlock != null) {
         return waterBlock;
      }

      waterBlock = deserializeOrDefault("minecraft:water", levelWrapper);
      if (waterBlock.equals(AIR)) {
         LOGGER.warn("Failed to deserialize [minecraft:water], issues may occur.");
      }

      return waterBlock;
   }

   public static BlockStateWrapper getDirtBlockStateWrapper(ILevelWrapper levelWrapper) {
      if (dirtBlock != null) {
         return dirtBlock;
      }

      dirtBlock = deserializeOrDefault("minecraft:dirt", levelWrapper);
      if (dirtBlock.equals(AIR)) {
         LOGGER.warn("Failed to deserialize [minecraft:dirt], issues may occur.");
      }

      return dirtBlock;
   }

   public static BlockStateWrapper getIceBlockStateWrapper(ILevelWrapper levelWrapper) {
      if (iceBlock != null) {
         return iceBlock;
      }

      iceBlock = deserializeOrDefault("minecraft:ice", levelWrapper);
      if (iceBlock.equals(AIR)) {
         LOGGER.warn("Failed to deserialize [minecraft:ice], issues may occur.");
      }

      return iceBlock;
   }

   public static BlockStateWrapper getSnowBlockStateWrapper(ILevelWrapper levelWrapper) {
      if (snowBlock != null) {
         return snowBlock;
      }

      snowBlock = deserializeOrDefault("minecraft:snow", levelWrapper);
      if (snowBlock.equals(AIR)) {
         LOGGER.warn("Failed to deserialize [minecraft:snow], issues may occur.");
      }

      return snowBlock;
   }

   private static ObjectOpenHashSet<IBlockStateWrapper> getAllBlockWrappers(
      ConfigEntry<String> config, ObjectOpenHashSet<String> baseResourceLocations, ILevelWrapper levelWrapper
   ) {
      ObjectOpenHashSet<String> blockStringList = new ObjectOpenHashSet();
      if (baseResourceLocations != null) {
         blockStringList.addAll(baseResourceLocations);
      }

      String ignoreBlockCsv = config.get();
      if (ignoreBlockCsv != null) {
         blockStringList.addAll(Arrays.asList(ignoreBlockCsv.split(",")));
      }

      return getAllBlockWrappers(blockStringList, levelWrapper);
   }

   private static ObjectOpenHashSet<IBlockStateWrapper> getAllBlockWrappers(ObjectOpenHashSet<String> blockResourceLocationSet, ILevelWrapper levelWrapper) {
      ObjectOpenHashSet<IBlockStateWrapper> blockStateWrappers = new ObjectOpenHashSet();
      ObjectIterator var3 = blockResourceLocationSet.iterator();

      while (var3.hasNext()) {
         String blockResourceLocation = (String)var3.next();

         try {
            if (blockResourceLocation != null) {
               String cleanedResourceLocation = blockResourceLocation.trim();
               if (cleanedResourceLocation.length() != 0) {
                  BlockStateWrapper defaultBlockStateToIgnore = deserialize(cleanedResourceLocation, levelWrapper);
                  blockStateWrappers.add(defaultBlockStateToIgnore);
                  if (defaultBlockStateToIgnore != AIR) {
                     for (BlockState blockState : defaultBlockStateToIgnore.blockState.getBlock().getStateDefinition().getPossibleStates()) {
                        BlockStateWrapper newBlockToIgnore = fromBlockState(blockState, levelWrapper);
                        blockStateWrappers.add(newBlockToIgnore);
                     }
                  } else {
                     blockStateWrappers.add(AIR);
                  }
               }
            }
         } catch (IOException e) {
            LOGGER.warn("Unable to deserialize block with the resource location: [" + blockResourceLocation + "]. Error: " + e.getMessage(), e);
         } catch (Exception e) {
            LOGGER.warn("Unexpected error deserializing block with the resource location: [" + blockResourceLocation + "]. Error: " + e.getMessage(), e);
         }
      }

      return blockStateWrappers;
   }

   public static void clearCachedIgnoreBlocks() {
      rendererIgnoredBlocks = null;
      rendererIgnoredCaveBlocks = null;
      waterSurfaceReplacementBlocks = null;
      waterSubsurfaceReplacementBlocks = null;
      waterBlock = null;
      dirtBlock = null;
      iceBlock = null;
      snowBlock = null;
   }

   @Override
   public int getOpacity() {
      return this.opacity;
   }

   @Override
   public int getLightEmission() {
      return getLightEmission(this.blockState);
   }

   public static int getLightEmission(BlockState blockState) {
      return blockState == null ? 0 : blockState.getLightEmission();
   }

   @Override
   public int getFluidAmount() {
      return this.blockState == null ? 0 : this.blockState.getFluidState().getAmount();
   }

   @Override
   public boolean isWaterlogged() {
      return this.blockState == null
         ? false
         : !this.blockState.getFluidState().isEmpty() && !(this.blockState.getBlock() instanceof LiquidBlock) && !this.blockState.is(Blocks.BUBBLE_COLUMN);
   }

   @Override
   public boolean isRotatedPillar() {
      return this.blockState == null ? false : this.blockState.getBlock() instanceof RotatedPillarBlock;
   }

   @Override
   public String getSerialString() {
      return this.serialString;
   }

   @Override
   public Object getWrappedMcObject() {
      return this.blockState;
   }

   @Override
   public boolean isAir() {
      return isAir(this.blockState);
   }

   public static boolean isAir(BlockState blockState) {
      return blockState == null ? true : blockState.isAir();
   }

   @Override
   public boolean isSolid() {
      return this.isSolid;
   }

   @Override
   public boolean isFullBlock() {
      return this.isFullBlock;
   }

   @Override
   public boolean isFaceFull(EDhDirection direction) {
      return this.isFaceFullByFaceIndex[direction.faceIndex];
   }

   @Override
   public float getMaxHorizontalModelOffset() {
      return this.maxHorizontalModelOffset;
   }

   @Override
   public float getMaxVerticalModelOffset() {
      return this.maxVerticalModelOffset;
   }

   @Override
   public boolean isLiquid() {
      return this.isLiquid;
   }

   @Override
   public boolean isBeaconBlock() {
      return this.isBeaconBlock;
   }

   @Override
   public boolean isBeaconBaseBlock() {
      return this.isBeaconBaseBlock;
   }

   @Override
   public boolean isIceBlock() {
      return this.isIceBlock;
   }

   @Override
   public boolean isBeaconTintBlock() {
      return this.beaconTintColor != null;
   }

   @Override
   public boolean allowsBeaconBeamPassage() {
      return this.allowsBeaconBeamPassage;
   }

   @Override
   public boolean allowApiColorOverride() {
      return this.allowApiColorOverride;
   }

   @Override
   public boolean allowApiTextureOverride() {
      return this.allowApiTextureOverride;
   }

   @Override
   public boolean allowApiModelOverride() {
      return this.allowApiModelOverride;
   }

   @Override
   public boolean renderTexture() {
      return this.renderTexture;
   }

   @Override
   public boolean renderModel() {
      return this.renderModel;
   }

   @Override
   public boolean useBottomTextureForSides() {
      return this.useBottomTextureForSides;
   }

   @Override
   public boolean alwaysRasterizeTexture() {
      return this.alwaysRasterizeTexture;
   }

   @Override
   public Color getMapColor() {
      return this.mapColor;
   }

   @Override
   public Color getBeaconTintColor() {
      return this.beaconTintColor;
   }

   @Override
   public byte getMaterialId() {
      return this.blockMaterialId;
   }

   private static String serialize(BlockState blockState, ILevelWrapper levelWrapper) {
      if (blockState == null) {
         return "AIR";
      } else {
         Level level = (Level)levelWrapper.getWrappedMcObject();
         RegistryAccess registryAccess = level.registryAccess();
         Identifier resourceLocation = registryAccess.lookupOrThrow(Registries.BLOCK).getKey(blockState.getBlock());
         if (resourceLocation == null) {
            LOGGER.warn("No ResourceLocation found, unable to serialize: " + blockState);
            return "AIR";
         } else {
            return resourceLocation.getNamespace() + ":" + resourceLocation.getPath() + "_STATE_" + serializeBlockStateProperties(blockState);
         }
      }
   }

   public static BlockStateWrapper deserializeOrDefault(String resourceStateString, ILevelWrapper levelWrapper) {
      try {
         return deserialize(resourceStateString, levelWrapper);
      } catch (IOException e) {
         return AIR;
      }
   }

   public static BlockStateWrapper deserialize(String resourceStateString, ILevelWrapper levelWrapper) throws IOException {
      String finalResourceStateString = resourceStateString;
      if (finalResourceStateString.equals("AIR") || finalResourceStateString.equals("")) {
         return AIR;
      }

      if (WRAPPER_BY_RESOURCE_LOCATION.containsKey(finalResourceStateString)) {
         return WRAPPER_BY_RESOURCE_LOCATION.get(finalResourceStateString);
      }

      BlockStateWrapper foundWrapper = AIR;

      try {
         String blockStatePropertiesString = null;
         int stateSeparatorIndex = resourceStateString.indexOf("_STATE_");
         if (stateSeparatorIndex != -1) {
            blockStatePropertiesString = resourceStateString.substring(stateSeparatorIndex + "_STATE_".length());
            resourceStateString = resourceStateString.substring(0, stateSeparatorIndex);
         }

         int separatorIndex = resourceStateString.indexOf(":");
         if (separatorIndex == -1) {
            throw new IOException("Unable to parse Resource Location out of string: [" + resourceStateString + "].");
         }

         Identifier resourceLocation;
         try {
            resourceLocation = Identifier.fromNamespaceAndPath(
               resourceStateString.substring(0, separatorIndex), resourceStateString.substring(separatorIndex + 1)
            );
         } catch (Exception e) {
            throw new IOException("No Resource Location found for the string: [" + resourceStateString + "] Error: [" + e.getMessage() + "].");
         }

         try {
            LodUtil.assertTrue(levelWrapper != null && levelWrapper.getWrappedMcObject() != null);
            Level level = (Level)levelWrapper.getWrappedMcObject();
            RegistryAccess registryAccess = level.registryAccess();
            Optional<Reference<Block>> optionalBlockHolder = registryAccess.lookupOrThrow(Registries.BLOCK).get(resourceLocation);
            Block block = optionalBlockHolder.isPresent() ? (Block)optionalBlockHolder.get().value() : null;
            if (block == null) {
               if (!BROKEN_RESOURCE_LOCATIONS.contains(resourceLocation)) {
                  BROKEN_RESOURCE_LOCATIONS.add(resourceLocation);
                  LOGGER.warn(
                     "Unable to find BlockState with the resourceLocation ["
                        + resourceLocation
                        + "] and properties: ["
                        + blockStatePropertiesString
                        + "]. Air will be used instead, some data may be lost."
                  );
               }

               return AIR;
            } else {
               BlockState foundState = null;
               if (blockStatePropertiesString != null) {
                  for (BlockState possibleState : block.getStateDefinition().getPossibleStates()) {
                     String possibleStatePropertiesString = serializeBlockStateProperties(possibleState);
                     if (possibleStatePropertiesString.equalsIgnoreCase(blockStatePropertiesString)) {
                        foundState = possibleState;
                        break;
                     }
                  }
               }

               if (foundState == null) {
                  if (blockStatePropertiesString != null && !BROKEN_RESOURCE_LOCATIONS.contains(resourceLocation)) {
                     BROKEN_RESOURCE_LOCATIONS.add(resourceLocation);
                     LOGGER.warn(
                        "Unable to find BlockState for Block ["
                           + resourceLocation
                           + "] with properties: ["
                           + blockStatePropertiesString
                           + "]. Using the default block state."
                     );
                  }

                  foundState = block.defaultBlockState();
               }

               return fromBlockState(foundState, levelWrapper);
            }
         } catch (Exception e) {
            throw new IOException("Failed to deserialize the string [" + finalResourceStateString + "] into a BlockStateWrapper: " + e.getMessage(), e);
         }
      } finally {
         WRAPPER_BY_RESOURCE_LOCATION.putIfAbsent(finalResourceStateString, foundWrapper);
         if (foundWrapper != AIR) {
            WRAPPER_BY_BLOCK_STATE.putIfAbsent(foundWrapper.blockState, foundWrapper);
         }
      }
   }

   private static String serializeBlockStateProperties(BlockState blockState) {
      Collection<Property<?>> blockPropertyCollection = blockState.getProperties();
      List<Property<?>> sortedBlockPropteryList = new ArrayList<>(blockPropertyCollection);
      sortedBlockPropteryList.sort((a, b) -> a.getName().compareTo(b.getName()));
      StringBuilder stringBuilder = new StringBuilder();

      for (Property<?> property : sortedBlockPropteryList) {
         String propertyName = property.getName();
         String value = "NULL";
         if (blockState.hasProperty(property)) {
            value = blockState.getValue(property).toString();
         }

         stringBuilder.append("{");
         stringBuilder.append(propertyName).append(":").append(value);
         stringBuilder.append("}");
      }

      return stringBuilder.toString();
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (obj != null && this.getClass() == obj.getClass()) {
         BlockStateWrapper that = (BlockStateWrapper)obj;
         return Objects.equals(this.getSerialString(), that.getSerialString());
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return this.hashCode;
   }

   @Override
   public String toString() {
      return this.getSerialString();
   }
}
