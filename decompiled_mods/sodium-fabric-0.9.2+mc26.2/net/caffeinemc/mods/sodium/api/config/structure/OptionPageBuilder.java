package net.caffeinemc.mods.sodium.api.config.structure;

import net.minecraft.network.chat.Component;

public interface OptionPageBuilder extends PageBuilder {
   OptionPageBuilder setName(Component var1);

   OptionPageBuilder addOptionGroup(OptionGroupBuilder var1);

   OptionPageBuilder addOption(OptionBuilder var1);
}
