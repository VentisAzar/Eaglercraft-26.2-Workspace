package mezz.jei.gui.input;

import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import mezz.jei.common.input.IInternalKeyMappings;
import mezz.jei.common.input.UserInput;
import mezz.jei.common.util.ReflectionUtil;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.MouseButtonEvent;

public class ClientInputHandler {
   private final GuiInputController controller;
   private final IInternalKeyMappings keybindings;
   private final ReflectionUtil reflectionUtil = new ReflectionUtil();

   public ClientInputHandler(GuiInputController controller, IInternalKeyMappings keybindings) {
      this.controller = controller;
      this.keybindings = keybindings;
   }

   public void onGuiChanged() {
      this.controller.screenChanged();
   }

   public boolean onKeyboardKeyPressedPre(Screen screen, UserInput input) {
      return !(screen instanceof ChatScreen) && !input.is(this.keybindings.getFocusSearch()) && this.isContainerTextFieldFocused(screen)
         ? false
         : this.controller.keyPressed(screen, input);
   }

   public boolean onKeyboardKeyPressedPost(Screen screen, UserInput input) {
      return !(screen instanceof ChatScreen) && this.isContainerTextFieldFocused(screen) ? this.controller.keyPressed(screen, input) : false;
   }

   public boolean onKeyboardCharTypedPre(Screen screen, CharacterEvent event) {
      return !this.isContainerTextFieldFocused(screen) ? this.controller.charTyped(event) : false;
   }

   public void onKeyboardCharTypedPost(Screen screen, CharacterEvent event) {
      if (this.isContainerTextFieldFocused(screen)) {
         this.controller.charTyped(event);
      }
   }

   public boolean onGuiMouseClicked(Screen screen, UserInput input) {
      return this.controller.mousePressed(screen, input);
   }

   public boolean onGuiMouseReleased(Screen screen, UserInput input) {
      return this.controller.mouseReleased(screen, input);
   }

   public boolean onGuiMouseScroll(double mouseX, double mouseY, double scrollDeltaX, double scrollDeltaY) {
      return this.controller.mouseScrolled(mouseX, mouseY, scrollDeltaX, scrollDeltaY);
   }

   public boolean onGuiMouseDragged(Screen screen, MouseButtonEvent event, double dragX, double dragY) {
      Key input = Type.MOUSE.getOrCreate(event.button());
      return this.controller.mouseDragged(screen, event.x(), event.y(), input, dragX, dragY);
   }

   private boolean isContainerTextFieldFocused(Screen screen) {
      return this.reflectionUtil.getFieldWithClass(screen, EditBox.class).anyMatch(textField -> textField.isActive() && textField.isFocused());
   }
}
