package dev.isxander.controlify.controller.input.mapping;

import com.mojang.serialization.Codec;
import dev.isxander.controlify.controller.input.ControllerState;
import dev.isxander.controlify.controller.input.HatState;
import dev.isxander.controlify.controller.input.ModifiableControllerState;
import dev.isxander.controlify.utils.MthExt;
import net.minecraft.resources.Identifier;

public sealed interface MappingEntry permits MappingEntry.FromButton, MappingEntry.FromAxis, MappingEntry.FromHat, MappingEntry.FromNothing {
   void apply(ControllerState oldState, ModifiableControllerState newState);

   MapType inputType();

   MapType outputType();

   static Codec<MappingEntry> codec() {
      return MappingEntryCodecs.CODEC;
   }

   sealed interface FromAxis extends MappingEntry permits MappingEntry.FromAxis.ToButton, MappingEntry.FromAxis.ToAxis, MappingEntry.FromAxis.ToHat {
      record ToAxis(Identifier from, Identifier to, float minIn, float minOut, float maxIn, float maxOut, MapType inputType, MapType outputType)
         implements MappingEntry.FromAxis {
         public ToAxis(Identifier from, Identifier to, float minIn, float minOut, float maxIn, float maxOut) {
            this(from, to, minIn, minOut, maxIn, maxOut, MapType.AXIS, MapType.AXIS);
         }

         @Override
         public void apply(ControllerState oldState, ModifiableControllerState newState) {
            float oldVal = oldState.getAxisState(this.from);
            float newVal = MthExt.remap(oldVal, this.minIn, this.maxIn, this.minOut, this.maxOut);
            newState.setAxis(this.to, newVal);
         }
      }

      record ToButton(Identifier from, Identifier to, float threshold, MapType inputType, MapType outputType) implements MappingEntry.FromAxis {
         public ToButton(Identifier from, Identifier to, float threshold) {
            this(from, to, threshold, MapType.AXIS, MapType.BUTTON);
         }

         @Override
         public void apply(ControllerState oldState, ModifiableControllerState newState) {
            newState.setButton(this.to, oldState.getAxisState(this.from) >= this.threshold);
         }
      }

      record ToHat(Identifier from, Identifier to, float threshold, HatState targetState, MapType inputType, MapType outputType)
         implements MappingEntry.FromAxis {
         public ToHat(Identifier from, Identifier to, float threshold, HatState targetState) {
            this(from, to, threshold, targetState, MapType.AXIS, MapType.HAT);
         }

         @Override
         public void apply(ControllerState oldState, ModifiableControllerState newState) {
            float oldVal = oldState.getAxisState(this.from);
            newState.setHat(this.to, oldVal >= this.threshold ? this.targetState : HatState.CENTERED);
         }
      }
   }

   sealed interface FromButton extends MappingEntry permits MappingEntry.FromButton.ToButton, MappingEntry.FromButton.ToAxis, MappingEntry.FromButton.ToHat {
      record ToAxis(Identifier from, Identifier to, float offState, float onState, MapType inputType, MapType outputType) implements MappingEntry.FromButton {
         public ToAxis(Identifier from, Identifier to, float offState, float onState) {
            this(from, to, offState, onState, MapType.BUTTON, MapType.AXIS);
         }

         @Override
         public void apply(ControllerState oldState, ModifiableControllerState newState) {
            newState.setAxis(this.to, oldState.isButtonDown(this.from) ? this.onState : this.offState);
         }
      }

      record ToButton(Identifier from, Identifier to, boolean invert, MapType inputType, MapType outputType) implements MappingEntry.FromButton {
         public ToButton(Identifier from, Identifier to, boolean invert) {
            this(from, to, invert, MapType.BUTTON, MapType.BUTTON);
         }

         @Override
         public void apply(ControllerState oldState, ModifiableControllerState newState) {
            boolean fromState = oldState.isButtonDown(this.from);
            if (this.invert()) {
               fromState = !fromState;
            }

            newState.setButton(this.to, fromState);
         }
      }

      record ToHat(Identifier from, Identifier to, HatState offState, HatState onState, MapType inputType, MapType outputType)
         implements MappingEntry.FromButton {
         public ToHat(Identifier from, Identifier to, HatState offState, HatState onState) {
            this(from, to, offState, onState, MapType.BUTTON, MapType.HAT);
         }

         @Override
         public void apply(ControllerState oldState, ModifiableControllerState newState) {
            newState.setHat(this.to, oldState.isButtonDown(this.from) ? this.onState : this.offState);
         }
      }
   }

   sealed interface FromHat extends MappingEntry permits MappingEntry.FromHat.ToButton, MappingEntry.FromHat.ToAxis, MappingEntry.FromHat.ToHat {
      record ToAxis(Identifier from, Identifier to, HatState targetState, float onState, float offState, MapType inputType, MapType outputType)
         implements MappingEntry.FromHat {
         public ToAxis(Identifier from, Identifier to, HatState targetState, float onState, float offState) {
            this(from, to, targetState, onState, offState, MapType.HAT, MapType.AXIS);
         }

         @Override
         public void apply(ControllerState oldState, ModifiableControllerState newState) {
            newState.setAxis(this.to, oldState.getHatState(this.from) == this.targetState ? this.onState : this.offState);
         }
      }

      record ToButton(Identifier from, Identifier to, HatState targetState, MapType inputType, MapType outputType) implements MappingEntry.FromHat {
         public ToButton(Identifier from, Identifier to, HatState targetState) {
            this(from, to, targetState, MapType.HAT, MapType.BUTTON);
         }

         @Override
         public void apply(ControllerState oldState, ModifiableControllerState newState) {
            newState.setButton(this.to, oldState.getHatState(this.from) == this.targetState);
         }
      }

      record ToHat(Identifier from, Identifier to, MapType inputType, MapType outputType) implements MappingEntry.FromHat {
         public ToHat(Identifier from, Identifier to) {
            this(from, to, MapType.HAT, MapType.HAT);
         }

         @Override
         public void apply(ControllerState oldState, ModifiableControllerState newState) {
            newState.setHat(this.to, oldState.getHatState(this.from));
         }
      }
   }

   sealed interface FromNothing extends MappingEntry permits MappingEntry.FromNothing.ToButton, MappingEntry.FromNothing.ToAxis, MappingEntry.FromNothing.ToHat {
      record ToAxis(Identifier to, float state, MapType inputType, MapType outputType) implements MappingEntry.FromNothing {
         public ToAxis(Identifier to, float state) {
            this(to, state, MapType.NOTHING, MapType.AXIS);
         }

         @Override
         public void apply(ControllerState oldState, ModifiableControllerState newState) {
            newState.setAxis(this.to, this.state);
         }
      }

      record ToButton(Identifier to, boolean state, MapType inputType, MapType outputType) implements MappingEntry.FromNothing {
         public ToButton(Identifier to, boolean state) {
            this(to, state, MapType.NOTHING, MapType.BUTTON);
         }

         @Override
         public void apply(ControllerState oldState, ModifiableControllerState newState) {
            newState.setButton(this.to, this.state);
         }
      }

      record ToHat(Identifier to, MapType inputType, MapType outputType) implements MappingEntry.FromNothing {
         public ToHat(Identifier to) {
            this(to, MapType.NOTHING, MapType.HAT);
         }

         @Override
         public void apply(ControllerState oldState, ModifiableControllerState newState) {
            newState.setHat(this.to, HatState.CENTERED);
         }
      }
   }
}
