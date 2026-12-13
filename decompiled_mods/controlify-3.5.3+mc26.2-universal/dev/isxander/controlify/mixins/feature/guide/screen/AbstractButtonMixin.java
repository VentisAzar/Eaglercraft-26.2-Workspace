package dev.isxander.controlify.mixins.feature.guide.screen;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.isxander.controlify.api.bind.InputBinding;
import dev.isxander.controlify.gui.ButtonGuideRenderer;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractButton.class)
public abstract class AbstractButtonMixin extends AbstractWidgetMixin implements ButtonGuideRenderer<AbstractButton> {
   @Unique
   private ButtonGuideRenderer.RenderData<AbstractButton> renderData = null;
   @Unique
   private final Map<InputBinding, Component> controllerMessages = new Object2ObjectArrayMap(2);

   @ModifyExpressionValue(
      method = "extractDefaultLabel",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/AbstractButton;getMessage()Lnet/minecraft/network/chat/Component;")
   )
   protected Component modifyRenderedLabel(Component originalMessage) {
      return this.getControllerMessage(originalMessage);
   }

   @Override
   protected void catchMessageSet(Component message, CallbackInfo ci) {
      this.controllerMessages.clear();
   }

   @Override
   public void controlify$setButtonGuide(ButtonGuideRenderer.RenderData<AbstractButton> renderData) {
      this.renderData = renderData;
      this.controllerMessages.clear();
   }

   @Unique
   private Component getControllerMessage(Component actualLabel) {
      return !this.shouldRender()
         ? actualLabel
         : this.getBind()
            .map(bind -> this.controllerMessages.computeIfAbsent(bind, b -> this.renderData.getControllerMessage(b, actualLabel)))
            .orElse(actualLabel);
   }

   @Unique
   protected boolean shouldRender() {
      return this.renderData != null && this.isActive() && this.renderData.shouldRender((AbstractButton)this);
   }

   @Unique
   private Optional<InputBinding> getBind() {
      return this.renderData == null ? Optional.empty() : this.renderData.getBind();
   }
}
