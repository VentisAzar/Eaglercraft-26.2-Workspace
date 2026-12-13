package dev.isxander.controlify.compatibility.sodium.mixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.isxander.controlify.api.bind.InputBinding;
import dev.isxander.controlify.gui.ButtonGuideRenderer;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.util.Map;
import java.util.Optional;
import net.caffeinemc.mods.sodium.client.gui.widgets.FlatButtonWidget;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FlatButtonWidget.class)
public class FlatButtonWidgetMixin implements ButtonGuideRenderer<FlatButtonWidget> {
   @Shadow
   private boolean enabled;
   @Shadow
   private boolean visible;
   @Unique
   private ButtonGuideRenderer.RenderData<FlatButtonWidget> renderData = null;
   @Unique
   private final Map<InputBinding, Component> controllerMessages = new Object2ObjectArrayMap(2);

   @ModifyExpressionValue(
      method = "extractRenderState",
      at = @At(
         value = "FIELD",
         target = "Lnet/caffeinemc/mods/sodium/client/gui/widgets/FlatButtonWidget;label:Lnet/minecraft/network/chat/Component;",
         opcode = 180
      )
   )
   private Component modifyRenderedLabel(Component actualLabel) {
      return this.getControllerMessage(actualLabel);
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
      return this.renderData != null && this.enabled && this.visible && this.renderData.shouldRender((FlatButtonWidget)this);
   }

   @Unique
   private Optional<InputBinding> getBind() {
      return this.renderData == null ? Optional.empty() : this.renderData.getBind();
   }

   @Override
   public void controlify$setButtonGuide(ButtonGuideRenderer.RenderData<FlatButtonWidget> renderData) {
      this.renderData = renderData;
      this.controllerMessages.clear();
   }
}
