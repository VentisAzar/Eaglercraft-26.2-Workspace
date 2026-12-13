package glitchcore.util;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import glitchcore.event.EventManager;
import glitchcore.event.RegistryEvent;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public class RegistryHelper implements Consumer<RegistryEvent> {
   private final Multimap<ResourceKey<? extends Registry<?>>, RegistryHelper.Registrar<?>> registrars = ArrayListMultimap.create();

   private RegistryHelper() {
      EventManager.addListener(this);
   }

   public static RegistryHelper create() {
      return new RegistryHelper();
   }

   public <T> void addRegistrar(ResourceKey<? extends Registry<T>> registry, RegistryHelper.Registrar<T> registrar) {
      this.registrars.put(registry, registrar);
   }

   public void accept(RegistryEvent registryEvent) {
      this.registrars.get(registryEvent.getRegistryKey()).forEach(registrar -> registrar.registerAll(registryEvent::register));
   }

   public interface Registrar<T> {
      void registerAll(BiConsumer<Identifier, T> var1);
   }
}
