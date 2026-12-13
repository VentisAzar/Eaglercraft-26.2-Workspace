package net.caffeinemc.mods.sodium.api.config.structure;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.caffeinemc.mods.sodium.api.config.ConfigState;
import net.caffeinemc.mods.sodium.api.config.StorageEventHandler;
import net.caffeinemc.mods.sodium.api.config.option.ControlValueFormatter;
import net.caffeinemc.mods.sodium.api.config.option.OptionBinding;
import net.caffeinemc.mods.sodium.api.config.option.OptionFlag;
import net.caffeinemc.mods.sodium.api.config.option.OptionImpact;
import net.caffeinemc.mods.sodium.api.config.option.Range;
import net.caffeinemc.mods.sodium.api.config.option.SteppedValidator;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public interface IntegerOptionBuilder extends StatefulOptionBuilder<Integer> {
   IntegerOptionBuilder setName(Component var1);

   IntegerOptionBuilder setEnabled(boolean var1);

   IntegerOptionBuilder setEnabledProvider(Function<ConfigState, Boolean> var1, Identifier... var2);

   IntegerOptionBuilder setStorageHandler(StorageEventHandler var1);

   IntegerOptionBuilder setTooltip(Component var1);

   IntegerOptionBuilder setTooltip(Function<Integer, Component> var1);

   IntegerOptionBuilder setImpact(OptionImpact var1);

   IntegerOptionBuilder setFlags(OptionFlag... var1);

   IntegerOptionBuilder setFlags(Identifier... var1);

   IntegerOptionBuilder setDefaultValue(Integer var1);

   IntegerOptionBuilder setDefaultProvider(Function<ConfigState, Integer> var1, Identifier... var2);

   IntegerOptionBuilder setControlHiddenWhenDisabled(boolean var1);

   IntegerOptionBuilder setBinding(Consumer<Integer> var1, Supplier<Integer> var2);

   IntegerOptionBuilder setBinding(OptionBinding<Integer> var1);

   IntegerOptionBuilder setApplyHook(Consumer<ConfigState> var1);

   IntegerOptionBuilder setRange(int var1, int var2, int var3);

   IntegerOptionBuilder setRange(Range var1);

   IntegerOptionBuilder setRangeProvider(Function<ConfigState, ? extends SteppedValidator> var1, Identifier... var2);

   IntegerOptionBuilder setValidator(SteppedValidator var1);

   IntegerOptionBuilder setValidatorProvider(Function<ConfigState, ? extends SteppedValidator> var1, Identifier... var2);

   IntegerOptionBuilder setValueFormatter(ControlValueFormatter var1);
}
