package com.seibel.distanthorizons.api.objects.data;

import com.seibel.distanthorizons.api.enums.worldGeneration.EDhApiWorldGenerationStep;
import java.util.List;

public interface IDhApiFullDataSource {
   int getWidthInDataColumns();

   @Deprecated
   default List<DhApiTerrainDataPoint> setApiDataPointColumn(int relX, int relZ, List<DhApiTerrainDataPoint> columnDataPoints) throws IndexOutOfBoundsException, IllegalArgumentException {
      return this.setApiDataPointColumn(relX, relZ, EDhApiWorldGenerationStep.SURFACE, columnDataPoints);
   }

   List<DhApiTerrainDataPoint> setApiDataPointColumn(int var1, int var2, EDhApiWorldGenerationStep var3, List<DhApiTerrainDataPoint> var4) throws IndexOutOfBoundsException, IllegalArgumentException;

   List<DhApiTerrainDataPoint> getApiDataPointColumn(int var1, int var2) throws IndexOutOfBoundsException;
}
