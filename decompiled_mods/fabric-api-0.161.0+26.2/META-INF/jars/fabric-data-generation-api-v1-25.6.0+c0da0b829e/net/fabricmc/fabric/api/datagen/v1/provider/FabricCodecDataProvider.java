package net.fabricmc.fabric.api.datagen.v1.provider;

import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.core.Registry;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput.PathProvider;
import net.minecraft.data.PackOutput.Target;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;

public abstract class FabricCodecDataProvider<T> implements DataProvider {
   private final PathProvider pathProvider;
   private final CompletableFuture<Provider> registriesFuture;
   private final Codec<T> codec;
   private final String extension;

   private FabricCodecDataProvider(PathProvider pathProvider, CompletableFuture<Provider> registriesFuture, Codec<T> codec, String extension) {
      this.pathProvider = pathProvider;
      this.registriesFuture = Objects.requireNonNull(registriesFuture);
      this.codec = codec;
      this.extension = extension;
   }

   protected FabricCodecDataProvider(
      FabricPackOutput packOutput, CompletableFuture<Provider> registriesFuture, Target target, String directoryName, Codec<T> codec
   ) {
      this(packOutput.createPathProvider(target, directoryName), registriesFuture, codec, "json");
   }

   protected FabricCodecDataProvider(
      FabricPackOutput packOutput, CompletableFuture<Provider> registriesFuture, Target target, String directoryName, Codec<T> codec, String extension
   ) {
      this(packOutput.createPathProvider(target, directoryName), registriesFuture, codec, extension);
   }

   protected FabricCodecDataProvider(
      FabricPackOutput packOutput, CompletableFuture<Provider> registriesFuture, ResourceKey<? extends Registry<?>> key, Codec<T> codec
   ) {
      this(packOutput.createRegistryElementsPathProvider(key), registriesFuture, codec, "json");
   }

   protected FabricCodecDataProvider(
      FabricPackOutput packOutput, CompletableFuture<Provider> registriesFuture, ResourceKey<? extends Registry<?>> key, Codec<T> codec, String extension
   ) {
      this(packOutput.createRegistryElementsPathProvider(key), registriesFuture, codec, extension);
   }

   public CompletableFuture<?> run(CachedOutput output) {
      return this.registriesFuture.thenCompose(lookup -> {
         Map<Identifier, JsonElement> entries = new HashMap<>();
         RegistryOps<JsonElement> ops = lookup.createSerializationContext(JsonOps.INSTANCE);
         BiConsumer<Identifier, T> provider = (id, value) -> {
            JsonElement json = this.convert(id, value, ops);
            JsonElement existingJson = entries.put(id, json);
            if (existingJson != null) {
               throw new IllegalArgumentException("Duplicate entry " + id);
            }
         };
         this.configure(provider, lookup);
         return this.write(output, entries);
      });
   }

   protected abstract void configure(BiConsumer<Identifier, T> var1, Provider var2);

   private JsonElement convert(Identifier id, T value, DynamicOps<JsonElement> ops) {
      DataResult<JsonElement> dataResult = this.codec.encodeStart(ops, value);
      return (JsonElement)dataResult.mapError(message -> "Invalid entry %s: %s".formatted(id, message)).getOrThrow();
   }

   private CompletableFuture<?> write(CachedOutput output, Map<Identifier, JsonElement> entries) {
      return CompletableFuture.allOf(entries.entrySet().stream().map(entry -> {
         Path path = this.pathProvider.file(entry.getKey(), this.extension);
         return DataProvider.saveStable(output, entry.getValue(), path);
      }).toArray(CompletableFuture[]::new));
   }
}
