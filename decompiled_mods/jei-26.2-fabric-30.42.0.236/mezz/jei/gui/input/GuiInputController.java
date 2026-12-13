package mezz.jei.gui.input;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import mezz.jei.common.config.DebugConfig;
import mezz.jei.common.input.IInternalKeyMappings;
import mezz.jei.common.input.UserInput;
import mezz.jei.common.input.interaction.ConsumedInput;
import mezz.jei.common.input.interaction.IInputInteraction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jspecify.annotations.Nullable;

public final class GuiInputController {
   private static final Logger LOGGER = LogManager.getLogger();
   private final GuiInputScene scene;
   private final InputCommands commands;
   private final ITextInputHandler editor;
   private final IInternalKeyMappings keys;
   private final Map<Key, GuiInputController.MouseCapture> captures = new HashMap<>();
   private int screenChangeCount;

   public GuiInputController(GuiInputScene scene, InputCommands commands, ITextInputHandler editor, IInternalKeyMappings keys) {
      this.scene = scene;
      this.commands = commands;
      this.editor = editor;
      this.keys = keys;
   }

   public boolean keyPressed(Screen screen, UserInput input) {
      return this.scene.dispatch(input.getMouseX(), input.getMouseY(), () -> {
         int initialScreenChangeCount = this.screenChangeCount;
         Optional<IInputInteraction> action = this.resolve(screen, input);
         if (!this.isScreenUnchanged(screen, initialScreenChangeCount)) {
            action.ifPresent(IInputInteraction::cancel);
            return true;
         } else {
            action.ifPresent(interaction -> interaction.complete(input));
            return action.isPresent();
         }
      });
   }

   public boolean mousePressed(Screen screen, UserInput input) {
      GuiInputController.MouseCapture previous = this.captures.get(input.getKey());
      if (previous != null && previous.keepsCaptureOnRepeatedPress()) {
         return true;
      }

      this.cancel(input.getKey());
      return this.scene.dispatch(input.getMouseX(), input.getMouseY(), () -> {
         InputArea target = this.scene.getTarget(input.getMouseX(), input.getMouseY()).orElse(null);
         int initialScreenChangeCount = this.screenChangeCount;
         IInputInteraction interaction = this.resolve(screen, input).orElse(null);
         IInputInteraction ingredientDrag = null;
         if (this.isScreenUnchanged(screen, initialScreenChangeCount) && input.is(this.keys.getLeftClick())) {
            ingredientDrag = this.scene.startDrag(screen, input).orElse(null);
         }

         if (interaction == null && ingredientDrag == null && target != null && target.blocksUnhandledMouseInput()) {
            interaction = ConsumedInput.INSTANCE;
         }

         if (interaction == null && ingredientDrag == null) {
            return false;
         }

         GuiInputController.MouseCapture capture = new GuiInputController.MouseCapture(screen, interaction, ingredientDrag);
         if (this.isScreenUnchanged(screen, initialScreenChangeCount)) {
            this.captures.put(input.getKey(), capture);
         } else {
            capture.cancel();
         }

         return true;
      });
   }

   private Optional<IInputInteraction> resolve(Screen screen, UserInput input) {
      InputArea target = this.scene.getTarget(input.getMouseX(), input.getMouseY()).orElse(null);
      if (DebugConfig.isDebugInputsEnabled()) {
         String targetName = "none";
         if (target != null) {
            targetName = target.name();
         }

         LOGGER.debug("JEI input {} targeting {}", input, targetName);
      }

      boolean editing = input.isKeyboardInput() && this.editor.hasKeyboardFocus();
      if (editing) {
         Optional<IInputInteraction> edit = this.editor.beginInput(screen, input, this.keys);
         if (edit.isPresent()) {
            return edit;
         }
      }

      if (target != null) {
         if (!editing || target.area() != this.editor) {
            Optional<IInputInteraction> control = target.controls().beginInput(screen, input, this.keys);
            if (control.isPresent()) {
               return control;
            }
         }

         Optional<IInputInteraction> shortcut = target.commands().resolve(screen, input, true);
         if (shortcut.isPresent()) {
            return shortcut;
         }
      }

      Optional<IInputInteraction> global = this.commands.resolve(screen, input, false);
      if (global.isPresent()) {
         return global;
      }

      for (InputArea inputArea : this.scene.getInputAreas()) {
         if (inputArea != target) {
            Optional<IInputInteraction> shortcut = inputArea.commands().resolve(screen, input, false);
            if (shortcut.isPresent()) {
               return shortcut;
            }
         }
      }

      return Optional.empty();
   }

