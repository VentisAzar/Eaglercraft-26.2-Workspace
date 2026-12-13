package dev.isxander.controlify.screenop.keyboard;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import dev.isxander.controlify.platform.client.resource.SimpleControlifyReloadListener;
import dev.isxander.controlify.utils.CUtil;
import dev.isxander.controlify.utils.log.ControlifyLogger;
import java.io.BufferedReader;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Util;

public class KeyboardLayoutManager implements SimpleControlifyReloadListener<KeyboardLayoutManager.Preparations> {
   private static final String PREFIX = "keyboard_layout";
   private static final ControlifyLogger LOGGER = CUtil.LOGGER.createSubLogger("KeyboardLayoutManager");
   private Map<KeyboardLayoutManager.KeyboardLayoutKey, KeyboardLayout> layouts = Map.of();

   @Override
   public CompletableFuture<KeyboardLayoutManager.Preparations> load(ResourceManager manager, Executor executor) {
      return CompletableFuture.<Map<Identifier, Resource>>supplyAsync(() -> listMatchingResources(manager), executor)
         .thenCompose(
            layoutMap -> {
               List<CompletableFuture<Entry<KeyboardLayoutManager.KeyboardLayoutKey, KeyboardLayout>>> futures = layoutMap.entrySet()
                  .stream()
                  .map(entry -> this.loadLayout(entry.getKey(), entry.getValue(), executor))
                  .toList();
               CompletableFuture<Map<KeyboardLayoutManager.KeyboardLayoutKey, KeyboardLayout>> map = Util.sequence(futures)
                  .thenApply(listOfEntries -> listOfEntries.stream().collect(Collectors.toMap(Entry::getKey, Entry::getValue, (a, b) -> a)));
               return map.thenApply(KeyboardLayoutManager.Preparations::new);
            }
         );
   }

   private CompletableFuture<Entry<KeyboardLayoutManager.KeyboardLayoutKey, KeyboardLayout>> loadLayout(Identifier file, Resource resource, Executor executor) {
      return CompletableFuture.supplyAsync(
         () -> {
            KeyboardLayoutManager.KeyboardLayoutKey key = fileToKey(file);

            try (BufferedReader reader = resource.openAsReader()) {
               JsonElement json = JsonParser.parseReader(reader);
               KeyboardLayout layout = (KeyboardLayout)KeyboardLayout.CODEC
                  .parse(JsonOps.INSTANCE, json)
                  .getOrThrow(reason -> new RuntimeException("Failed to parse keyboard layout " + key + ": " + reason));
               return Map.entry(key, layout);
            } catch (Exception e) {
               throw new RuntimeException("Failed to read keyboard layout " + key + ": " + e.getMessage(), e);
            }
         },
         executor
      );
   }

   public CompletableFuture<Void> apply(KeyboardLayoutManager.Preparations data, ResourceManager manager, Executor executor) {
      return CompletableFuture.runAsync(() -> {
         this.layouts = data.layouts();
         LOGGER.log("Loaded {} keyboard layouts", this.layouts.size());
      }, executor);
   }

   public KeyboardLayoutWithId getLayout(Identifier layoutId, String languageCode) {
      KeyboardLayoutManager.KeyboardLayoutKey key = new KeyboardLayoutManager.KeyboardLayoutKey(languageCode, layoutId);
      return Optional.ofNullable(this.layouts.get(key))
         .or(() -> Optional.ofNullable(this.layouts.get(key.withDefaultLanguage())))
         .map(layout -> new KeyboardLayoutWithId(layout, layoutId))
         .orElse(KeyboardLayouts.fallback());
   }

   public KeyboardLayoutWithId getLayout(Identifier layout) {
      String currentLanguage = Minecraft.getInstance().getLanguageManager().getSelected();
      return this.getLayout(layout, currentLanguage);
   }

   @Override
   public Identifier getReloadId() {
      return CUtil.rl("keyboard_layout");
   }

   private static Identifier keyToFile(KeyboardLayoutManager.KeyboardLayoutKey key) {
      return key.layoutId().withPath("keyboard_layout/" + key.layoutId().getPath() + "/" + key.languageCode() + ".json");
   }

   private static KeyboardLayoutManager.KeyboardLayoutKey fileToKey(Identifier file) {
      try {
         String[] components = file.getPath().split("/");
         String layoutPath = components[1];
         String languageCodeWithExt = components[2];
         String languageCode = languageCodeWithExt.substring(0, languageCodeWithExt.lastIndexOf(46));
         Identifier layoutId = file.withPath(layoutPath);
         return new KeyboardLayoutManager.KeyboardLayoutKey(languageCode, layoutId);
      } catch (IndexOutOfBoundsException e) {
         throw new IllegalArgumentException(
            "Invalid file path. Expected format: keyboard_layout/<layout_id>/<language_code>.json, but got " + file.getPath(), e
         );
      }
   }

   private static Map<Identifier, Resource> listMatchingResources(ResourceManager resourceManager) {
      return resourceManager.listResources("keyboard_layout", path -> path.getPath().endsWith(".json"));
   }

   private record KeyboardLayoutKey(String languageCode, Identifier layoutId) {
      public static final String DEFAULT_LANGUAGE = "en_us";

      public KeyboardLayoutManager.KeyboardLayoutKey withLanguage(String languageCode) {
         return new KeyboardLayoutManager.KeyboardLayoutKey(languageCode, this.layoutId);
      }

      public KeyboardLayoutManager.KeyboardLayoutKey withDefaultLanguage() {
         return new KeyboardLayoutManager.KeyboardLayoutKey("en_us", this.layoutId);
      }
   }

   public record Preparations(Map<KeyboardLayoutManager.KeyboardLayoutKey, KeyboardLayout> layouts) {
   }
}
