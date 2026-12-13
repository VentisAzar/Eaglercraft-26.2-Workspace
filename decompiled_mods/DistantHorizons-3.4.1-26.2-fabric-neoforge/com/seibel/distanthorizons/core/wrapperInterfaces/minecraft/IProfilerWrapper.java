package com.seibel.distanthorizons.core.wrapperInterfaces.minecraft;

import com.seibel.distanthorizons.coreapi.interfaces.dependencyInjection.IBindable;

public interface IProfilerWrapper extends IBindable {
   IProfilerWrapper.IProfileBlock push(String var1);

   void popPush(String var1);

   interface IProfileBlock extends AutoCloseable {
      @Override
      void close();
   }
}
