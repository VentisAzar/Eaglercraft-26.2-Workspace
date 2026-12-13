package terrablender.api;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.ImmutableMap.Builder;
import com.mojang.datafixers.util.Pair;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.SurfaceRules.RuleSource;
import terrablender.worldgen.TBSurfaceRuleData;
import terrablender.worldgen.surface.NamespacedSurfaceRuleSource;

public class SurfaceRuleManager {
   private static final Map<SurfaceRuleManager.RuleCategory, Map<String, SurfaceRuleManager.RuleBuilder>> surfaceRuleBuilders = Maps.newHashMap();
   private static final Map<SurfaceRuleManager.RuleCategory, SurfaceRuleManager.RuleBuilder> defaultSurfaceRuleBuilders = Maps.newHashMap();
   private static final Map<SurfaceRuleManager.RuleCategory, Map<SurfaceRuleManager.RuleStage, List<Pair<Integer, SurfaceRuleManager.RuleBuilder>>>> defaultSurfaceRuleInjections = Maps.newHashMap();
   private static final Map<SurfaceRuleManager.RuleCategory, Map<String, RuleSource>> surfaceRules = Maps.newHashMap();
   private static final Map<SurfaceRuleManager.RuleCategory, RuleSource> defaultSurfaceRules = Maps.newHashMap();

   public static void addSurfaceRules(SurfaceRuleManager.RuleCategory category, String namespace, SurfaceRuleManager.RuleBuilder rules) {
      surfaceRuleBuilders.get(category).put(namespace, rules);
   }

   public static void addToDefaultSurfaceRulesAtStage(
      SurfaceRuleManager.RuleCategory category, SurfaceRuleManager.RuleStage ruleStage, int priority, SurfaceRuleManager.RuleBuilder rules
   ) {
      defaultSurfaceRuleInjections.get(category).get(ruleStage).add(Pair.of(priority, rules));
   }

   public static void setDefaultSurfaceRules(SurfaceRuleManager.RuleCategory category, SurfaceRuleManager.RuleBuilder rules) {
      defaultSurfaceRuleBuilders.put(category, rules);
   }

   public static void removeSurfaceRules(SurfaceRuleManager.RuleCategory category, String namespace) {
      surfaceRuleBuilders.get(category).remove(namespace);
   }

   public static RuleSource getNamespacedRules(SurfaceRuleManager.RuleCategory category, RuleSource fallback) {
      Builder<String, RuleSource> builder = ImmutableMap.builder();
      builder.put("minecraft", getDefaultSurfaceRules(category));
      builder.putAll(surfaceRules.get(category));
      return new NamespacedSurfaceRuleSource(fallback, builder.build());
   }

   public static List<RuleSource> getDefaultSurfaceRuleAdditionsForStage(
      SurfaceRuleManager.RuleCategory category, SurfaceRuleManager.RuleStage ruleStage, HolderGetter<Biome> biomes
   ) {
      return defaultSurfaceRuleInjections.get(category)
         .get(ruleStage)
         .stream()
         .sorted(Comparator.comparing(Pair::getFirst, Comparator.reverseOrder()))
         .map(p -> ((SurfaceRuleManager.RuleBuilder)p.getSecond()).apply(biomes))
         .collect(ImmutableList.toImmutableList());
   }

   public static RuleSource getDefaultSurfaceRules(SurfaceRuleManager.RuleCategory category) {
      return defaultSurfaceRules.get(category);
   }

   public static void repopulateRules(HolderGetter<Biome> biomes) {
      surfaceRules.clear();
      surfaceRules.putAll(
         surfaceRuleBuilders.entrySet()
            .stream()
            .collect(
               Collectors.toMap(Entry::getKey, e -> e.getValue().entrySet().stream().collect(Collectors.toMap(Entry::getKey, r -> r.getValue().apply(biomes))))
            )
      );
      defaultSurfaceRules.clear();
      defaultSurfaceRules.putAll(defaultSurfaceRuleBuilders.entrySet().stream().collect(Collectors.toMap(Entry::getKey, e -> e.getValue().apply(biomes))));
      defaultSurfaceRules.putIfAbsent(SurfaceRuleManager.RuleCategory.OVERWORLD, TBSurfaceRuleData.overworld(biomes));
      defaultSurfaceRules.putIfAbsent(SurfaceRuleManager.RuleCategory.NETHER, TBSurfaceRuleData.nether(biomes));
      defaultSurfaceRules.putIfAbsent(SurfaceRuleManager.RuleCategory.END, TBSurfaceRuleData.end(biomes));
   }

   static {
      for (SurfaceRuleManager.RuleCategory category : SurfaceRuleManager.RuleCategory.values()) {
         surfaceRuleBuilders.put(category, Maps.newHashMap());
         Map<SurfaceRuleManager.RuleStage, List<Pair<Integer, SurfaceRuleManager.RuleBuilder>>> ruleStages = Maps.newHashMap();

         for (SurfaceRuleManager.RuleStage stage : SurfaceRuleManager.RuleStage.values()) {
            ruleStages.put(stage, Lists.newArrayList());
         }

         defaultSurfaceRuleInjections.put(category, ruleStages);
      }
   }

   public interface RuleBuilder extends Function<HolderGetter<Biome>, RuleSource> {
   }

   public enum RuleCategory {
      OVERWORLD,
      NETHER,
      END;
   }

   public enum RuleStage {
      BEFORE_BEDROCK,
      AFTER_BEDROCK;
   }
}
