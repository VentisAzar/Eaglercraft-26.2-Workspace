package com.seibel.distanthorizons.api.interfaces.factories;

import com.seibel.distanthorizons.api.interfaces.block.IDhApiBiomeWrapper;
import com.seibel.distanthorizons.api.interfaces.block.IDhApiBlockStateWrapper;
import com.seibel.distanthorizons.api.interfaces.world.IDhApiLevelWrapper;
import java.io.IOException;

public interface IDhApiWrapperFactory {
   IDhApiBiomeWrapper getBiomeWrapper(Object[] var1, IDhApiLevelWrapper var2) throws ClassCastException;

   IDhApiBlockStateWrapper getBlockStateWrapper(Object[] var1, IDhApiLevelWrapper var2) throws ClassCastException;

   IDhApiBlockStateWrapper getAirBlockStateWrapper();

   IDhApiBiomeWrapper getBiomeWrapper(String var1, IDhApiLevelWrapper var2) throws IOException, ClassCastException;

   IDhApiBlockStateWrapper getDefaultBlockStateWrapper(String var1, IDhApiLevelWrapper var2) throws IOException, ClassCastException;
}
