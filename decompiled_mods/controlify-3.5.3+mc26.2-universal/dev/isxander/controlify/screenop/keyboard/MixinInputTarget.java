package dev.isxander.controlify.screenop.keyboard;

public interface MixinInputTarget extends InputTarget {
   default boolean controlify$supportsCharInput() {
      return false;
   }

   default boolean controlify$acceptChar(char ch, int modifiers) {
      return false;
   }

   default boolean controlify$supportsKeyCodeInput() {
      return false;
   }

   default boolean controlify$acceptKeyCode(int keycode, int scancode, int modifiers) {
      return false;
   }

   default boolean controlify$supportsCopying() {
      return false;
   }

   default boolean controlify$copy() {
      return false;
   }

   default boolean controlify$supportsCursorMovement() {
      return false;
   }

   default boolean controlify$moveCursor(int amount) {
      return false;
   }

   @Override
   default boolean supportsCharInput() {
      return this.controlify$supportsCharInput();
   }

   @Override
   default boolean acceptChar(char ch, int modifiers) {
      return this.controlify$acceptChar(ch, modifiers);
   }

   @Override
   default boolean supportsKeyCodeInput() {
      return this.controlify$supportsKeyCodeInput();
   }

   @Override
   default boolean acceptKeyCode(int keycode, int scancode, int modifiers) {
      return this.controlify$acceptKeyCode(keycode, scancode, modifiers);
   }

   @Override
   default boolean supportsCopying() {
      return this.controlify$supportsCopying();
   }

   @Override
   default boolean copy() {
      return this.controlify$copy();
   }

   @Override
   default boolean supportsCursorMovement() {
      return this.controlify$supportsCursorMovement();
   }

   @Override
   default boolean moveCursor(int amount) {
      return this.controlify$moveCursor(amount);
   }
}
