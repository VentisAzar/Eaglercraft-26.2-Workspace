package net.caffeinemc.mods.sodium.client.config.builder;

import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import java.util.Collection;
import java.util.function.Function;
import net.caffeinemc.mods.sodium.api.config.ConfigState;
import net.caffeinemc.mods.sodium.api.config.structure.OptionBuilder;
import net.caffeinemc.mods.sodium.client.config.structure.Option;
import net.caffeinemc.mods.sodium.client.config.value.ConstantValue;
import net.caffeinemc.mods.sodium.client.config.value.DependentValue;
import net.caffeinemc.mods.sodium.client.config.value.DynamicValue;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.apache.commons.lang3.Validate;

public abstract class OptionBuilderImpl<O extends Option> implements OptionBuilder {
   final Identifier id;
   private O baseOption;
   private Component name;
   private DependentValue<Boolean> enabled;

   OptionBuilderImpl(Identifier id) {
      this.id = id;
   }

   abstract O build();

   abstract Class<O> getOptionClass();

   public O buildWithBaseOption(Option baseOption) {
      Validate.isTrue(this.getOptionClass().isInstance(baseOption), "Base option must be of type %s", new Object[]{this.getOptionClass().getSimpleName()});
      O castedBaseOption = (O)baseOption;
      this.baseOption = castedBaseOption;
      return this.build();
   }

   void validateData() {
      Validate.notNull(this.getName(), "Name must be set", new Object[0]);
      Validate.notBlank(this.getName().getString(), "Name must not be blank", new Object[0]);
   }

   void prepareBuild() {
      this.validateData();
      if (this.getEnabled() == null) {
         this.enabled = new ConstantValue<>(true);
      }
   }

   Collection<Identifier> getDependencies() {
      ObjectLinkedOpenHashSet<Identifier> dependencies = new ObjectLinkedOpenHashSet();
      dependencies.addAll(this.getEnabled().getDependencies());
      return dependencies;
   }

   public <V> V getFirstNotNull(V overlayValue, Function<O, V> extractor) {
      if (overlayValue != null) {
         return overlayValue;
      } else {
         return this.baseOption != null ? extractor.apply(this.baseOption) : null;
      }
   }

   Component getName() {
      return this.getFirstNotNull(this.name, Option::getName);
   }

   DependentValue<Boolean> getEnabled() {
      return this.getFirstNotNull(this.enabled, Option::getEnabled);
   }

   @Override
   public OptionBuilder setName(Component name) {
      Validate.notNull(name, "Argument must not be null", new Object[0]);
      this.name = name;
      return this;
   }

   @Override
   public OptionBuilder setEnabled(boolean available) {
      this.enabled = new ConstantValue<>(available);
      return this;
   }

   @Override
   public OptionBuilder setEnabledProvider(Function<ConfigState, Boolean> provider, Identifier... dependencies) {
      Validate.notNull(provider, "Argument must not be null", new Object[0]);
      this.enabled = new DynamicValue<>(provider, dependencies);
      return this;
   }
}
