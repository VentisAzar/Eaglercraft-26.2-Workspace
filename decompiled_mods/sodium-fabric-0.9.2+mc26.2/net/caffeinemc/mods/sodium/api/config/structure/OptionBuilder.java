package net.caffeinemc.mods.sodium.api.config.structure;

import java.util.function.Function;
import net.caffeinemc.mods.sodium.api.config.ConfigState;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public interface OptionBuilder {
   OptionBuilder setName(Component var1);

   OptionBuilder setTooltip(Component var1);

   OptionBuilder setEnabled(boolean var1);

   OptionBuilder setEnabledProvider(Function<ConfigState, Boolean> var1, Identifier... var2);
}
