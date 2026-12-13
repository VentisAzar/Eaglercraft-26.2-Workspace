package dev.isxander.controlify.api.bind;

import dev.isxander.controlify.bindings.BindContext;
import dev.isxander.controlify.bindings.ControlifyBindApiImpl;
import dev.isxander.controlify.controller.ControllerEntity;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public interface ControlifyBindApi {
   static ControlifyBindApi get() {
      return ControlifyBindApiImpl.INSTANCE;
   }

   InputBindingSupplier registerBinding(ControlifyBindApi.RegistryCallback callback);

   InputBindingSupplier registerBinding(ControlifyBindApi.RegistryCallback callback, Predicate<ControllerEntity> filter);

   InputBindingSupplier createSupplier(Identifier bindId);

   List<InputBindingSupplier> getKeyCorrelation(KeyMapping key);

   void registerBindContext(BindContext context);

   Stream<Identifier> getAllBindIds();

   @FunctionalInterface
   interface RegistryCallback extends UnaryOperator<InputBindingBuilder> {
   }
}
