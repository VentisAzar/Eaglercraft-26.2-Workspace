package com.electronwill.nightconfig.core.file;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.utils.CommentedConfigWrapper;
import java.io.File;
import java.nio.file.Path;

class SimpleCommentedFileConfig extends CommentedConfigWrapper<CommentedConfig> implements CommentedFileConfig {
   private final FileConfig fileConfig;

   SimpleCommentedFileConfig(CommentedConfig config, FileConfig fileConfig) {
      super(config);
      this.fileConfig = fileConfig;
   }

   @Override
   public File getFile() {
      return this.fileConfig.getFile();
   }

   @Override
   public Path getNioPath() {
      return this.fileConfig.getNioPath();
   }

   @Override
   public void save() {
      this.fileConfig.save();
   }

   @Override
   public void load() {
      this.fileConfig.load();
   }

   @Override
   public void close() {
      this.fileConfig.close();
   }
}
