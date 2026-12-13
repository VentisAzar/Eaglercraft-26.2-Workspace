package dev.isxander.controlify.rumble;

import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.Validate;

public class ContinuousRumbleEffect implements RumbleEffect {
   private final Function<Integer, RumbleState> stateFunction;
   private final int priority;
   private final int timeout;
   private final int minTime;
   private int tick;
   private int age;
   private boolean stopped;
   private BooleanSupplier stopCondition;

   public ContinuousRumbleEffect(Function<Integer, RumbleState> stateFunction, int priority, int timeout, int minTime, BooleanSupplier stopCondition) {
      this.stateFunction = stateFunction;
      this.priority = priority;
      this.timeout = timeout;
      this.minTime = minTime;
      this.stopCondition = stopCondition;
   }

   @Override
   public void tick() {
      this.tick++;
      this.age++;
      if (this.stopCondition.getAsBoolean()) {
         this.stop();
      }
   }

   @Override
   public RumbleState currentState() {
      if (this.tick == 0) {
         throw new IllegalStateException("Effect hasn't ticked yet.");
      } else {
         return this.stateFunction.apply(this.tick - 1);
      }
   }

   public void stop() {
      this.stopped = true;
   }

   public void heartbeat() {
      this.age = 0;
   }

   @Override
   public int age() {
      return this.tick;
   }

   @Override
   public boolean isFinished() {
      return (this.stopped || this.timeout > 0 && this.age >= this.timeout) && this.tick >= this.minTime;
   }

   @Override
   public int priority() {
      return this.priority;
   }

   public static ContinuousRumbleEffect.Builder builder() {
      return new ContinuousRumbleEffect.Builder();
   }

   public static class Builder {
      private Function<Integer, RumbleState> stateFunction;
      private int priority;
      private int timeout = -1;
      private int minTime;
      private ContinuousRumbleEffect.Builder.InWorldProperties inWorldProperties;
      private BooleanSupplier stopCondition = () -> false;

      private Builder() {
      }

      public ContinuousRumbleEffect.Builder byTick(Function<Integer, RumbleState> stateFunction) {
         this.stateFunction = stateFunction;
         return this;
      }

      public ContinuousRumbleEffect.Builder constant(RumbleState state) {
         this.stateFunction = tick -> state;
         return this;
      }

      public ContinuousRumbleEffect.Builder constant(float strong, float weak) {
         return this.constant(new RumbleState(strong, weak));
      }

      public ContinuousRumbleEffect.Builder timeout(int timeoutTicks) {
         Validate.isTrue(timeoutTicks >= 0, "the timeout cannot be negative!", new Object[0]);
         this.timeout = timeoutTicks;
         return this;
      }

      public ContinuousRumbleEffect.Builder minTime(int minTimeTicks) {
         Validate.isTrue(minTimeTicks >= 0, "the minimum time cannot be negative!", new Object[0]);
         this.minTime = minTimeTicks;
         return this;
      }

      public ContinuousRumbleEffect.Builder priority(int priority) {
         this.priority = priority;
         return this;
      }

      public ContinuousRumbleEffect.Builder inWorld(
         Supplier<Vec3> sourceLocation, float min, float max, float effectRange, Function<Float, Float> fallofFunction
      ) {
         this.inWorldProperties = new ContinuousRumbleEffect.Builder.InWorldProperties(sourceLocation, min, max, effectRange, fallofFunction);
         this.stopCondition(() -> Minecraft.getInstance().getCameraEntity() == null);
         return this;
      }

      public ContinuousRumbleEffect.Builder stopCondition(BooleanSupplier stopCondition) {
         BooleanSupplier oldStopCondition = this.stopCondition;
         this.stopCondition = () -> stopCondition.getAsBoolean() || oldStopCondition.getAsBoolean();
         return this;
      }

      public ContinuousRumbleEffect build() {
         Validate.notNull(this.stateFunction, "stateFunction cannot be null!", new Object[0]);
         Validate.isTrue(this.minTime <= this.timeout || this.timeout == -1, "the minimum time cannot be greater than the timeout!", new Object[0]);
         Function<Integer, RumbleState> stateFunction = this.stateFunction;
         if (this.inWorldProperties != null) {
            stateFunction = this.inWorldProperties.modify(stateFunction);
         }

         return new ContinuousRumbleEffect(stateFunction, this.priority, this.timeout, this.minTime, this.stopCondition);
      }

      private record InWorldProperties(
         Supplier<Vec3> sourceLocation, float minMagnitude, float maxMagnitude, float effectRange, Function<Float, Float> fallofFunction
      ) {
         private Function<Integer, RumbleState> modify(Function<Integer, RumbleState> stateFunction) {
            return tick -> {
               if (Minecraft.getInstance().getCameraEntity() == null) {
                  return RumbleState.NONE;
               }

               float distanceSqr = (float)Minecraft.getInstance().getCameraEntity().distanceToSqr(this.sourceLocation.get());
               float normalizedDistance = Mth.clamp(distanceSqr / (this.effectRange * this.effectRange), 0.0F, 1.0F);
               float multiplier = Mth.lerp(this.fallofFunction.apply(1.0F - normalizedDistance), this.minMagnitude, this.maxMagnitude);
               return stateFunction.apply(tick).mul(multiplier);
            };
         }
      }
   }
}
