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

public interface StatefulOptionBuilder<V> extends OptionBuilder {
   StatefulOptionBuilder<V> setName(Component var1);

   @Override
   OptionBuilder setEnabled(boolean var1);

   @Override
   OptionBuilder setEnabledProvider(Function<ConfigState, Boolean> var1, Identifier... var2);

   StatefulOptionBuilder<V> setStorageHandler(StorageEventHandler var1);

   StatefulOptionBuilder<V> setTooltip(Component var1);

   StatefulOptionBuilder<V> setTooltip(Function<V, Component> var1);

   StatefulOptionBuilder<V> setImpact(OptionImpact var1);

   StatefulOptionBuilder<V> setFlags(OptionFlag... var1);

   StatefulOptionBuilder<V> setFlags(Identifier... var1);

   StatefulOptionBuilder<V> setDefaultValue(V var1);

   StatefulOptionBuilder<V> setDefaultProvider(Function<ConfigState, V> var1, Identifier... var2);

   StatefulOptionBuilder<V> setControlHiddenWhenDisabled(boolean var1);

   StatefulOptionBuilder<V> setBinding(Consumer<V> var1, Supplier<V> var2);

   StatefulOptionBuilder<V> setBinding(OptionBinding<V> var1);

   StatefulOptionBuilder<V> setApplyHook(Consumer<ConfigState> var1);
}
