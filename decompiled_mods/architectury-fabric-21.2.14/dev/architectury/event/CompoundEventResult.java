package dev.architectury.event;

import net.minecraft.world.InteractionResult;

public class CompoundEventResult<T> implements EventResultHolder {
   private static final CompoundEventResult<?> PASS = new CompoundEventResult(EventResult.pass(), null);
   private final EventResult result;
   private final T object;

   public static <T> CompoundEventResult<T> pass() {
      return (CompoundEventResult<T>)PASS;
   }

   public static <T> CompoundEventResult<T> interrupt(Boolean value, T object) {
      return new CompoundEventResult<>(EventResult.interrupt(value), object);
   }

   public static <T> CompoundEventResult<T> interruptTrue(T object) {
      return new CompoundEventResult<>(EventResult.interruptTrue(), object);
   }

   public static <T> CompoundEventResult<T> interruptDefault(T object) {
      return new CompoundEventResult<>(EventResult.interruptDefault(), object);
   }

   public static <T> CompoundEventResult<T> interruptFalse(T object) {
      return new CompoundEventResult<>(EventResult.interruptFalse(), object);
   }

   private CompoundEventResult(EventResult result, T object) {
      this.result = result;
      this.object = object;
   }

   @Override
   public boolean interruptsFurtherEvaluation() {
      return this.result.interruptsFurtherEvaluation();
   }

   @Override
   public Boolean value() {
      return this.result.value();
   }

   @Override
   public boolean isEmpty() {
      return this.result.isEmpty();
   }

   @Override
   public boolean isPresent() {
      return this.result.isPresent();
   }

   @Override
   public boolean isTrue() {
      return this.result.isTrue();
   }

   @Override
   public boolean isFalse() {
      return this.result.isFalse();
   }

   public EventResult result() {
      return this.result;
   }

   @Override
   public InteractionResult asMinecraft() {
      return this.result.asMinecraft();
   }

   public T object() {
      return this.object;
   }
}
