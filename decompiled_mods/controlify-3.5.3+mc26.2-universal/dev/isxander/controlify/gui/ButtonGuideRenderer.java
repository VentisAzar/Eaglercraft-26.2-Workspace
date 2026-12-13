package dev.isxander.controlify.gui;

import dev.isxander.controlify.Controlify;
import dev.isxander.controlify.api.bind.InputBinding;
import dev.isxander.controlify.api.bind.InputBindingSupplier;
import dev.isxander.controlify.api.buttonguide.ButtonGuidePredicate;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public interface ButtonGuideRenderer<T> {
   void controlify$setButtonGuide(ButtonGuideRenderer.RenderData<T> renderData);

   static <T> void registerBindingForButton(T button, Supplier<InputBindingSupplier> binding, ButtonGuidePredicate<T> renderPredicate) {
      ((ButtonGuideRenderer)button).controlify$setButtonGuide(new ButtonGuideRenderer.RenderData<>(binding, renderPredicate));
   }

   record RenderData<T>(Supplier<InputBindingSupplier> binding, ButtonGuidePredicate<T> renderPredicate) {
      public Component getControllerMessage(InputBinding bind, Component actualLabel) {
         MutableComponent component = Component.empty();
         if (!Minecraft.getInstance().font.isBidirectional()) {
            component.append(bind.inputGlyph());
            component.append(CommonComponents.SPACE);
         }

         component.append(actualLabel);
         if (Minecraft.getInstance().font.isBidirectional()) {
            component.append(CommonComponents.SPACE);
            component.append(bind.inputGlyph());
         }

         return component;
      }

      public boolean shouldRender(T renderable) {
         Optional<InputBinding> binding = this.getBind();
         return binding.isPresent()
            && Controlify.instance().currentInputMode().isController()
            && Controlify.instance().getCurrentController().map(c -> c.settings().generic.guide.showScreenGuides).orElse(false)
            && !binding.get().isUnbound()
            && this.renderPredicate().shouldDisplay(renderable);
      }

      public Optional<InputBinding> getBind() {
         return Controlify.instance().getCurrentController().map(c -> this.binding().get().on(c));
      }
   }
}
