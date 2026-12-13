package com.ishland.c2me.base.common.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.Config;
import com.electronwill.nightconfig.core.Config.Entry;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.LinkedList;
import java.util.Queue;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Updaters {
   static final Logger LOGGER = LoggerFactory.getLogger("C2ME Config Updater");
   private static final Long2ObjectOpenHashMap<Consumer<Config>> updaters = new Long2ObjectOpenHashMap();

   public static void update(Config config) {
      while (true) {
         long version = config.getLongOrElse("version", 0L);
         Consumer<Config> updater = (Consumer<Config>)updaters.get(version);
         if (updater == null) {
            return;
         }

         LOGGER.info("Updating config from {} to {}", version, version + 1L);
         updater.accept(config);
         config.set("version", version + 1L);
      }
   }

   static {
      updaters.put(0L, (Consumer<Config>)source -> {
         Queue<Runnable> pendingActions = new LinkedList<>();
         Queue<Config> pendingConfigs = new LinkedList<>();
         pendingConfigs.add(source);

         while (!pendingConfigs.isEmpty()) {
            Config config = pendingConfigs.poll();

            for (Entry entry : config.entrySet()) {
               if (entry.getValue() instanceof Config) {
                  pendingConfigs.add((Config)entry.getValue());
               } else {
                  pendingActions.add(() -> entry.setValue("default"));
               }
            }
         }

         pendingActions.forEach(Runnable::run);
      });
      updaters.put(1L, (Consumer<Config>)source -> {
         if (source.get("asyncIO") instanceof CommentedConfig ioSystem) {
            source.remove("asyncIO");
            source.add("ioSystem", ioSystem);
            if (ioSystem.get("enabled") instanceof Boolean async) {
               ioSystem.remove("enabled");
               ioSystem.add("async", async);
            }
         }
      });
      updaters.put(
         2L,
         (Consumer<Config>)source -> {
            Object _generalOptimizations = source.get("generalOptimizations");
            Object _ioSystem = source.get("ioSystem");
            if (_generalOptimizations instanceof CommentedConfig generalOptimizations
               && _ioSystem instanceof CommentedConfig ioSystem
               && generalOptimizations.get("chunkStreamVersion") instanceof Number chunkStreamVersion) {
               generalOptimizations.remove("chunkStreamVersion");
               ioSystem.add("chunkStreamVersion", chunkStreamVersion);
            }
         }
      );
   }
}
