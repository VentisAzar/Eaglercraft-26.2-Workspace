package dev.architectury.event;

import net.minecraft.world.InteractionResult;
import org.jetbrains.annotations.Nullable;

public interface EventResultHolder {
   boolean interruptsFurtherEvaluation();

   @Nullable
   Boolean value();

   boolean isEmpty();

   boolean isPresent();

   boolean isTrue();

   boolean isFalse();

   InteractionResult asMinecraft();
}
