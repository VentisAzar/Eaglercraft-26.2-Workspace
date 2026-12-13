package com.seibel.distanthorizons.core.wrapperInterfaces.block;

import com.seibel.distanthorizons.core.dataObjects.render.textures.BlockFaceTexture;
import com.seibel.distanthorizons.core.dataObjects.render.textures.DhBlockModelQuad;
import com.seibel.distanthorizons.core.enums.EDhDirection;
import com.seibel.distanthorizons.coreapi.interfaces.dependencyInjection.IBindable;
import org.jetbrains.annotations.Nullable;

public interface IBlockStateTextureAndModelProvider extends IBindable {
   @Nullable
   BlockFaceTexture getFaceTexture(IBlockStateWrapper var1, EDhDirection var2);

   DhBlockModelQuad[] getModel(IBlockStateWrapper var1);

   boolean isFaceTinted(IBlockStateWrapper var1, EDhDirection var2);

   void clear();
}
