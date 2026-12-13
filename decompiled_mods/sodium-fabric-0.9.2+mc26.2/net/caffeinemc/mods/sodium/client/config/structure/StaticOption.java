package net.caffeinemc.mods.sodium.client.config.structure;

import java.util.Collection;
import net.caffeinemc.mods.sodium.client.config.value.DependentValue;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public abstract class StaticOption extends Option {
   final Component tooltip;

   StaticOption(Identifier id, Collection<Identifier> dependencies, Component name, DependentValue<Boolean> enabled, Component tooltip) {
      super(id, dependencies, name, enabled);
      this.tooltip = tooltip;
   }

   @Override
   public Component getTooltip() {
      return this.tooltip;
   }
}
