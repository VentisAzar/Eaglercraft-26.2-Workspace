package net.caffeinemc.mods.sodium.api.config.structure;

import java.util.function.Consumer;
import java.util.function.Function;
import net.caffeinemc.mods.sodium.api.config.ConfigState;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public interface ExternalButtonOptionBuilder extends OptionBuilder {
   ExternalButtonOptionBuilder setName(Component var1);

   ExternalButtonOptionBuilder setTooltip(Component var1);

   ExternalButtonOptionBuilder setEnabled(boolean var1);

   ExternalButtonOptionBuilder setEnabledProvider(Function<ConfigState, Boolean> var1, Identifier... var2);

   ExternalButtonOptionBuilder setScreenConsumer(Consumer<Screen> var1);
}
