package com.seibel.distanthorizons.core.wrapperInterfaces.modAccessor;

import com.seibel.distanthorizons.coreapi.interfaces.dependencyInjection.IBindable;
import java.io.File;

public interface IModChecker extends IBindable {
   default boolean isModLoaded(String[] modIdArray) {
      for (int i = 0; i < modIdArray.length; i++) {
         String modId = modIdArray[i];
         boolean loaded = this.isModLoaded(modId);
         if (loaded) {
            return true;
         }
      }

      return false;
   }

   boolean isModLoaded(String var1);

   File modLocation(String var1);
}
