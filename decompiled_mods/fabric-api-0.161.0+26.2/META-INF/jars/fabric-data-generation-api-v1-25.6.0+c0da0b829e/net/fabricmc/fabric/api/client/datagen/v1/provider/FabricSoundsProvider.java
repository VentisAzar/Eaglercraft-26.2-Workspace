package net.fabricmc.fabric.api.client.datagen.v1.provider;

import com.mojang.serialization.Codec;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.client.datagen.v1.builder.SoundTypeBuilder;
import net.fabricmc.fabric.impl.datagen.client.SoundTypeBuilderImpl;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.PackOutput.Target;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

public abstract class FabricSoundsProvider implements DataProvider {
   private static final Codec<Map<String, SoundTypeBuilderImpl.SoundType>> CODEC = Codec.unboundedMap(Codec.STRING, SoundTypeBuilderImpl.SoundType.CODEC);
   private final CompletableFuture<Provider> registriesFuture;
   private final PackOutput output;

   public FabricSoundsProvider(PackOutput output, CompletableFuture<Provider> registriesFuture) {
      this.registriesFuture = registriesFuture;
      this.output = output;
   }

   public CompletableFuture<?> run(CachedOutput output) {
      return this.registriesFuture.thenCompose(lookup -> {
         Map<String, Map<String, SoundTypeBuilderImpl.SoundType>> data = new LinkedHashMap<>();
         this.configure(lookup, (id, builder) -> {
            if (data.computeIfAbsent(id.getNamespace(), n -> new LinkedHashMap<>()).put(id.getPath(), ((SoundTypeBuilderImpl)builder).build()) != null) {
               throw new IllegalStateException("Duplicate sound for event " + id);
            }
         });
         return CompletableFuture.allOf(data.entrySet().stream().map(file -> {
            Path outputPath = this.output.getOutputFolder(Target.RESOURCE_PACK).resolve(file.getKey() + "/sounds.json");
            return DataProvider.saveStable(output, lookup, CODEC, file.getValue(), outputPath);
         }).toArray(CompletableFuture[]::new));
      });
   }

   protected abstract void configure(Provider var1, FabricSoundsProvider.SoundExporter var2);

   @FunctionalInterface
   @NonExtendable
   public interface SoundExporter {
      default void add(SoundEvent event, SoundTypeBuilder builder) {
         this.add(event.location(), builder);
      }

      default void add(Holder<SoundEvent> event, SoundTypeBuilder builder) {
         this.add(
            ((ResourceKey)event.unwrapKey().orElseThrow(() -> new IllegalArgumentException("Direct (non-registered) sound event cannot be added")))
               .identifier(),
            builder
         );
      }

      void add(Identifier var1, SoundTypeBuilder var2);
   }
}
