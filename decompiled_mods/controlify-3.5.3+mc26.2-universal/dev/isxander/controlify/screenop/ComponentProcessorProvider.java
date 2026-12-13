package dev.isxander.controlify.screenop;

import net.minecraft.client.gui.components.events.GuiEventListener;

public interface ComponentProcessorProvider {
   Registry<GuiEventListener, ComponentProcessor> REGISTRY = new Registry<>();

   ComponentProcessor componentProcessor();

   static ComponentProcessor provide(GuiEventListener component) {
      if (component == null) {
         return ComponentProcessor.EMPTY;
      } else {
         return component instanceof ComponentProcessorProvider provider
            ? provider.componentProcessor()
            : REGISTRY.get(component).orElse(ComponentProcessor.EMPTY);
      }
   }
}
