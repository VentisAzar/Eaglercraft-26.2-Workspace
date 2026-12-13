package net.caffeinemc.mods.sodium.api.config.structure;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.caffeinemc.mods.sodium.api.config.ConfigState;
import net.caffeinemc.mods.sodium.api.config.StorageEventHandler;
import net.caffeinemc.mods.sodium.api.config.option.OptionBinding;
import net.caffeinemc.mods.sodium.api.config.option.OptionFlag;
import net.caffeinemc.mods.sodium.api.config.option.OptionImpact;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public interface BooleanOptionBuilder extends StatefulOptionBuilder<Boolean> {
   BooleanOptionBuilder setName(Component var1);

   BooleanOptionBuilder setEnabled(boolean var1);

   BooleanOptionBuilder setEnabledProvider(Function<ConfigState, Boolean> var1, Identifier... var2);

   BooleanOptionBuilder setStorageHandler(StorageEventHandler var1);

   BooleanOptionBuilder setTooltip(Component var1);

   BooleanOptionBuilder setTooltip(Function<Boolean, Component> var1);

   BooleanOptionBuilder setImpact(OptionImpact var1);

   BooleanOptionBuilder setFlags(OptionFlag... var1);

   BooleanOptionBuilder setFlags(Identifier... var1);

   BooleanOptionBuilder setDefaultValue(Boolean var1);

   BooleanOptionBuilder setDefaultProvider(Function<ConfigState, Boolean> var1, Identifier... var2);

   BooleanOptionBuilder setControlHiddenWhenDisabled(boolean var1);

   BooleanOptionBuilder setBinding(Consumer<Boolean> var1, Supplier<Boolean> var2);

   BooleanOptionBuilder setBinding(OptionBinding<Boolean> var1);

   BooleanOptionBuilder setApplyHook(Consumer<ConfigState> var1);
}
