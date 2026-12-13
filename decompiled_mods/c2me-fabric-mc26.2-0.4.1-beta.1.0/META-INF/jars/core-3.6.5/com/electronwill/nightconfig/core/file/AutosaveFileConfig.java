package com.electronwill.nightconfig.core.file;

import com.electronwill.nightconfig.core.utils.ConfigWrapper;
import com.electronwill.nightconfig.core.utils.ObservedMap;
import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

final class AutosaveFileConfig<C extends FileConfig> extends ConfigWrapper<C> implements FileConfig {
   AutosaveFileConfig(C config) {
      super(config);
   }

   @Override
   public <T> T set(List<String> path, Object value) {
      T result = super.set(path, value);
      this.save();
      return result;
   }

   @Override
   public boolean add(List<String> path, Object value) {
      boolean result = super.add(path, value);
      this.save();
      return result;
   }

   @Override
   public <T> T remove(List<String> path) {
      T result = super.remove(path);
      this.save();
      return result;
   }

   @Override
   public Map<String, Object> valueMap() {
      return new ObservedMap<>(super.valueMap(), this::save);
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
      this.config.close();
   }
}
