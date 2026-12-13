package dev.isxander.controlify.controller.dualsense;

import dev.isxander.controlify.api.bind.InputBinding;
import dev.isxander.controlify.api.contextual.Context;
import dev.isxander.controlify.api.contextual.TriggerEffectInstance;
import dev.isxander.controlify.contextual.ContextualDomainImpl;
import dev.isxander.controlify.contextual.ContextualState;
import dev.isxander.controlify.contextual.RuleEngine;
import dev.isxander.controlify.contextual.TriggerEffectRule;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.controller.input.GamepadInputs;
import dev.isxander.controlify.driver.dualsense.DualsenseTriggerEffect;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.resources.Identifier;

public class TriggerEffectInstanceImpl<C extends Context> implements TriggerEffectInstance<C> {
   private final ContextualDomainImpl<C> domain;
   private final Supplier<RuleEngine<Identifier, TriggerEffectRule>> ruleEngineSupplier;
   private DualsenseTriggerEffect leftEffect = DualsenseTriggerEffect.Off.INSTANCE;
   private DualsenseTriggerEffect rightEffect = DualsenseTriggerEffect.Off.INSTANCE;

   public TriggerEffectInstanceImpl(ContextualDomainImpl<C> domain, Supplier<RuleEngine<Identifier, TriggerEffectRule>> ruleEngineSupplier) {
      this.domain = domain;
      this.ruleEngineSupplier = ruleEngineSupplier;
   }

   @Override
   public void update(C context) {
      RuleEngine<Identifier, TriggerEffectRule> ruleEngine = this.ruleEngineSupplier.get();
      boolean useTriggerEffects = context.controller().dualSense().map(ds -> ds.settings().triggerEffects).orElse(false);
      if (!useTriggerEffects) {
         this.leftEffect = DualsenseTriggerEffect.Off.INSTANCE;
         this.rightEffect = DualsenseTriggerEffect.Off.INSTANCE;
      } else {
         ContextualState state = this.domain.calculateState(context, ruleEngine.factDependencies());
         List<TriggerEffectRule> passedRules = ruleEngine.evaluate(
            state, rule -> this.getTrigger(context.controller(), rule) != TriggerEffectInstanceImpl.Trigger.NEITHER, "trigger_effect/" + this.domain.id()
         );
         this.leftEffect = passedRules.stream()
            .filter(rule -> this.getTrigger(context.controller(), rule) == TriggerEffectInstanceImpl.Trigger.LEFT)
            .map(TriggerEffectRule::effect)
            .findAny()
            .orElse(DualsenseTriggerEffect.Off.INSTANCE);
         this.rightEffect = passedRules.stream()
            .filter(rule -> this.getTrigger(context.controller(), rule) == TriggerEffectInstanceImpl.Trigger.RIGHT)
            .map(TriggerEffectRule::effect)
            .findAny()
            .orElse(DualsenseTriggerEffect.Off.INSTANCE);
      }
   }

   @Override
   public DualsenseTriggerEffect getLeftTriggerEffect() {
      return this.leftEffect;
   }

   @Override
   public DualsenseTriggerEffect getRightTriggerEffect() {
      return this.rightEffect;
   }

   private TriggerEffectInstanceImpl.Trigger getTrigger(ControllerEntity controller, TriggerEffectRule rule) {
      InputBinding binding = rule.binding().onOrNull(controller);
      if (binding == null) {
         return TriggerEffectInstanceImpl.Trigger.NEITHER;
      } else {
         List<Identifier> relevantInputs = binding.boundInput().getRelevantInputs();
         if (relevantInputs.contains(GamepadInputs.LEFT_TRIGGER_AXIS)) {
            return TriggerEffectInstanceImpl.Trigger.LEFT;
         } else {
            return relevantInputs.contains(GamepadInputs.RIGHT_TRIGGER_AXIS)
               ? TriggerEffectInstanceImpl.Trigger.RIGHT
               : TriggerEffectInstanceImpl.Trigger.NEITHER;
         }
      }
   }

   private enum Trigger {
      LEFT,
      RIGHT,
      NEITHER;
   }
}
