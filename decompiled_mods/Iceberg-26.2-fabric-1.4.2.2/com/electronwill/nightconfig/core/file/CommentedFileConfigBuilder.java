package com.electronwill.nightconfig.core.file;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.ConfigFormat;
import java.nio.file.Path;

public final class CommentedFileConfigBuilder extends GenericBuilder<CommentedConfig, CommentedFileConfig> {
   CommentedFileConfigBuilder(Path file, ConfigFormat<? extends CommentedConfig> format) {
      super(file, format);
   }

   protected CommentedFileConfig buildAutosave(FileConfig chain) {
      return new AutosaveCommentedFileConfig(this.getConfig(), chain);
   }

   protected CommentedFileConfig buildNormal(FileConfig chain) {
      return new SimpleCommentedFileConfig(this.getConfig(), chain);
   }
}
