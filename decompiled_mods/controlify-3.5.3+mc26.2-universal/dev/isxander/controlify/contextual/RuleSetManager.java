package dev.isxander.controlify.contextual;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import dev.isxander.controlify.platform.client.resource.SimpleControlifyReloadListener;
import dev.isxander.controlify.utils.CUtil;
import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.client.multiplayer.CacheSlot;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientRegistryLayer;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.PlaceholderLookupProvider;
import net.minecraft.util.RegistryContextSwapper;
import org.jetbrains.annotations.Nullable;

public class RuleSetManager<K, R extends Rule<K>> implements SimpleControlifyReloadListener<RuleSetManager.Preparations<K, R>> {
   public static final RuleSetManager<GuideRule.Key, GuideRule> GUIDE_RULES = new RuleSetManager<>(GuideRule.CODEC, "guide");
   public static final RuleSetManager<Identifier, TriggerEffectRule> TRIGGER_EFFECT_RULES = new RuleSetManager<>(TriggerEffectRule.CODEC, "trigger_effect");
   private static final String DIRECTORY = "contextual/";
   private final Codec<RuleSet<K, R>> ruleSetCodec;
   private final Codec<R> ruleCodec;
   private final String directory;
   private final FileToIdConverter converter;
   private final CacheSlot<ClientLevel, Map<Identifier, RuleEngine<K, R>>> resolvedRuleEngines = new CacheSlot(this::resolveRuleEngines);
   private volatile RuleSetManager.Preparations<K, R> preparations;
   private Map<Identifier, RuleEngine<K, R>> ruleEnginesWithoutLevel;

   public RuleSetManager(Codec<R> ruleCodec, String directory) {
      this.ruleSetCodec = RuleSet.createCodec(ruleCodec);
      this.ruleCodec = ruleCodec;
      this.directory = "contextual/" + directory;
      this.converter = FileToIdConverter.json(this.directory);
      this.preparations = new RuleSetManager.Preparations<>(Map.of(), null);
      this.ruleEnginesWithoutLevel = Map.of();
   }

   public synchronized Optional<RuleEngine<K, R>> getRuleEngine(@Nullable ClientLevel level, Identifier domainId) {
      Objects.requireNonNull(domainId, "domainId");
      Map<Identifier, RuleEngine<K, R>> ruleEngines = level == null ? this.ruleEnginesWithoutLevel : (Map)this.resolvedRuleEngines.compute(level);
      return Optional.ofNullable(ruleEngines.get(domainId));
   }

   @Override
   public CompletableFuture<RuleSetManager.Preparations<K, R>> load(ResourceManager manager, Executor executor) {
      return CompletableFuture.supplyAsync(() -> {
         Map<Identifier, List<Resource>> ruleSetResourcesByDomain = this.converter.listMatchingResourceStacks(manager);
         PlaceholderLookupProvider lookup = new PlaceholderLookupProvider(RegistryAccess.EMPTY);
         DynamicOps<JsonElement> ops = lookup.createSerializationContext(JsonOps.INSTANCE);
         HashMap<Identifier, List<R>> rulesByDomain = new HashMap<>();

         for (Entry<Identifier, List<Resource>> entry : ruleSetResourcesByDomain.entrySet()) {
            Identifier domainId = this.converter.fileToId(entry.getKey());
            List<R> rules = this.parseRuleSets(domainId, entry.getValue(), ops);
            rulesByDomain.put(domainId, rules);
         }

         RegistryContextSwapper registrySwapper = lookup.hasRegisteredPlaceholders() ? lookup.createSwapper() : null;
         return new RuleSetManager.Preparations<>(Map.copyOf(rulesByDomain), registrySwapper);
      }, executor);
   }

   private List<R> parseRuleSets(Identifier domainId, List<Resource> ruleSetResources, DynamicOps<JsonElement> ops) {
      ArrayList<R> rules = new ArrayList<>();

      for (Resource ruleSetResource : ruleSetResources.reversed()) {
         try (BufferedReader reader = ruleSetResource.openAsReader()) {
            JsonElement json = JsonParser.parseReader(reader);
            DataResult<RuleSet<K, R>> ruleSetResult = this.ruleSetCodec.parse(ops, json);
            RuleSet<K, R> ruleSet = (RuleSet<K, R>)ruleSetResult.getOrThrow();
            rules.addAll(ruleSet.rules());
            if (ruleSet.replace()) {
               break;
            }
         } catch (Exception e) {
            CUtil.LOGGER
               .error(
                  "Failed to load contextual {} rules for domain '{}' from pack '{}'; skipping this layer",
                  e,
                  this.directory,
                  domainId,
                  ruleSetResource.sourcePackId()
               );
         }
      }

      return List.copyOf(rules);
   }

   private Map<Identifier, RuleEngine<K, R>> resolveRuleEngines(ClientLevel level) {
      return this.resolveRuleEngines(this.preparations, level.registryAccess(), true);
   }

   private Map<Identifier, RuleEngine<K, R>> resolveRuleEngines(RuleSetManager.Preparations<K, R> preparations, Provider registries, boolean logFailures) {
      if (preparations.registrySwapper() == null) {
         return this.createRuleEngines(preparations.rulesByDomain());
      }

      HashMap<Identifier, List<R>> resolvedRulesByDomain = new HashMap<>(preparations.rulesByDomain().size());

      for (Entry<Identifier, List<R>> entry : preparations.rulesByDomain().entrySet()) {
         ArrayList<R> resolvedRules = new ArrayList<>(entry.getValue().size());

         for (R rule : entry.getValue()) {
            try {
               resolvedRules.add((R)preparations.registrySwapper().swapTo(this.ruleCodec, rule, registries).getOrThrow());
            } catch (Exception e) {
               if (logFailures) {
                  CUtil.LOGGER.warn("Failed to resolve a contextual rule for domain '{}'; leaving its registry references unresolved", e, entry.getKey());
               }

               resolvedRules.add(rule);
            }
         }

         resolvedRulesByDomain.put(entry.getKey(), List.copyOf(resolvedRules));
      }

      return this.createRuleEngines(resolvedRulesByDomain);
   }

   private Map<Identifier, RuleEngine<K, R>> createRuleEngines(Map<Identifier, List<R>> rulesByDomain) {
      HashMap<Identifier, RuleEngine<K, R>> ruleEngines = new HashMap<>(rulesByDomain.size());
      rulesByDomain.forEach((domainId, rules) -> ruleEngines.put(domainId, new RuleEngine<>((List<? extends R>)rules)));
      return Map.copyOf(ruleEngines);
   }

   public CompletableFuture<Void> apply(RuleSetManager.Preparations<K, R> data, ResourceManager manager, Executor executor) {
      return CompletableFuture.runAsync(() -> this.apply(data), executor);
   }

   private synchronized void apply(RuleSetManager.Preparations<K, R> data) {
      this.preparations = data;
      this.invalidateResolvedRuleEngines();
   }

   public synchronized void invalidateResolvedRuleEngines() {
      this.ruleEnginesWithoutLevel = this.resolveRuleEngines(this.preparations, ClientRegistryLayer.createRegistryAccess().compositeAccess(), false);
      this.resolvedRuleEngines.clear();
   }

   @Override
   public Identifier getReloadId() {
      return CUtil.rl("reload/" + this.directory);
   }

   public record Preparations<K, R extends Rule<K>>(Map<Identifier, List<R>> rulesByDomain, @Nullable RegistryContextSwapper registrySwapper) {
   }
}
