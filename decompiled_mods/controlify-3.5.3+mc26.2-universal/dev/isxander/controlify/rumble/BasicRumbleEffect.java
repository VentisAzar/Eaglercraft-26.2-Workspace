package dev.isxander.controlify.rumble;

import dev.isxander.controlify.utils.MinecraftUtil;
import java.util.Arrays;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import net.minecraft.client.gui.screens.Screen;
import org.apache.commons.lang3.Validate;

public final class BasicRumbleEffect implements RumbleEffect {
   private final RumbleState[] keyframes;
   private int tick = 0;
   private boolean finished;
   private int priority = 0;
   private BooleanSupplier earlyFinishCondition = () -> false;

   public BasicRumbleEffect(RumbleState[] keyframes) {
      this.keyframes = keyframes;
   }

   @Override
   public void tick() {
      this.tick++;
      if (this.tick >= this.keyframes.length || this.earlyFinishCondition.getAsBoolean()) {
         this.finished = true;
      }
   }

   @Override
   public RumbleState currentState() {
      if (this.tick == 0) {
         throw new IllegalStateException("Effect hasn't ticked yet.");
      } else {
         return this.keyframes[this.tick - 1];
      }
   }

   @Override
   public int age() {
      return this.tick;
   }

   @Override
   public boolean isFinished() {
      return this.finished;
   }

   @Override
   public int priority() {
      return this.priority;
   }

   public BasicRumbleEffect prioritised(int priority) {
      this.priority = priority;
      return this;
   }

   public RumbleState[] states() {
      return this.keyframes;
   }

   public BasicRumbleEffect earlyFinish(BooleanSupplier condition) {
      BooleanSupplier current = this.earlyFinishCondition;
      this.earlyFinishCondition = () -> current.getAsBoolean() || condition.getAsBoolean();
      return this;
   }

   @Override
   public boolean equals(Object obj) {
      if (obj == this) {
         return true;
      } else if (obj != null && obj.getClass() == this.getClass()) {
         BasicRumbleEffect that = (BasicRumbleEffect)obj;
         return Arrays.equals(this.states(), that.states()) && this.priority() == that.priority();
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(Arrays.hashCode(this.states()), this.priority());
   }

   @Override
   public String toString() {
      return "RumbleEffect[states=" + Arrays.toString(this.states()) + ",priority=" + this.priority() + "]";
   }

   public BasicRumbleEffect seq(BasicRumbleEffect other) {
      return seq(this, other);
   }

   public BasicRumbleEffect repeat(int count) {
      Validate.isTrue(count > 0, "count must be greater than 0", new Object[0]);
      if (count == 1) {
         return this;
      }

      BasicRumbleEffect effect = this;

      for (int i = 0; i < count - 1; i++) {
         effect = seq(effect, this);
      }

      return effect;
   }

   public static BasicRumbleEffect byTick(Function<Integer, RumbleState> stateFunction, int durationTicks) {
      RumbleState[] states = new RumbleState[durationTicks];

      for (int i = 0; i < durationTicks; i++) {
         states[i] = stateFunction.apply(i);
      }

      return new BasicRumbleEffect(states);
   }

   public static BasicRumbleEffect byTime(Function<Float, RumbleState> stateFunction, int durationTicks) {
      return byTick(tick -> stateFunction.apply((float)tick.intValue() / durationTicks), durationTicks);
   }

   public static BasicRumbleEffect constant(float strong, float weak, int durationTicks) {
      return byTick(tick -> new RumbleState(strong, weak), durationTicks);
   }

   public static BasicRumbleEffect empty(int durationTicks) {
      return byTick(tick -> new RumbleState(0.0F, 0.0F), durationTicks);
   }

   public static BasicRumbleEffect seq(BasicRumbleEffect... effects) {
      RumbleState[] states = Arrays.stream(effects).flatMap(effect -> Arrays.stream(effect.states())).toArray(RumbleState[]::new);
      return new BasicRumbleEffect(states);
   }

   public static BooleanSupplier finishOnScreenChange() {
      Screen screen = MinecraftUtil.getScreen();
      return () -> screen != MinecraftUtil.getScreen();
   }
}
