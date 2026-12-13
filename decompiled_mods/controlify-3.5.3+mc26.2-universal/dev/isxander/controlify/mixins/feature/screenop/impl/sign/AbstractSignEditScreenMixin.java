package dev.isxander.controlify.mixins.feature.screenop.impl.sign;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Definitions;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.isxander.controlify.api.ControlifyApi;
import dev.isxander.controlify.screenop.ScreenProcessor;
import dev.isxander.controlify.screenop.ScreenProcessorProvider;
import dev.isxander.controlify.screenop.compat.vanilla.AbstractSignEditScreenProcessor;
import dev.isxander.controlify.screenop.keyboard.KeyboardLayouts;
import dev.isxander.controlify.screenop.keyboard.KeyboardWidget;
import dev.isxander.controlify.screenop.keyboard.MixinInputTarget;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.font.TextFieldHelper;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractSignEditScreen.class)
public abstract class AbstractSignEditScreenMixin extends Screen implements ScreenProcessorProvider, MixinInputTarget {
   @Shadow
   @Nullable
   private TextFieldHelper signField;
   @Shadow
   @Final
   private String[] messages;
   @Shadow
   private int line;
   @Shadow
   @Final
   protected SignBlockEntity sign;
   @Unique
   protected KeyboardWidget keyboard;
   @Unique
   private final AbstractSignEditScreenProcessor screenProcessor = new AbstractSignEditScreenProcessor((AbstractSignEditScreen)this, direction -> {
      this.line = this.line + direction & 3;
      this.signField.setCursorToEnd();
   }, () -> this.sign, () -> this.keyboard);

   @Shadow
   protected abstract void onDone();

   protected AbstractSignEditScreenMixin(Component title) {
      super(title);
   }

   @Inject(method = "init", at = @At("HEAD"))
   private void addKeyboard(CallbackInfo ci) {
      ControlifyApi.get()
         .getCurrentController()
         .ifPresent(
            c -> {
               if (ControlifyApi.get().currentInputMode().isController() || this.keyboard != null) {
                  if (c.settings().generic.keyboard.showOnScreenKeyboard) {
                     int keyboardHeight = (int)(this.height * 0.5F);
                     this.addRenderableWidget(
                        this.keyboard = new KeyboardWidget(0, this.height - keyboardHeight, this.width, keyboardHeight, KeyboardLayouts.simple(), this)
                     );
                  }
               }
            }
         );
   }

   @WrapOperation(
      method = "init",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/screens/inventory/AbstractSignEditScreen;addRenderableWidget(Lnet/minecraft/client/gui/components/events/GuiEventListener;)Lnet/minecraft/client/gui/components/events/GuiEventListener;"
      )
   )
   private GuiEventListener shouldAddDoneButton(AbstractSignEditScreen instance, GuiEventListener guiEventListener, Operation<GuiEventListener> original) {
      return this.keyboard == null ? (GuiEventListener)original.call(new Object[]{instance, guiEventListener}) : null;
   }

   @WrapWithCondition(method = "extractRenderState", at = @At("MIXINEXTRAS:EXPRESSION"))
   @Definitions(
      {
            @Definition(
               id = "centeredText",
               method = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;centeredText(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)V"
            ),
            @Definition(
               id = "title",
               field = "Lnet/minecraft/client/gui/screens/inventory/AbstractSignEditScreen;title:Lnet/minecraft/network/chat/Component;"
            )
      }
   )
   @Expression("?.centeredText(?, this.title, ?, ?, ?)")
   private boolean preventDrawingTitle(GuiGraphicsExtractor instance, Font font, Component text, int x, int y, int color) {
      return this.keyboard == null;
   }

   @Override
   public boolean controlify$supportsCharInput() {
      return true;
   }

   @Override
   public boolean controlify$acceptChar(char ch, int modifiers) {
      return this.signField == null ? false : this.signField.charTyped(new CharacterEvent(ch));
   }

   @Override
   public boolean controlify$supportsKeyCodeInput() {
      return true;
   }

   @Override
   public boolean controlify$acceptKeyCode(int keycode, int scancode, int modifiers) {
      if (keycode == 257) {
         this.onDone();
         return true;
      } else {
         return this.signField == null ? false : this.signField.keyPressed(new KeyEvent(keycode, scancode, modifiers));
      }
   }

   @Override
   public boolean controlify$supportsCopying() {
      return true;
   }

   @Override
   public boolean controlify$copy() {
      if (this.signField == null) {
         return false;
      }

      this.minecraft.keyboardHandler.setClipboard(this.messages[this.line]);
      return true;
   }

   @Override
   public boolean controlify$supportsCursorMovement() {
      return true;
   }

   @Override
   public boolean controlify$moveCursor(int amount) {
      if (this.signField == null) {
         return false;
      }

      this.signField.moveByChars(amount);
      return true;
   }

   @Override
   public ScreenProcessor<?> screenProcessor() {
      return this.screenProcessor;
   }
}
