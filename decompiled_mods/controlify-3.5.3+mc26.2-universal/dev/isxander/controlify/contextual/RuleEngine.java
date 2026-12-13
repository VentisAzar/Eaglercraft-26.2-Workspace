package dev.isxander.controlify.contextual;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

public final class RuleEngine<K, R extends Rule<K>> {
   private final List<R> rules;
   private final Set<Identifier> factDependencies;

   public RuleEngine(List<? extends R> rules) {
      Objects.requireNonNull(rules, "rules");
      List<R> copiedRules = new ArrayList<>(rules.size());
      Set<Identifier> factDependencies = new LinkedHashSet<>();

      for (R rule : rules) {
         Objects.requireNonNull(rule, "rule");
         Objects.requireNonNull(rule.key(), "rule.key");
         Objects.requireNonNull(rule.predicate(), "rule.predicate");
         copiedRules.add(rule);
         factDependencies.addAll(rule.predicate().factDependencies());
      }

      this.rules = List.copyOf(copiedRules);
      this.factDependencies = Set.copyOf(factDependencies);
   }

   public List<R> rules() {
      return this.rules;
   }

   public Set<Identifier> factDependencies() {
      return this.factDependencies;
   }

   public List<R> evaluate(ContextualState state, Predicate<R> shouldEvaluate) {
      return this.evaluate(state, shouldEvaluate, null);
   }

   public List<R> evaluate(ContextualState state, Predicate<R> shouldEvaluate, @Nullable String debugContext) {
      Objects.requireNonNull(state, "state");
      List<R> matches = new ArrayList<>();
      Set<K> consumedKeys = new HashSet<>();

      for (int index = 0; index < this.rules.size(); index++) {
         R rule = this.rules.get(index);
         if (!shouldEvaluate.test(rule)) {
            ContextualDebug.logRule(debugContext, index, rule.key(), rule.predicate(), state, "FILTERED", null);
         } else {
            K key = rule.key();
            if (consumedKeys.contains(key)) {
               ContextualDebug.logRule(debugContext, index, key, rule.predicate(), state, "SKIPPED (key already won)", null);
            } else {
               ContextualDebug.PredicateEvaluation evaluation = null;
               boolean matchesRule;
               if (ContextualDebug.enabled() && debugContext != null) {
                  evaluation = ContextualDebug.evaluatePredicate(rule.predicate(), state);
                  matchesRule = evaluation.result();
               } else {
                  matchesRule = rule.matches(state);
               }

               if (matchesRule) {
                  consumedKeys.add(key);
                  matches.add(rule);
               }

               ContextualDebug.logRule(debugContext, index, key, rule.predicate(), state, matchesRule ? "MATCHED" : "DID NOT MATCH", evaluation);
            }
         }
      }

      List<R> result = List.copyOf(matches);
      ContextualDebug.logRuleResult(debugContext, result);
      return result;
   }

   public List<R> evaluate(ContextualState state) {
      return this.evaluate(state, var0 -> true);
   }
}
