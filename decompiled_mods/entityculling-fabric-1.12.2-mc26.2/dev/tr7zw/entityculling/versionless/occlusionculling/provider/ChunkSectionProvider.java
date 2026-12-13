package dev.tr7zw.entityculling.versionless.occlusionculling.provider;

public interface ChunkSectionProvider {
   void ec$setProviderData(Object var1);

   <T> T ec$getProviderData(Class<T> var1);

   boolean ec$isDirty();

   void ec$setDirty(boolean var1);
}
