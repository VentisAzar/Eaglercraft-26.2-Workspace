package com.finndog.moogs_structures.modinit.registry;

import java.util.function.Supplier;
import net.minecraft.resources.Identifier;

public interface RegistryEntry<T> extends Supplier<T> {
   @Override
   T get();

   Identifier getId();
}
