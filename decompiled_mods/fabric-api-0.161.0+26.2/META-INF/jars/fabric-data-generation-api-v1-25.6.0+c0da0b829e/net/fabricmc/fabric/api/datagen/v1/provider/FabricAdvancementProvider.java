package net.fabricmc.fabric.api.datagen.v1.provider;

import com.google.common.base.Preconditions;
import com.google.common.collect.Sets;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.impl.datagen.FabricDataGenHelper;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.Advancement.Builder;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput.PathProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;

public abstract class FabricAdvancementProvider implements DataProvider {
   protected final FabricPackOutput output;
   private final PathProvider pathProvider;
   private final CompletableFuture<Provider> registryLookup;

   protected FabricAdvancementProvider(FabricPackOutput output, CompletableFuture<Provider> registryLookup) {
      this.output = output;
      this.pathProvider = output.createRegistryElementsPathProvider(Registries.ADVANCEMENT);
      this.registryLookup = registryLookup;
   }

   public abstract void generateAdvancement(Provider var1, Consumer<AdvancementHolder> var2);

   protected Consumer<AdvancementHolder> withConditions(Consumer<AdvancementHolder> exporter, ResourceCondition... conditions) {
      Preconditions.checkArgument(conditions.length > 0, "Must add at least one condition.");
      return advancement -> {
         FabricDataGenHelper.addConditions(advancement, conditions);
         exporter.accept(advancement);
      };
   }

   public static AdvancementHolder createPlaceholder(Identifier id) {
      return Builder.advancement().build(id);
   }

   public CompletableFuture<?> run(CachedOutput output) {
      return this.registryLookup
         .thenCompose(
            lookup -> {
               Set<Identifier> identifiers = Sets.newHashSet();
               Set<AdvancementHolder> advancements = Sets.newHashSet();
               this.generateAdvancement(lookup, advancements::add);
               RegistryOps<JsonElement> ops = lookup.createSerializationContext(JsonOps.INSTANCE);
               List<CompletableFuture<?>> futures = new ArrayList<>();

               for (AdvancementHolder advancement : advancements) {
                  if (!identifiers.add(advancement.id())) {
                     throw new IllegalStateException("Duplicate advancement " + advancement.id());
                  }

                  JsonObject advancementJson = ((JsonElement)Advancement.CODEC.encodeStart(ops, advancement.value()).getOrThrow(IllegalStateException::new))
                     .getAsJsonObject();
                  FabricDataGenHelper.addConditions(advancementJson, FabricDataGenHelper.consumeConditions(advancement));
                  futures.add(DataProvider.saveStable(output, advancementJson, this.getOutputPath(advancement)));
               }

               return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
            }
         );
   }

   private Path getOutputPath(AdvancementHolder advancement) {
      return this.pathProvider.json(advancement.id());
   }

   public String getName() {
      return "Advancements";
   }
}
