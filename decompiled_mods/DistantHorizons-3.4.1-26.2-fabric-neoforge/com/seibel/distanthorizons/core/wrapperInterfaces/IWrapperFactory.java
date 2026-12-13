package com.seibel.distanthorizons.core.wrapperInterfaces;

import com.seibel.distanthorizons.api.interfaces.factories.IDhApiWrapperFactory;
import com.seibel.distanthorizons.core.level.IDhLevel;
import com.seibel.distanthorizons.core.wrapperInterfaces.block.IBlockStateWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.chunk.IChunkWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IBiomeWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.ILevelWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.worldGeneration.IChunkGenerator;
import com.seibel.distanthorizons.core.wrapperInterfaces.worldGeneration.IRoughGenerator;
import com.seibel.distanthorizons.coreapi.interfaces.dependencyInjection.IBindable;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.io.IOException;
import org.jetbrains.annotations.Nullable;

public interface IWrapperFactory extends IDhApiWrapperFactory, IBindable {
   IChunkGenerator createChunkGenerator(IDhLevel var1);

   @Nullable
   IRoughGenerator createRoughGenerator(IDhLevel var1, IChunkGenerator var2);

   IBiomeWrapper deserializeBiomeWrapper(String var1, ILevelWrapper var2) throws IOException;

   IBiomeWrapper getPlainsBiomeWrapper(ILevelWrapper var1);

   default IBiomeWrapper deserializeBiomeWrapperOrGetDefault(String str, ILevelWrapper levelWrapper) {
      IBiomeWrapper biome;
      try {
         biome = this.deserializeBiomeWrapper(str, levelWrapper);
      } catch (IOException e) {
         biome = this.getPlainsBiomeWrapper(levelWrapper);
      }

      return biome;
   }

   IBlockStateWrapper deserializeBlockStateWrapper(String var1, ILevelWrapper var2) throws IOException;

   IBlockStateWrapper getAirBlockStateWrapper();

   IBlockStateWrapper getWaterBlockStateWrapper(ILevelWrapper var1);

   default IBlockStateWrapper deserializeBlockStateWrapperOrGetDefault(String str, ILevelWrapper levelWrapper) {
      IBlockStateWrapper blockState;
      try {
         blockState = this.deserializeBlockStateWrapper(str, levelWrapper);
      } catch (IOException e) {
         blockState = this.getAirBlockStateWrapper();
      }

      return blockState;
   }

   ObjectOpenHashSet<IBlockStateWrapper> getRendererIgnoredBlocks(ILevelWrapper var1);

   ObjectOpenHashSet<IBlockStateWrapper> getRendererIgnoredCaveBlocks(ILevelWrapper var1);

   ObjectOpenHashSet<IBlockStateWrapper> getWaterSubsurfaceReplacementBlocks(ILevelWrapper var1);

   ObjectOpenHashSet<IBlockStateWrapper> getWaterSurfaceReplacementBlocks(ILevelWrapper var1);

   void resetCachedIgnoredBlocksSets();

   void clearBiomeWrapperCache();

   IChunkWrapper createChunkWrapper(Object[] var1) throws ClassCastException;
}
