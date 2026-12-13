package dev.isxander.controlify.api.contextual;

import dev.isxander.controlify.driver.dualsense.DualsenseTriggerEffect;
import org.jetbrains.annotations.ApiStatus.Experimental;

public interface TriggerEffectInstance<C extends Context> extends ContextualInstance<C> {
   @Experimental
   DualsenseTriggerEffect getLeftTriggerEffect();

   @Experimental
   DualsenseTriggerEffect getRightTriggerEffect();
}
