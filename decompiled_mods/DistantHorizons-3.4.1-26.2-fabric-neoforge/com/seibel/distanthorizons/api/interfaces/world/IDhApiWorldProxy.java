package com.seibel.distanthorizons.api.interfaces.world;

public interface IDhApiWorldProxy {
   boolean worldLoaded();

   void setReadOnly(boolean var1) throws IllegalStateException;

   boolean getReadOnly() throws IllegalStateException;

   IDhApiLevelWrapper getSinglePlayerLevel() throws IllegalStateException;

   Iterable<IDhApiLevelWrapper> getAllLoadedLevelWrappers() throws IllegalStateException;

   Iterable<IDhApiLevelWrapper> getAllLoadedLevelsForDimensionType(IDhApiDimensionTypeWrapper var1) throws IllegalStateException;

   Iterable<IDhApiLevelWrapper> getAllLoadedLevelsWithDimensionNameLike(String var1) throws IllegalStateException;
}
