package dev.isxander.controlify.mixins.feature.screenop.impl.chat;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Definitions;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.isxander.controlify.api.ControlifyApi;
import dev.isxander.controlify.screenop.ScreenProcessorProvider;
import dev.isxander.controlify.screenop.compat.vanilla.ChatScreenProcessor;
import dev.isxander.controlify.screenop.keyboard.ChatKeyboardDucky;
import dev.isxander.controlify.screenop.keyboard.KeyboardLayouts;
import dev.isxander.controlify.screenop.keyboard.KeyboardWidget;
import dev.isxander.controlify.screenop.keyboard.MixinInputTarget;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin extends Screen implements ScreenProcessorProvider, MixinInputTarget, ChatKeyboardDucky {
   @Shadow
   protected EditBox input;
   @Shadow
   private CommandSuggestions commandSuggestions;
   @Unique
   private KeyboardWidget keyboard;
   @Unique
   private float shiftChatAmt = 0.0F;
   @Unique
   private final ChatScreenProcessor screenProcessor = new ChatScreenProcessor(
      (ChatScreen)this, () -> this.input, () -> this.keyboard, () -> (ChatScreenProcessor.CmdSuggestionsController)this.commandSuggestions
   );

   protected ChatScreenMixin(Component title) {
      super(title);
   }

   @Inject(method = "init", at = @At("HEAD"))
   private void addKeyboard(CallbackInfo ci) {
      this.shiftChatAmt = 0.0F;
      ControlifyApi.get()
         .getCurrentController()
         .ifPresent(
            c -> {
               if (ControlifyApi.get().currentInputMode().isController() || this.keyboard != null) {
                  if (c.settings().generic.keyboard.showOnScreenKeyboard) {
                     this.shiftChatAmt = 0.5F;
                     int keyboardHeight = (int)(this.height * this.shiftChatAmt);
                     this.addRenderableWidget(
                        this.keyboard = new KeyboardWidget(0, this.height - keyboardHeight, this.width, keyboardHeight, KeyboardLayouts.full(), this)
                     );
                  }
               }
            }
         );
   }

   @ModifyArg(
      method = "setInitialFocus",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/screens/ChatScreen;setInitialFocus(Lnet/minecraft/client/gui/components/events/GuiEventListener;)V"
      )
   )
   private GuiEventListener modifyInitialFocus(GuiEventListener editBox) {
      if (this.keyboard != null) {
         editBox.setFocused(true);
         return this.keyboard;
      } else {
         return editBox;
      }
   }

   @ModifyExpressionValue(method = "init", at = @At("MIXINEXTRAS:EXPRESSION"))
   @Definitions(
      {
            @Definition(id = "height", field = "Lnet/minecraft/client/gui/screens/ChatScreen;height:I"),
            @Definition(id = "width", field = "Lnet/minecraft/client/gui/screens/ChatScreen;width:I")
      }
   )
   @Expression("new ?(?, ?, 4, @(this.height - 12), this.width - 4, 12, ?)")
   private int modifyInputBoxY(int y) {
      return this.height - (int)(this.height * this.shiftChatAmt) - 12;
   }

   @ModifyExpressionValue(method = "extractRenderState", at = @At("MIXINEXTRAS:EXPRESSION"))
   @Definitions(
      {
            @Definition(id = "fill", method = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(IIIII)V"),
            @Definition(id = "height", field = "Lnet/minecraft/client/gui/screens/ChatScreen;height:I"),
            @Definition(id = "width", field = "Lnet/minecraft/client/gui/screens/ChatScreen;width:I")
      }
   )
   @Expression("?.fill(2, @(this.height - 14), this.width - 2, this.height - 2, ?)")
   private int modifyInputBoxBackgroundTop(int y) {
      return this.input.getY() - 2;
   }

   @ModifyExpressionValue(method = "extractRenderState", at = @At("MIXINEXTRAS:EXPRESSION"))
   @Definitions(
      {
            @Definition(id = "fill", method = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(IIIII)V"),
            @Definition(id = "height", field = "Lnet/minecraft/client/gui/screens/ChatScreen;height:I"),
            @Definition(id = "width", field = "Lnet/minecraft/client/gui/screens/ChatScreen;width:I")
      }
   )
   @Expression("?.fill(2, this.height - 14, this.width - 2, @(this.height - 2), ?)")
   private int modifyInputBoxBackgroundBottom(int y) {
      return this.input.getBottom() - 2;
   }

   @ModifyExpressionValue(method = "init", at = @At("MIXINEXTRAS:EXPRESSION"))
   @Definition(id = "CommandSuggestions", type = CommandSuggestions.class)
   @Expression("new CommandSuggestions(?, ?, ?, ?, ?, ?, ?, @(10), ?, ?)")
   private int modifyMaxSuggestionCount(int count) {
      return this.shiftChatAmt > 0.0F ? 8 : count;
   }

   @Override
   public float controlify$keyboardShiftAmount() {
      return this.shiftChatAmt;
   }

   @Override
   public boolean controlify$supportsCharInput() {
      return true;
   }

   @Override
   public boolean controlify$acceptChar(char ch, int modifiers) {
      this.input.charTyped(new CharacterEvent(ch));
      return true;
   }

   @Override
   public boolean controlify$supportsKeyCodeInput() {
      return true;
   }

   @Override
   public boolean controlify$acceptKeyCode(int keycode, int scancode, int modifiers) {
      boolean bypassInput = List.of(257, 256).contains(keycode);
      Predicate<GuiEventListener> keyPress = listener -> listener.keyPressed(new KeyEvent(keycode, scancode, modifiers));
      return bypassInput ? keyPress.test((ChatScreen)this) : keyPress.test(this.input);
   }

   @Override
   public boolean controlify$supportsCopying() {
      return true;
   }

   @Override
   public boolean controlify$copy() {
      this.minecraft.keyboardHandler.setClipboard(this.input.getValue());
      return true;
   }

   @Override
   public boolean controlify$supportsCursorMovement() {
      return true;
   }

   @Override
   public boolean controlify$moveCursor(int amount) {
      this.input.moveCursor(amount, false);
      return true;
   }

   public ChatScreenProcessor screenProcessor() {
      return this.screenProcessor;
   }
}
