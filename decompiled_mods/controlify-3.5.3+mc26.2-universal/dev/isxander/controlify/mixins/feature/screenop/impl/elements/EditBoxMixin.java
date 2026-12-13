package dev.isxander.controlify.mixins.feature.screenop.impl.elements;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import dev.isxander.controlify.api.ControlifyApi;
import dev.isxander.controlify.bindings.ControlifyBindings;
import dev.isxander.controlify.screenop.ComponentProcessor;
import dev.isxander.controlify.screenop.ComponentProcessorProvider;
import dev.isxander.controlify.screenop.compat.vanilla.EditBoxComponentProcessor;
import dev.isxander.controlify.screenop.keyboard.CommonKeyboardHints;
import dev.isxander.controlify.screenop.keyboard.ComponentKeyboardBehaviour;
import dev.isxander.controlify.screenop.keyboard.KeyboardOverlayScreen;
import dev.isxander.controlify.utils.LazyComponentDims;
import dev.isxander.controlify.utils.MinecraftUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(EditBox.class)
public abstract class EditBoxMixin extends AbstractWidget implements ComponentProcessorProvider {
   @Shadow
   @Nullable
   private Component hint;
   @Shadow
   @Nullable
   private String suggestion;
   @Shadow
   @Final
   private Font font;
   @Unique
   private final EditBoxComponentProcessor processor = new EditBoxComponentProcessor(
      (EditBox)this, Minecraft.getInstance().getWindow().getGuiScaledWidth(), Minecraft.getInstance().getWindow().getGuiScaledHeight()
   );

   @Shadow
   public abstract boolean isBordered();

   public EditBoxMixin(int x, int y, int width, int height, Component message) {
      super(x, y, width, height, message);
   }

   @ModifyExpressionValue(
      method = "extractWidgetRenderState",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Font;plainSubstrByWidth(Ljava/lang/String;I)Ljava/lang/String;")
   )
   private String renderHintText(
      String renderedValue, @Local(argsOnly = true, name = "graphics") GuiGraphicsExtractor graphics, @Share("renderHint") LocalBooleanRef renderHint
   ) {
      renderHint.set(false);
      ControlifyApi.get()
         .getCurrentController()
         .ifPresent(
            controller -> {
               if (this.isFocused()
                  && controller.settings().generic.keyboard.showOnScreenKeyboard
                  && controller.settings().generic.guide.showScreenGuides
                  && ControlifyApi.get().currentInputMode().isController()
                  && !(MinecraftUtil.getScreen() instanceof KeyboardOverlayScreen)
                  && this.processor.getKeyboardBehaviour() instanceof ComponentKeyboardBehaviour.Handled) {
                  int textX = this.getX() + (this.isBordered() ? 2 : 0) + 2;
                  int textY = this.getY() + (this.isBordered() ? 2 : 0) + 4;
                  if (renderedValue.isEmpty() && this.hint == null && this.suggestion == null) {
                     LazyComponentDims component = CommonKeyboardHints.OPEN_KEYBOARD;
                     int width = component.getWidth();
                     Matrix3x2fStack pose = graphics.pose().pushMatrix();
                     if (width > this.getWidth() + (this.isBordered() ? 4 : 0)) {
                        pose.translate(textX, textY + 3);
                        pose.scale(0.5F, 0.5F);
                        pose.translate(-textX, -textY - 3);
                     }

                     renderHint.set(true);
                     graphics.text(this.font, component.getComponent(), textX, textY, -5592406);
                     pose.popMatrix();
                  } else {
                     Component component = ControlifyBindings.GUI_PRESS.inputGlyph();
                     int width = this.font.width(component);
                     graphics.text(this.font, component, this.getRight() - 2 - width, textY, -1);
                  }
               }
            }
         );
      return renderedValue;
   }

   @ModifyVariable(method = "extractWidgetRenderState", at = @At("STORE"), name = "cursorOnScreen")
   private boolean preventShowingCursor(boolean cursorOnScreen, @Share("renderHint") LocalBooleanRef renderHint) {
      return cursorOnScreen && !renderHint.get();
   }

   @Override
   public ComponentProcessor componentProcessor() {
      return this.processor;
   }
}
