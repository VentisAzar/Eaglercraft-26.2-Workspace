package com.seibel.distanthorizons.core.wrapperInterfaces.worldGeneration;

import com.seibel.distanthorizons.api.enums.worldGeneration.EDhApiDistantGeneratorMode;
import com.seibel.distanthorizons.api.objects.data.IDhApiFullDataSource;
import java.util.function.Consumer;

public interface IRoughGenerator extends AutoCloseable {
   void generateSurface(
      int var1, int var2, int var3, int var4, byte var5, IDhApiFullDataSource var6, EDhApiDistantGeneratorMode var7, Consumer<IDhApiFullDataSource> var8
   );

   @Override
   void close();
}
