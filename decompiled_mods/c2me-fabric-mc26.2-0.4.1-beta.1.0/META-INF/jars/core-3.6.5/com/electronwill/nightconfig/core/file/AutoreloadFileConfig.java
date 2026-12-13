package com.electronwill.nightconfig.core.file;

import com.electronwill.nightconfig.core.utils.ConfigWrapper;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

final class AutoreloadFileConfig<C extends FileConfig> extends ConfigWrapper<C> implements FileConfig {
   private final FileWatcher watcher = FileWatcher.defaultInstance();

   AutoreloadFileConfig(C config) {
      super(config);

      try {
         this.watcher.addWatch(config.getFile(), config::load);
      } catch (IOException e) {
         throw new RuntimeException("Unable to create the autoreloaded config", e);
      }
   }

   @Override
   public File getFile() {
      return this.config.getFile();
   }

   @Override
   public Path getNioPath() {
      return this.config.getNioPath();
   }

   @Override
   public void save() {
      this.config.save();
   }

   @Override
   public void load() {
      this.config.load();
   }

   @Override
   public void close() {
      this.watcher.removeWatch(this.config.getFile());
      this.config.close();
   }
}
