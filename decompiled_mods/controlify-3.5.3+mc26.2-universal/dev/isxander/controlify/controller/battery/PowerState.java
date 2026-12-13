package dev.isxander.controlify.controller.battery;

public sealed interface PowerState permits PowerState.Depleting, PowerState.Charging, PowerState.Full, PowerState.WiredOnly, PowerState.Unknown {
   default int percent() {
      return -1;
   }

   record Charging(int percent) implements PowerState {
   }

   record Depleting(int percent) implements PowerState {
   }

   record Full() implements PowerState {
      @Override
      public int percent() {
         return 100;
      }
   }

   record Unknown() implements PowerState {
   }

   record WiredOnly() implements PowerState {
   }
}
