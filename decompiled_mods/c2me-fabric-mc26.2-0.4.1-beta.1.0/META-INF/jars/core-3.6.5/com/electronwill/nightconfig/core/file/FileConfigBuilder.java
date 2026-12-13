package com.electronwill.nightconfig.core.file;

import com.electronwill.nightconfig.core.Config;
import com.electronwill.nightconfig.core.ConfigFormat;
import java.nio.file.Path;

public class FileConfigBuilder extends GenericBuilder<Config, FileConfig> {
   FileConfigBuilder(Path file, ConfigFormat<? extends Config> format) {
      super(file, format);
   }

   @Override
   protected FileConfig buildAutosave(FileConfig chain) {
      return new AutosaveFileConfig<>(chain);
   }

   @Override
   protected FileConfig buildNormal(FileConfig chain) {
      return chain;
   }
}
