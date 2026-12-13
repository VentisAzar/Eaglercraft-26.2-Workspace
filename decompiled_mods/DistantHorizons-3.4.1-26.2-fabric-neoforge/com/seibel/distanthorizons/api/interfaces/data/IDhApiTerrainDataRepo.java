package com.seibel.distanthorizons.api.interfaces.data;

import com.seibel.distanthorizons.api.interfaces.world.IDhApiLevelWrapper;
import com.seibel.distanthorizons.api.objects.DhApiResult;
import com.seibel.distanthorizons.api.objects.data.DhApiRaycastResult;
import com.seibel.distanthorizons.api.objects.data.DhApiTerrainDataPoint;

public interface IDhApiTerrainDataRepo {
   DhApiResult<DhApiTerrainDataPoint> getSingleDataPointAtBlockPos(IDhApiLevelWrapper var1, int var2, int var3, int var4, IDhApiTerrainDataCache var5);

   DhApiResult<DhApiTerrainDataPoint[]> getColumnDataAtBlockPos(IDhApiLevelWrapper var1, int var2, int var3, IDhApiTerrainDataCache var4);

   DhApiResult<DhApiTerrainDataPoint[][][]> getAllTerrainDataAtChunkPos(IDhApiLevelWrapper var1, int var2, int var3, IDhApiTerrainDataCache var4);

   DhApiResult<DhApiTerrainDataPoint[][][]> getAllTerrainDataAtRegionPos(IDhApiLevelWrapper var1, int var2, int var3, IDhApiTerrainDataCache var4);

   DhApiResult<DhApiTerrainDataPoint[][][]> getAllTerrainDataAtDetailLevelAndPos(
      IDhApiLevelWrapper var1, byte var2, int var3, int var4, IDhApiTerrainDataCache var5
   );

   DhApiResult<DhApiRaycastResult> raycast(
      IDhApiLevelWrapper var1, double var2, double var4, double var6, float var8, float var9, float var10, int var11, IDhApiTerrainDataCache var12
   );

   DhApiResult<Void> overwriteChunkDataAsync(IDhApiLevelWrapper var1, Object[] var2) throws ClassCastException;

   IDhApiTerrainDataCache createSoftCache();
}
