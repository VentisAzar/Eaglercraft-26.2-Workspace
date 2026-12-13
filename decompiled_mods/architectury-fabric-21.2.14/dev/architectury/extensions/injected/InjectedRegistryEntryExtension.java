package dev.architectury.extensions.injected;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.jetbrains.annotations.Nullable;

public interface InjectedRegistryEntryExtension<T> {
   Holder<T> arch$holder();

   @Nullable
   default Identifier arch$registryName() {
      return this.arch$holder().unwrapKey().<Identifier>map(ResourceKey::identifier).orElse(null);
   }
}
