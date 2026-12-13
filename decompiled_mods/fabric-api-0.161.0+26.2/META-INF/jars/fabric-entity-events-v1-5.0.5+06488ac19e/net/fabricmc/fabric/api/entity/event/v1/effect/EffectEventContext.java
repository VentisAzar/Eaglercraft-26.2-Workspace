package net.fabricmc.fabric.api.entity.event.v1.effect;

import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.Nullable;

@NonExtendable
public interface EffectEventContext {
   boolean isFromCommand();

   @Nullable String commandName();
}
