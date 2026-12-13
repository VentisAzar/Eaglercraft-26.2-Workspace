package com.seibel.distanthorizons.common.wrappers.block;

import com.seibel.distanthorizons.core.dataObjects.render.textures.BlockFaceTexture;
import com.seibel.distanthorizons.core.dataObjects.render.textures.DhBlockModelQuad;
import com.seibel.distanthorizons.core.enums.EDhDirection;
import com.seibel.distanthorizons.core.wrapperInterfaces.block.IBlockStateTextureAndModelProvider;
import com.seibel.distanthorizons.core.wrapperInterfaces.block.IBlockStateWrapper;
import org.jetbrains.annotations.Nullable;

public class BlockStateTextureAndModelProvider implements IBlockStateTextureAndModelProvider {
   public static final BlockStateTextureAndModelProvider INSTANCE = new BlockStateTextureAndModelProvider();

   @Nullable
   @Override
   public BlockFaceTexture getFaceTexture(IBlockStateWrapper blockState, EDhDirection direction) {
      if (!(blockState instanceof BlockStateWrapper)) {
         throw new UnsupportedOperationException("blockState must be a [" + BlockStateWrapper.class.getSimpleName() + "]");
      } else {
         return ClientBlockStateTextureCache.getFaceTexture((BlockStateWrapper)blockState, direction);
      }
   }

   @Override
   public DhBlockModelQuad[] getModel(IBlockStateWrapper blockState) {
      if (!(blockState instanceof BlockStateWrapper)) {
         throw new UnsupportedOperationException("blockState must be a [" + BlockStateWrapper.class.getSimpleName() + "]");
      } else {
         return ClientBlockStateTextureCache.getModel((BlockStateWrapper)blockState);
      }
   }

   @Override
   public boolean isFaceTinted(IBlockStateWrapper blockState, EDhDirection direction) {
      if (!(blockState instanceof BlockStateWrapper)) {
         throw new UnsupportedOperationException("blockState must be a [" + BlockStateWrapper.class.getSimpleName() + "]");
      } else {
         return ClientBlockStateTextureCache.isFaceTinted((BlockStateWrapper)blockState, direction);
      }
   }

   @Override
   public void clear() {
      ClientBlockStateTextureCache.clearCache();
      ClientBlockStateColorCache.clearCachedTints();
   }
}