   public boolean mouseReleased(Screen screen, UserInput input) {
      GuiInputController.MouseCapture capture = this.captures.remove(input.getKey());
      if (capture != null && capture.screen() != screen) {
         capture.cancel();
         return true;
      }

      InputArea target = this.scene.getTarget(input.getMouseX(), input.getMouseY()).orElse(null);
      if (target == null || target.area() != this.editor) {
         this.editor.clearFocus();
      }

      if (capture == null) {
         return false;
      }

      int initialScreenChangeCount = this.screenChangeCount;
      if (capture.interaction() != null) {
         capture.interaction().complete(input);
      }

      if (capture.ingredientDrag() != null) {
         if (this.isScreenUnchanged(screen, initialScreenChangeCount)) {
            capture.ingredientDrag().complete(input);
         } else {
            capture.ingredientDrag().cancel();
         }
      }

      return true;
   }

   public boolean mouseDragged(Screen screen, double mouseX, double mouseY, Key button, double dragX, double dragY) {
      GuiInputController.MouseCapture capture = this.captures.get(button);
      if (capture == null) {
         return this.scene.dragApiHandlers(mouseX, mouseY, button, dragX, dragY);
      }

      if (capture.screen() != screen) {
         this.cancel(button);
         return true;
      }

      int initialScreenChangeCount = this.screenChangeCount;
      if (capture.interaction() != null) {
         capture.interaction().drag(mouseX, mouseY, button, dragX, dragY);
      }

      if (capture.ingredientDrag() != null && this.isScreenUnchanged(screen, initialScreenChangeCount)) {
         capture.ingredientDrag().drag(mouseX, mouseY, button, dragX, dragY);
      }

      if (this.isScreenUnchanged(screen, initialScreenChangeCount) && !capture.capturesMouseMovement()) {
         this.scene.dragApiHandlers(mouseX, mouseY, button, dragX, dragY);
      }

      return true;
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
      return this.scene.dispatch(mouseX, mouseY, () -> {
         InputArea target = this.scene.getTarget(mouseX, mouseY).orElse(null);
         return target == null ? false : target.controls().scroll(mouseX, mouseY, scrollX, scrollY) || target.blocksUnhandledMouseInput();
      });
   }

   public boolean charTyped(CharacterEvent event) {
      return this.editor.hasKeyboardFocus() && this.editor.onCharTyped(event);
   }

   public void screenChanged() {
      this.screenChangeCount++;
      List<GuiInputController.MouseCapture> pending = List.copyOf(this.captures.values());
      this.captures.clear();
      pending.forEach(GuiInputController.MouseCapture::cancel);
      this.editor.clearFocus();
      this.scene.resetInput();
   }

   private boolean isScreenUnchanged(Screen screen, int initialScreenChangeCount) {
      return this.screenChangeCount == initialScreenChangeCount && Minecraft.getInstance().gui.screen() == screen;
   }

   private void cancel(Key button) {
      GuiInputController.MouseCapture capture = this.captures.remove(button);
      if (capture != null) {
         capture.cancel();
      }
   }

   private record MouseCapture(Screen screen, @Nullable IInputInteraction interaction, @Nullable IInputInteraction ingredientDrag) {
      private void cancel() {
         if (this.interaction != null) {
            this.interaction.cancel();
         }

         if (this.ingredientDrag != null) {
            this.ingredientDrag.cancel();
         }
      }

      private boolean capturesMouseMovement() {
         return this.interaction != null && this.interaction.capturesMouseMovement()
            || this.ingredientDrag != null && this.ingredientDrag.capturesMouseMovement();
      }

      private boolean keepsCaptureOnRepeatedPress() {
         return this.interaction != null && this.interaction.keepsCaptureOnRepeatedPress()
            || this.ingredientDrag != null && this.ingredientDrag.keepsCaptureOnRepeatedPress();
      }
   }
}
