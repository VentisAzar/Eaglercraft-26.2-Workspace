package mezz.jei.common.input;

import com.google.common.base.MoreObjects;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import net.minecraft.client.input.MouseButtonEvent;

public class MouseUserInput extends UserInput {
   private final MouseButtonEvent event;
   private final boolean doubleClick;
   private final Key key;
   private final InputPhase phase;

   public MouseUserInput(MouseButtonEvent event, boolean doubleClick, InputPhase phase) {
      this.event = event;
      this.doubleClick = doubleClick;
      this.phase = phase;
      this.key = Type.MOUSE.getOrCreate(event.input());
   }

   @Override
   public Key getKey() {
      return this.key;
   }

   @Override
   public UserInput withMousePosition(double mouseX, double mouseY) {
      return new MouseUserInput(new MouseButtonEvent(mouseX, mouseY, this.event.buttonInfo()), this.doubleClick, this.phase);
   }

   @Override
   public double getMouseX() {
      return this.event.x();
   }

   @Override
   public double getMouseY() {
      return this.event.y();
   }

   @Override
   public InputPhase getPhase() {
      return this.phase;
   }

   @Override
   public int getModifiers() {
      return this.event.modifiers();
   }

   public MouseButtonEvent getInputWithModifiers() {
      return this.event;
   }

   @Override
   public boolean isAllowedChatCharacter() {
      return false;
   }

   @Override
   public boolean ifMouseEvent(UserInput.IMouseClickable handler) {
      return handler.mouseClicked(this.event, this.doubleClick);
   }

   @Override
   public String toString() {
      return MoreObjects.toStringHelper(this)
         .add("phase", this.phase)
         .add("key", KeyNameUtil.getKeyDisplayName(this.key).getString())
         .add("event", this.event)
         .add("doubleClick", this.doubleClick)
         .toString();
   }
}
