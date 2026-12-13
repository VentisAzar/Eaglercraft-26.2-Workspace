package dev.isxander.controlify.bindings;

import dev.isxander.controlify.Controlify;
import dev.isxander.controlify.api.bind.InputBindingBuilder;
import dev.isxander.controlify.bindings.defaults.DefaultBindProvider;
import dev.isxander.controlify.bindings.input.EmptyInput;
import dev.isxander.controlify.bindings.input.Input;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.controller.id.ControllerType;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.apache.commons.lang3.Validate;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class InputBindingBuilderImpl implements InputBindingBuilder {
   @Nullable
   private Identifier id;
   @Nullable
   private Component category;
   @Nullable
   private Component customName;
   @Nullable
   private Component customDescription;
   @Nullable
   private Input defaultInput;
   private final Set<BindContext> allowedContexts = new HashSet<>();
   private final Set<KeyMapping> keyCorrelations = new HashSet<>();
   private KeyMapping keyEmulation = null;
   private Function<ControllerEntity, Boolean> keyEmulationToggle = null;
   @Deprecated(forRemoval = true)
   private boolean isRadialCandidate = false;
   private boolean locked;

   @Override
   public InputBindingBuilder id(@NotNull Identifier rl) {
      this.checkLocked();
      this.id = rl;
      return this;
   }

   @Override
   public InputBindingBuilder id(@NotNull String namespace, @NotNull String path) {
      return this.id(Identifier.fromNamespaceAndPath(namespace, path));
   }

   @Override
   public InputBindingBuilder category(@NotNull Component text) {
      this.checkLocked();
      this.category = text;
      return this;
   }

   @Override
   public InputBindingBuilder name(@NotNull Component text) {
      this.checkLocked();
      this.customName = text;
      return this;
   }

   @Override
   public InputBindingBuilder description(@NotNull Component text) {
      this.checkLocked();
      this.customDescription = text;
      return this;
   }

   @Override
   public InputBindingBuilder defaultInput(@Nullable Input input) {
      this.checkLocked();
      this.defaultInput = input;
      return this;
   }

   @Override
   public InputBindingBuilder allowedContexts(@NotNull BindContext @Nullable ... contexts) {
      this.checkLocked();
      if (contexts != null) {
         this.allowedContexts.addAll(List.of(contexts));
      }

      return this;
   }

   @Override
   public InputBindingBuilder addKeyCorrelation(@NotNull KeyMapping keyMapping) {
      this.checkLocked();
      this.keyCorrelations.add(keyMapping);
      return this;
   }

   @Override
   public InputBindingBuilder keyEmulation(@NotNull KeyMapping keyMapping, @Nullable Function<ControllerEntity, Boolean> toggleCondition) {
      this.checkLocked();
      this.keyEmulation = keyMapping;
      this.keyEmulationToggle = toggleCondition;
      this.addKeyCorrelation(keyMapping);
      return this;
   }

   @Override
   public InputBindingBuilder keyEmulation(@NotNull KeyMapping keyMapping) {
      return this.keyEmulation(keyMapping, null);
   }

   @Deprecated(forRemoval = true)
   @Override
   public InputBindingBuilder radialCandidate(boolean isCandidate) {
      this.isRadialCandidate = isCandidate;
      return this;
   }

   public InputBindingImpl build(@Nullable ControllerEntity controller) {
      Validate.isTrue(this.locked, "Tried to build builder before it was locked.", new Object[0]);
      Identifier controllerType = controller != null ? controller.info().type().namespace() : ControllerType.DEFAULT.namespace();
      Component name = this.createDefaultString(controllerType, null, false);
      if (this.customName != null) {
         name = this.customName;
      }

      Component description = this.createDefaultString(controllerType, "desc", true);
      if (this.customDescription != null) {
         description = this.customDescription;
      }

      if (description == null) {
         description = Component.empty();
      }

      Supplier<Input> defaultSupplier = () -> {
         DefaultBindProvider provider = Controlify.instance().defaultBindManager().getDefaultBindProvider(controllerType);
         Input input = provider.getDefaultBind(this.id);
         if (input == null) {
            input = this.defaultInput;
         }

         if (input == null) {
            input = EmptyInput.INSTANCE;
         }

         return input;
      };
      return new InputBindingImpl(
         controller != null ? controller.input().orElse(null) : null,
         controllerType,
         this.id,
         name,
         description,
         this.category,
         defaultSupplier,
         this.allowedContexts,
         this.isRadialCandidate
      );
   }

   @NotNull
   public Identifier getIdAndLock() {
      this.checkLocked();
      this.locked = true;
      Validate.notNull(this.id, "Must call `.id(Identifier)` on builder!", new Object[0]);
      Validate.notNull(this.category, "Must call `.category(Component)` on builder %s!".formatted(this.id), new Object[0]);
      return this.id;
   }

   public Set<KeyMapping> getKeyCorrelations() {
      return this.keyCorrelations;
   }

   @Nullable
   public KeyMapping getKeyEmulation() {
      return this.keyEmulation;
   }

   @Nullable
   public Function<ControllerEntity, Boolean> getKeyEmulationToggle() {
      return this.keyEmulationToggle;
   }

   private void checkLocked() {
      Validate.isTrue(!this.locked, "Tried to modify binding builder after is has been locked!", new Object[0]);
   }

   private Component createDefaultString(Identifier controllerType, @Nullable String suffix, boolean notExistToNull) {
      Objects.requireNonNull(this.id);
      String typeSpecificKey = controllerType.toLanguageKey("controlify.binding", this.id.toLanguageKey());
      if (suffix != null) {
         typeSpecificKey = typeSpecificKey + "." + suffix;
      }

      if (Language.getInstance().has(typeSpecificKey)) {
         return Component.translatable(typeSpecificKey);
      }

      String genericKey = this.id.toLanguageKey("controlify.binding");
      if (suffix != null) {
         genericKey = genericKey + "." + suffix;
      }

      return notExistToNull && !Language.getInstance().has(genericKey) ? null : Component.translatable(genericKey);
   }
}
