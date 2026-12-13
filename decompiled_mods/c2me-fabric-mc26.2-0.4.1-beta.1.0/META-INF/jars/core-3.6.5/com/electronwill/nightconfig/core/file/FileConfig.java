package com.electronwill.nightconfig.core.file;

import com.electronwill.nightconfig.core.Config;
import com.electronwill.nightconfig.core.ConfigFormat;
import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

public interface FileConfig extends Config, AutoCloseable {
   File getFile();

   Path getNioPath();

   void save();

   void load();

   @Override
   void close();

   default FileConfig checked() {
      return new CheckedFileConfig(this);
   }

   static FileConfig of(File file) {
      return of(file.toPath());
   }

   static FileConfig of(File file, ConfigFormat<? extends Config> format) {
      return of(file.toPath(), format);
   }

   static FileConfig of(Path file) {
      ConfigFormat<?> format = FormatDetector.detect(file);
      if (format == null) {
         throw new NoFormatFoundException("No suitable format for " + file.getFileName());
      } else {
         return of(file, (ConfigFormat<? extends Config>)format);
      }
   }

   static FileConfig of(Path file, ConfigFormat<? extends Config> format) {
      return builder(file, format).build();
   }

   static FileConfig of(String filePath) {
      return of(Paths.get(filePath));
   }

   static FileConfig of(String filePath, ConfigFormat<?> format) {
      return of(Paths.get(filePath), (ConfigFormat<? extends Config>)format);
   }

   static FileConfig ofConcurrent(File file) {
      return ofConcurrent(file.toPath());
   }

   static FileConfig ofConcurrent(File file, ConfigFormat<?> format) {
      return ofConcurrent(file.toPath(), format);
   }

   static FileConfig ofConcurrent(Path file) {
      return builder(file).concurrent().build();
   }

   static FileConfig ofConcurrent(Path file, ConfigFormat<?> format) {
      return builder(file, format).concurrent().build();
   }

   static FileConfig ofConcurrent(String filePath) {
      return ofConcurrent(Paths.get(filePath));
   }

   static FileConfig ofConcurrent(String filePath, ConfigFormat<?> format) {
      return ofConcurrent(Paths.get(filePath), format);
   }

   static FileConfigBuilder builder(File file) {
      return builder(file.toPath());
   }

   static FileConfigBuilder builder(File file, ConfigFormat<?> format) {
      return builder(file.toPath(), format);
   }

   static FileConfigBuilder builder(Path file) {
      ConfigFormat<?> format = FormatDetector.detect(file);
      if (format == null) {
         throw new NoFormatFoundException("No suitable format for " + file.getFileName());
      } else {
         return builder(file, format);
      }
   }

   static FileConfigBuilder builder(Path file, ConfigFormat<?> format) {
      return new FileConfigBuilder(file, (ConfigFormat<? extends Config>)format);
   }

   static FileConfigBuilder builder(String filePath) {
      return builder(Paths.get(filePath));
   }

   static FileConfigBuilder builder(String filePath, ConfigFormat<?> format) {
      return builder(Paths.get(filePath), format);
   }
}
