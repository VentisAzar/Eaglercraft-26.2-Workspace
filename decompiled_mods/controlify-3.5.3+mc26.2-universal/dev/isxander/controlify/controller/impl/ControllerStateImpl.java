package dev.isxander.controlify.controller.impl;

import com.google.common.base.Joiner;
import com.google.common.base.Joiner.MapJoiner;
import dev.isxander.controlify.controller.input.HatState;
import dev.isxander.controlify.controller.input.ModifiableControllerState;
import it.unimi.dsi.fastutil.objects.Object2BooleanArrayMap;
import it.unimi.dsi.fastutil.objects.Object2FloatArrayMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.resources.Identifier;

public class ControllerStateImpl implements ModifiableControllerState {
   private final Map<Identifier, Boolean> buttons = new Object2BooleanArrayMap();
   private final Map<Identifier, Float> axes = new Object2FloatArrayMap();
   private final Map<Identifier, Float> restingAxes = new Object2FloatArrayMap();
   private final Map<Identifier, HatState> hats = new Object2ObjectArrayMap();

   @Override
   public boolean isButtonDown(Identifier button) {
      return this.buttons.getOrDefault(button, false);
   }

   @Override
   public Set<Identifier> getButtons() {
      return this.buttons.keySet();
   }

   @Override
   public float getAxisState(Identifier axis) {
      return this.axes.getOrDefault(axis, 0.0F);
   }

   @Override
   public Set<Identifier> getAxes() {
      return this.axes.keySet();
   }

   @Override
   public float getAxisResting(Identifier axis) {
      return this.restingAxes.getOrDefault(axis, 0.0F);
   }

   @Override
   public HatState getHatState(Identifier hat) {
      return this.hats.getOrDefault(hat, HatState.CENTERED);
   }

   @Override
   public Set<Identifier> getHats() {
      return this.hats.keySet();
   }

   @Override
   public void setButton(Identifier button, boolean value) {
      this.buttons.put(button, value);
   }

   @Override
   public void setAxis(Identifier axis, float value) {
      this.axes.put(axis, value);
   }

   public void setRestingAxis(Identifier axis, float value) {
      if (!this.axes.containsKey(axis)) {
         throw new IllegalArgumentException("Cannot set resting axis for axis that doesn't exist");
      }

      this.restingAxes.put(axis, value);
   }

   @Override
   public void setHat(Identifier hat, HatState value) {
      this.hats.put(hat, value);
   }

   @Override
   public void clearState() {
      this.buttons.clear();
      this.axes.clear();
      this.restingAxes.clear();
      this.hats.clear();
   }

   public String toDebugString() {
      MapJoiner joiner = Joiner.on(",").withKeyValueSeparator("=");
      return "ControllerState{axes:%s,buttons:%s,hats:%s}".formatted(joiner.join(this.axes), joiner.join(this.buttons), joiner.join(this.hats));
   }
}
