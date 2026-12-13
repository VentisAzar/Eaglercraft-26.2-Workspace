package com.finndog.moogs_structures.config;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.ServiceLoader;

public interface PlatformConfig {
   PlatformConfig INSTANCE = ServiceLoader.load(PlatformConfig.class)
      .findFirst()
      .orElseThrow(() -> new IllegalStateException("Failed to load service for " + PlatformConfig.class.getName()));

   Path getConfigDir();

   Map<String, String> getOptionalPackManifests();

   Map<String, String> getStructureSetJsons(String var1);

   List<String> getAllModIds();

   String getModName(String var1);
}
