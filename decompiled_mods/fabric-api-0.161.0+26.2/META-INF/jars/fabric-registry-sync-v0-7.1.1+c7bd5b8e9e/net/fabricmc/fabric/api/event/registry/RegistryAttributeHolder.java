package net.fabricmc.fabric.api.event.registry;

import net.fabricmc.fabric.impl.registry.sync.RegistryAttributeImpl;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface RegistryAttributeHolder {
   static RegistryAttributeHolder get(ResourceKey<?> key) {
      return RegistryAttributeImpl.getHolder(key);
   }

   static RegistryAttributeHolder get(Registry<?> registry) {
      return get(registry.key());
   }

   RegistryAttributeHolder addAttribute(RegistryAttribute var1);

   boolean hasAttribute(RegistryAttribute var1);
}
