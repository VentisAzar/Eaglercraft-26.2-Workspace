package com.seibel.distanthorizons.neoforge.wrappers.modAccessor;

import com.seibel.distanthorizons.core.wrapperInterfaces.modAccessor.AbstractChunkyAccessor;
import org.popcraft.chunky.ChunkyProvider;

public class ChunkyAccessor extends AbstractChunkyAccessor {
   @Override
   public String getModName() {
      return "chunky";
   }

   @Override
   protected void bindOnGenerationProgressEvent() throws IllegalStateException, NoSuchMethodError {
      ChunkyProvider.get().getApi().onGenerationProgress(event -> this.onGenEvent());
   }

   @Override
   protected Object getOrThrowChunkyApiObject() throws IllegalStateException, NoSuchMethodError {
      return ChunkyProvider.get();
   }
}
