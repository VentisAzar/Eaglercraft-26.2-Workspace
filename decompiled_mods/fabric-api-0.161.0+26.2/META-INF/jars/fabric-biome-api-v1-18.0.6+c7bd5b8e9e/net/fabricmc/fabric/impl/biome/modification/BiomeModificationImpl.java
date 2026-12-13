package net.fabricmc.fabric.impl.biome.modification;

import com.google.common.base.Stopwatch;
import com.google.common.base.Suppliers;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.biome.v1.BiomeModificationContext;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.FeatureSorter;
import org.jetbrains.annotations.TestOnly;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BiomeModificationImpl {
   private static final Logger LOGGER = LoggerFactory.getLogger(BiomeModificationImpl.class);
   private static final Comparator<BiomeModificationImpl.ModifierRecord> MODIFIER_ORDER_COMPARATOR = Comparator.<BiomeModificationImpl.ModifierRecord>comparingInt(
         r -> r.phase.ordinal()
      )
      .thenComparingInt(r -> r.order)
      .thenComparing(r -> r.id);
   public static final BiomeModificationImpl INSTANCE = new BiomeModificationImpl();
   private final List<BiomeModificationImpl.ModifierRecord> modifiers = new ArrayList<>();
   private boolean modifiersUnsorted = true;

   private BiomeModificationImpl() {
   }

   public void addModifier(
      Identifier id, ModificationPhase phase, Predicate<BiomeSelectionContext> selector, BiConsumer<BiomeSelectionContext, BiomeModificationContext> modifier
   ) {
      Objects.requireNonNull(selector);
      Objects.requireNonNull(modifier);
      this.modifiers.add(new BiomeModificationImpl.ModifierRecord(phase, id, selector, modifier));
      this.modifiersUnsorted = true;
   }

   public void addModifier(Identifier id, ModificationPhase phase, Predicate<BiomeSelectionContext> selector, Consumer<BiomeModificationContext> modifier) {
      Objects.requireNonNull(selector);
      Objects.requireNonNull(modifier);
      this.modifiers.add(new BiomeModificationImpl.ModifierRecord(phase, id, selector, modifier));
      this.modifiersUnsorted = true;
   }

   void changeOrder(Identifier id, int order) {
      this.modifiersUnsorted = true;

      for (BiomeModificationImpl.ModifierRecord modifierRecord : this.modifiers) {
         if (id.equals(modifierRecord.id)) {
            modifierRecord.setOrder(order);
         }
      }
   }

   @TestOnly
   void clearModifiers() {
      this.modifiers.clear();
      this.modifiersUnsorted = true;
   }

   private List<BiomeModificationImpl.ModifierRecord> getSortedModifiers() {
      if (this.modifiersUnsorted) {
         this.modifiers.sort(MODIFIER_ORDER_COMPARATOR);
         this.modifiersUnsorted = false;
      }

      return this.modifiers;
   }

   public void finalizeWorldGen(RegistryAccess impl) {
      Stopwatch sw = Stopwatch.createStarted();
      BiomeModificationMarker modificationTracker = (BiomeModificationMarker)impl;
      modificationTracker.fabric_markModified();
      Registry<Biome> biomes = impl.lookupOrThrow(Registries.BIOME);
      List<ResourceKey<Biome>> keys = biomes.entrySet()
         .stream()
         .map(Entry::getKey)
         .sorted(Comparator.comparingInt(keyx -> biomes.getId((Biome)biomes.getValueOrThrow(keyx))))
         .toList();
      List<BiomeModificationImpl.ModifierRecord> sortedModifiers = this.getSortedModifiers();
      int biomesChanged = 0;
      int biomesProcessed = 0;
      int modifiersApplied = 0;

      for (ResourceKey<Biome> key : keys) {
         Biome biome = (Biome)biomes.getValueOrThrow(key);
         biomesProcessed++;
         BiomeSelectionContext context = new BiomeSelectionContextImpl(impl, key, biome);
         BiomeModificationContextImpl modificationContext = null;

         for (BiomeModificationImpl.ModifierRecord modifier : sortedModifiers) {
            if (modifier.selector.test(context)) {
               LOGGER.trace("Applying modifier {} to {}", modifier, key.identifier());
               if (modificationContext == null) {
                  biomesChanged++;
                  modificationContext = new BiomeModificationContextImpl(impl, biome);
               }

               modifier.apply(context, modificationContext);
               modifiersApplied++;
            }
         }

         if (modificationContext != null) {
            modificationContext.freeze();
            if (modificationContext.shouldRebuildFeatures()) {
               impl.lookupOrThrow(Registries.LEVEL_STEM)
                  .stream()
                  .forEach(
                     levelStem -> levelStem.generator().featuresPerStep = Suppliers.memoize(
                        () -> FeatureSorter.buildFeaturesPerStep(
                           List.copyOf(levelStem.generator().getBiomeSource().possibleBiomes()),
                           biomeHolder -> levelStem.generator().getBiomeGenerationSettings(biomeHolder).features(),
                           true
                        )
                     )
                  );
            }

            if (biomes instanceof MappedRegistry<Biome> registry) {
               RegistrationInfo info = (RegistrationInfo)registry.registrationInfos.get(key);
               RegistrationInfo newInfo = new RegistrationInfo(Optional.empty(), info.lifecycle());
               registry.registrationInfos.put(key, newInfo);
            }
         }
      }

      if (biomesProcessed > 0) {
         LOGGER.info("Applied {} biome modifications to {} of {} new biomes in {}", new Object[]{modifiersApplied, biomesChanged, biomesProcessed, sw});
      }
   }

   private static class ModifierRecord {
      private final ModificationPhase phase;
      private final Identifier id;
      private final Predicate<BiomeSelectionContext> selector;
      private final BiConsumer<BiomeSelectionContext, BiomeModificationContext> contextSensitiveModifier;
      private final Consumer<BiomeModificationContext> modifier;
      private int order;

      ModifierRecord(ModificationPhase phase, Identifier id, Predicate<BiomeSelectionContext> selector, Consumer<BiomeModificationContext> modifier) {
         this.phase = phase;
         this.id = id;
         this.selector = selector;
         this.modifier = modifier;
         this.contextSensitiveModifier = null;
      }

      ModifierRecord(
         ModificationPhase phase,
         Identifier id,
         Predicate<BiomeSelectionContext> selector,
         BiConsumer<BiomeSelectionContext, BiomeModificationContext> modifier
      ) {
         this.phase = phase;
         this.id = id;
         this.selector = selector;
         this.contextSensitiveModifier = modifier;
         this.modifier = null;
      }

      @Override
      public String toString() {
         return this.modifier != null ? this.modifier.toString() : this.contextSensitiveModifier.toString();
      }

      public void apply(BiomeSelectionContext context, BiomeModificationContextImpl modificationContext) {
         if (this.contextSensitiveModifier != null) {
            this.contextSensitiveModifier.accept(context, modificationContext);
         } else {
            this.modifier.accept(modificationContext);
         }
      }

      public void setOrder(int order) {
         this.order = order;
      }
   }
}
