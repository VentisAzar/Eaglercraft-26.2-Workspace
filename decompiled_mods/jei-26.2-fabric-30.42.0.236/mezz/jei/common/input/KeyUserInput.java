package mezz.jei.common.input;

import com.google.common.base.MoreObjects;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.function.Predicate;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.InputWithModifiers.Modifiers;
import net.minecraft.util.StringUtil;

public class KeyUserInput extends UserInput {
   private final Key key;
   private final KeyEvent event;
   private final double mouseX;
   private final double mouseY;

   public KeyUserInput(KeyEvent event) {
      this(event, MouseUtil.getX(), MouseUtil.getY());
   }

   private KeyUserInput(KeyEvent event, double mouseX, double mouseY) {
      this.key = InputConstants.getKey(event);
      this.event = event;
      this.mouseX = mouseX;
      this.mouseY = mouseY;
   }

   @Override
   public UserInput withMousePosition(double mouseX, double mouseY) {
      return new KeyUserInput(this.event, mouseX, mouseY);
   }

   @Override
   public Key getKey() {
      return this.key;
   }

   @Override
   public double getMouseX() {
      return this.mouseX;
   }

   @Override
   public double getMouseY() {
      return this.mouseY;
   }

   @Override
   public InputPhase getPhase() {
      return InputPhase.PRESS;
   }

   @Override
   public @Modifiers int getModifiers() {
      return this.event.modifiers();
   }

   public KeyEvent getInputWithModifiers() {
      return this.event;
   }

   @Override
   public boolean isAllowedChatCharacter() {
      return StringUtil.isAllowedChatCharacter((char)this.key.getValue());
   }

   @Override
   public boolean ifKeyboardEvent(Predicate<KeyEvent> handler) {
      return handler.test(this.event);
   }

   @Override
   public String toString() {
      return MoreObjects.toStringHelper(this)
         .add("phase", this.getPhase())
         .add("key", KeyNameUtil.getKeyDisplayName(this.key).getString())
         .add("event", this.event)
         .add("mouse", String.format("%s, %s", this.mouseX, this.mouseY))
         .toString();
   }
}
