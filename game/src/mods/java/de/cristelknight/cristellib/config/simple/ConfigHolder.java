package de.cristelknight.cristellib.config.simple;

import de.cristelknight.cristellib.config.ConfigManager;
import de.cristelknight.cristellib.config.FileWriter;
import de.cristelknight.cristellib.platform.Services;
import java.nio.file.Files;
import java.nio.file.Path;

public class ConfigHolder<T> {
   private final ConfigSettings<T> spec;
   private volatile T instance;

   public ConfigHolder(ConfigSettings<T> spec) {
      this.spec = spec;
   }

   public T getInstance() {
      T current = this.instance;
      if (current != null) {
         return current;
      }

      synchronized (this) {
         if (this.instance == null) {
            this.instance = this.readOrCreate();
         }

         return this.instance;
      }
   }

   public synchronized void update(T newData) {
      this.instance = newData;
   }

   public synchronized void updateAndSave(T newData) {
      this.instance = newData;
      this.save();
   }

   public synchronized void save() {
      this.write(this.instance);
   }

   public ConfigSettings<T> getSettings() {
      return this.spec;
   }

   private T readOrCreate() {
      Path path = this.getPath();
      if (!Files.exists(path)) {
         this.write(this.spec.getDefault());
      }

      return ConfigManager.readFromJanksonPathWithFix(path, this.spec.getCodec(), this::write);
   }

   private void write(T data) {
      FileWriter.writeToFile(
         this.getPath(),
         this.spec.getCodec(),
         FileWriter.getSafeComments(this.spec.getComments()),
         data,
         ConfigManager.createHeader(this.spec.getHeader()),
         this.spec.isSorted()
      );
   }

   private Path getPath() {
      return Services.PLATFORM.getConfigDirectory().resolve(this.spec.getSubPath() + ".json5");
   }
}
