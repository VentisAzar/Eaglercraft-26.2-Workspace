package dev.isxander.controlify.bindings.defaults;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.isxander.controlify.controller.id.ControllerType;
import dev.isxander.controlify.platform.client.resource.SimpleControlifyReloadListener;
import dev.isxander.controlify.utils.CUtil;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

public class DefaultBindManager implements SimpleControlifyReloadListener<DefaultBindManager.Preparations> {
   public static final String DIRECTORY = "controllers/default_bind";
   private static final FileToIdConverter converter = FileToIdConverter.json("controllers/default_bind");
   private static final Logger LOGGER = LogUtils.getLogger();
   private final Map<Identifier, DefaultBindProvider> defaultsByNamespace = new HashMap<>();

   @Override
   public CompletableFuture<DefaultBindManager.@Nullable Preparations> load(ResourceManager manager, Executor executor) {
      return CompletableFuture.supplyAsync(
         () -> {
            Map<Identifier, List<Resource>> defaultFiles = converter.listMatchingResourceStacks(manager);
            Map<Identifier, DefaultBindProvider> defaultsByNamespace = new HashMap<>();
            Identifier defaultNamespaceFile = converter.idToFile(ControllerType.DEFAULT.namespace());
            if (!defaultFiles.containsKey(defaultNamespaceFile)) {
               LOGGER.error("No default binds found! Everything will be unbound!");
               return null;
            }

            LayeredDefaultBindProvider defaultNamespaceDefaults = new LayeredDefaultBindProvider(
               (List<LayeredDefaultBindProvider.Layer>)this.readDefaults(defaultNamespaceFile, defaultFiles.get(defaultNamespaceFile)).getSecond()
            );
            defaultsByNamespace.put(ControllerType.DEFAULT.namespace(), defaultNamespaceDefaults);

            for (Entry<Identifier, List<Resource>> stack : defaultFiles.entrySet()) {
               Identifier id = stack.getKey();
               List<Resource> files = stack.getValue();
               if (!id.equals(defaultNamespaceFile)) {
                  Pair<Identifier, List<LayeredDefaultBindProvider.Layer>> defaults = this.readDefaults(id, files);
                  ((List)defaults.getSecond()).add(new LayeredDefaultBindProvider.Layer(defaultNamespaceDefaults, false));
                  LayeredDefaultBindProvider defaultBindProvider = new LayeredDefaultBindProvider((List<LayeredDefaultBindProvider.Layer>)defaults.getSecond());
                  defaultsByNamespace.put((Identifier)defaults.getFirst(), defaultBindProvider);
               }
            }

            return new DefaultBindManager.Preparations(defaultsByNamespace);
         },
         executor
      );
   }

   private Pair<Identifier, List<LayeredDefaultBindProvider.Layer>> readDefaults(Identifier id, List<Resource> files) {
      List<LayeredDefaultBindProvider.Layer> defaults = new ArrayList<>();

      for (Resource resource : files) {
         try (BufferedReader reader = resource.openAsReader()) {
            JsonElement json = JsonParser.parseReader(reader);
            DefaultBindManager.ControllerDefault def = (DefaultBindManager.ControllerDefault)DefaultBindManager.ControllerDefault.CODEC
               .parse(JsonOps.INSTANCE, json)
               .result()
               .orElseThrow();
            defaults.add(0, new LayeredDefaultBindProvider.Layer(def.provider(), def.clearBelow()));
         } catch (IOException | IllegalStateException e) {
            LOGGER.error("Failed to parse {}", id, e);
         }
      }

      Identifier namespace = converter.fileToId(id);
      return Pair.of(namespace, defaults);
   }

   public CompletableFuture<Void> apply(@Nullable DefaultBindManager.Preparations data, ResourceManager manager, Executor executor) {
      return CompletableFuture.runAsync(() -> {
         this.defaultsByNamespace.clear();
         if (data != null) {
            this.defaultsByNamespace.putAll(data.map());
         }
      }, executor);
   }

   public DefaultBindProvider getDefaultBindProvider(Identifier namespace) {
      DefaultBindProvider provider = this.defaultsByNamespace.get(namespace);
      if (provider == null) {
         provider = this.defaultsByNamespace.get(ControllerType.DEFAULT.namespace());
      }

      if (provider == null) {
         provider = DefaultBindProvider.EMPTY;
      }

      return provider;
   }

   @Override
   public Identifier getReloadId() {
      return CUtil.rl("default_binds");
   }

   private record ControllerDefault(boolean clearBelow, MapBackedDefaultBindProvider provider) {
      public static final Codec<DefaultBindManager.ControllerDefault> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               Codec.BOOL.optionalFieldOf("clear_below", false).forGetter(DefaultBindManager.ControllerDefault::clearBelow),
               MapBackedDefaultBindProvider.MAP_CODEC.fieldOf("defaults").forGetter(DefaultBindManager.ControllerDefault::provider)
            )
            .apply(instance, DefaultBindManager.ControllerDefault::new)
      );
   }

   public record Preparations(Map<Identifier, DefaultBindProvider> map) {
   }
}
