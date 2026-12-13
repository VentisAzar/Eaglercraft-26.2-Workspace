package com.seibel.distanthorizons.coreapi.DependencyInjection;

import com.seibel.distanthorizons.api.interfaces.override.worldGenerator.IDhApiWorldGenerator;
import com.seibel.distanthorizons.api.interfaces.world.IDhApiLevelWrapper;
import com.seibel.distanthorizons.coreapi.util.StringUtil;
import java.util.concurrent.ConcurrentHashMap;

public class WorldGeneratorInjector {
   public static final WorldGeneratorInjector INSTANCE = new WorldGeneratorInjector();
   private final ConcurrentHashMap<IDhApiLevelWrapper, OverrideInjector> worldGeneratorByLevelWrapper = new ConcurrentHashMap<>();
   private final String corePackagePath;

   public WorldGeneratorInjector() {
      String thisPackageName = this.getClass().getPackage().getName();
      int secondPackageEndingIndex = StringUtil.nthIndexOf(thisPackageName, ".", 3);
      this.corePackagePath = thisPackageName.substring(0, secondPackageEndingIndex);
   }

   public WorldGeneratorInjector(String newCorePackagePath) {
      this.corePackagePath = newCorePackagePath;
   }

   public void bind(IDhApiLevelWrapper levelForWorldGenerator, IDhApiWorldGenerator worldGeneratorImplementation) throws NullPointerException, IllegalArgumentException {
      if (levelForWorldGenerator == null) {
         throw new NullPointerException("A [" + IDhApiLevelWrapper.class.getSimpleName() + "] is required when binding a world generator.");
      }

      if (worldGeneratorImplementation == null) {
         throw new NullPointerException("No [" + IDhApiWorldGenerator.class.getSimpleName() + "] given.");
      }

      this.worldGeneratorByLevelWrapper
         .computeIfAbsent(levelForWorldGenerator, level -> new OverrideInjector(this.corePackagePath))
         .bind(IDhApiWorldGenerator.class, worldGeneratorImplementation);
   }

   public void unbind(IDhApiLevelWrapper levelForWorldGenerator) {
      if (levelForWorldGenerator != null) {
         this.worldGeneratorByLevelWrapper.remove(levelForWorldGenerator);
      }
   }

   public void clear() {
      this.worldGeneratorByLevelWrapper.clear();
   }

   public IDhApiWorldGenerator get(IDhApiLevelWrapper levelForWorldGenerator) throws ClassCastException {
      OverrideInjector injector = this.worldGeneratorByLevelWrapper.get(levelForWorldGenerator);
      return injector == null ? null : injector.get(IDhApiWorldGenerator.class);
   }

   public int boundLevelCount() {
      return this.worldGeneratorByLevelWrapper.size();
   }
}
