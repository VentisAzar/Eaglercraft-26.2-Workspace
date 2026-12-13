package com.electronwill.nightconfig.core.io;

import com.electronwill.nightconfig.core.Config;
import com.electronwill.nightconfig.core.utils.StringUtils;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public enum ParsingMode {
   REPLACE(Config::clear, Config::set, Map::put),
   MERGE(c -> {}, Config::set, Map::put),
   ADD(c -> {}, (cfg, path, value) -> {
      cfg.add(path, value);
      return null;
   }, Map::putIfAbsent);

   private final Consumer<? super Config> preparationAction;
   private final ParsingMode.PutAction putAction;
   private final ParsingMode.MapPutAction mapPutAction;

   ParsingMode(Consumer<? super Config> preparationAction, ParsingMode.PutAction putAction, ParsingMode.MapPutAction mapPutAction) {
      this.preparationAction = preparationAction;
      this.putAction = putAction;
      this.mapPutAction = mapPutAction;
   }

   public void prepareParsing(Config config) {
      this.preparationAction.accept(config);
   }

   public Object put(Config config, List<String> key, Object value) {
      return this.putAction.put(config, key, value);
   }

   public Object put(Config config, String key, Object value) {
      return this.putAction.put(config, key, value);
   }

   public Object put(Map<String, Object> map, String key, Object value) {
      return this.mapPutAction.put(map, key, value);
   }

   @FunctionalInterface
   private interface MapPutAction {
      Object put(Map<String, Object> var1, String var2, Object var3);
   }

   @FunctionalInterface
   private interface PutAction {
      Object put(Config var1, List<String> var2, Object var3);

      default Object put(Config config, String key, Object value) {
         return this.put(config, StringUtils.split(key, '.'), value);
      }
   }
}
