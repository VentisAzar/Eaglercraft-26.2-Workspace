package com.electronwill.nightconfig.core.conversion;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import java.io.File;
import java.util.function.Function;
import java.util.function.Predicate;

public final class ConvertedCommentedFileConfig extends AbstractConvertedCommentedConfig<CommentedFileConfig> implements CommentedFileConfig {
   public ConvertedCommentedFileConfig(CommentedFileConfig config, ConversionTable readTable, ConversionTable writeTable, Predicate<Class<?>> supportPredicate) {
      this(config, readTable::convert, writeTable::convert, supportPredicate);
   }

   public ConvertedCommentedFileConfig(
      CommentedFileConfig config, Function<Object, Object> readConversion, Function<Object, Object> writeConversion, Predicate<Class<?>> supportPredicate
   ) {
      super(config, readConversion, writeConversion, supportPredicate);
   }

   @Override
   public File getFile() {
      return this.config.getFile();
   }

   @Override
   public java.nio.file.Path getNioPath() {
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
      this.config.close();
   }
}
