package dev.isxander.controlify.screenop.keyboard;

public sealed interface ComponentKeyboardBehaviour
   permits ComponentKeyboardBehaviour.Undefined,
   ComponentKeyboardBehaviour.DoNothing,
   ComponentKeyboardBehaviour.Handled {
   ComponentKeyboardBehaviour.Undefined UNDEFINED = new ComponentKeyboardBehaviour.Undefined();

   record DoNothing() implements ComponentKeyboardBehaviour {
   }

   record Handled(KeyboardLayoutWithId layout, InputTarget inputTarget, KeyboardOverlayScreen.KeyboardPositioner positioner)
      implements ComponentKeyboardBehaviour {
   }

   record Undefined() implements ComponentKeyboardBehaviour {
   }
}
