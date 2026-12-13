package net.caffeinemc.mods.sodium.api.config.structure;

import java.util.Set;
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

public interface EnumOptionBuilder<E extends Enum<E>> extends StatefulOptionBuilder<E> {
   static <E extends Enum<E>> Function<E, Component> nameProviderFrom(Component... names) {
      return e -> names[e.ordinal()];
   }

   EnumOptionBuilder<E> setName(Component var1);

   EnumOptionBuilder<E> setEnabled(boolean var1);

   EnumOptionBuilder<E> setEnabledProvider(Function<ConfigState, Boolean> var1, Identifier... var2);

   EnumOptionBuilder<E> setStorageHandler(StorageEventHandler var1);

   EnumOptionBuilder<E> setTooltip(Component var1);

   EnumOptionBuilder<E> setTooltip(Function<E, Component> var1);

   EnumOptionBuilder<E> setImpact(OptionImpact var1);

   EnumOptionBuilder<E> setFlags(OptionFlag... var1);

   EnumOptionBuilder<E> setFlags(Identifier... var1);

   EnumOptionBuilder<E> setDefaultValue(E var1);

   EnumOptionBuilder<E> setDefaultProvider(Function<ConfigState, E> var1, Identifier... var2);

   EnumOptionBuilder<E> setControlHiddenWhenDisabled(boolean var1);

   EnumOptionBuilder<E> setBinding(Consumer<E> var1, Supplier<E> var2);

   EnumOptionBuilder<E> setBinding(OptionBinding<E> var1);

   EnumOptionBuilder<E> setApplyHook(Consumer<ConfigState> var1);

   EnumOptionBuilder<E> setAllowedValues(Set<E> var1);

   EnumOptionBuilder<E> setAllowedValuesProvider(Function<ConfigState, Set<E>> var1, Identifier... var2);

   EnumOptionBuilder<E> setElementNameProvider(Function<E, Component> var1);
}
