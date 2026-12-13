package dev.architectury.event;

import net.minecraft.world.InteractionResult;
import org.apache.commons.lang3.BooleanUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class EventResult implements EventResultHolder {
   private static final EventResult TRUE = new EventResult(true, true);
   private static final EventResult STOP = new EventResult(true, null);
   private static final EventResult PASS = new EventResult(false, null);
   private static final EventResult FALSE = new EventResult(true, false);
   private final boolean interruptsFurtherEvaluation;
   private final Boolean value;
   @Nullable
   private final InteractionResult mcResult;

   public static EventResult pass() {
      return PASS;
   }

   public static EventResult interrupt(Boolean value) {
      if (value == null) {
         return STOP;
      } else {
         return value ? TRUE : FALSE;
      }
   }

   public static EventResult interruptTrue() {
      return TRUE;
   }

   public static EventResult interruptDefault() {
      return STOP;
   }

   public static EventResult interruptFalse() {
      return FALSE;
   }

   public static EventResult fromMinecraft(@NotNull InteractionResult result) {
      return result == InteractionResult.PASS ? PASS : new EventResult(true, result != InteractionResult.FAIL, result);
   }

   EventResult(boolean interruptsFurtherEvaluation, Boolean value) {
      this(interruptsFurtherEvaluation, value, null);
   }

   EventResult(boolean interruptsFurtherEvaluation, Boolean value, @Nullable InteractionResult mcResult) {
      this.interruptsFurtherEvaluation = interruptsFurtherEvaluation;
      this.value = value;
      this.mcResult = mcResult;
   }

   @Override
   public boolean interruptsFurtherEvaluation() {
      return this.interruptsFurtherEvaluation;
   }

   @Override
   public Boolean value() {
      return this.value;
   }

   @Override
   public boolean isEmpty() {
      return this.value == null;
   }

   @Override
   public boolean isPresent() {
      return this.value != null;
   }

   @Override
   public boolean isTrue() {
      return BooleanUtils.isTrue(this.value);
   }

   @Override
   public boolean isFalse() {
      return BooleanUtils.isFalse(this.value);
   }

   @Override
   public InteractionResult asMinecraft() {
      if (this.mcResult != null) {
         return this.mcResult;
      } else if (this.isPresent()) {
         return (InteractionResult)(this.value() ? InteractionResult.SUCCESS : InteractionResult.FAIL);
      } else {
         return InteractionResult.PASS;
      }
   }
}
