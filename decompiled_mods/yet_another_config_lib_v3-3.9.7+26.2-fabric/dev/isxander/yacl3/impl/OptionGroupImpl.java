package dev.isxander.yacl3.impl;

import com.google.common.collect.ImmutableList;
import dev.isxander.yacl3.api.ListOption;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionGroup;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.network.chat.Component;
import org.apache.commons.lang3.Validate;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public record OptionGroupImpl(
   @NotNull Component name, @NotNull OptionDescription description, @NotNull ImmutableList<? extends Option<?>> options, boolean collapsed, boolean isRoot
) implements OptionGroup {
   @NotNull
   @Override
   public Component tooltip() {
      return this.description.text();
   }

   @Internal
   public static final class BuilderImpl implements OptionGroup.Builder {
      private Component name = Component.empty();
      private OptionDescription description = OptionDescription.EMPTY;
      private final List<Option<?>> options = new ArrayList<>();
      private boolean collapsed = false;

      @Override
      public OptionGroup.Builder name(@NotNull Component name) {
         Validate.notNull(name, "`name` must not be null", new Object[0]);
         this.name = name;
         return this;
      }

      @Override
      public OptionGroup.Builder description(@NotNull OptionDescription description) {
         Validate.notNull(description, "`description` must not be null", new Object[0]);
         this.description = description;
         return this;
      }

      @Override
      public OptionGroup.Builder option(@NotNull Option<?> option) {
         Validate.notNull(option, "`option` must not be null", new Object[0]);
         if (option instanceof ListOption) {
            throw new UnsupportedOperationException("List options must not be added as an option but a group!");
         }

         this.options.add(option);
         return this;
      }

      @Override
      public OptionGroup.Builder options(@NotNull Collection<? extends Option<?>> options) {
         Validate.notEmpty(options, "`options` must not be empty", new Object[0]);
         if (options.stream().anyMatch(ListOption.class::isInstance)) {
            throw new UnsupportedOperationException("List options must not be added as an option but a group!");
         }

         this.options.addAll(options);
         return this;
      }

      @Override
      public OptionGroup.Builder collapsed(boolean collapsible) {
         this.collapsed = collapsible;
         return this;
      }

      @Override
      public OptionGroup build() {
         Validate.notEmpty(this.options, "`options` must not be empty to build `OptionGroup`", new Object[0]);
         return new OptionGroupImpl(this.name, this.description, ImmutableList.copyOf(this.options), this.collapsed, false);
      }
   }
}
