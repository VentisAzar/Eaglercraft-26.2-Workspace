package dev.isxander.controlify.bindings.defaults;

import dev.isxander.controlify.bindings.input.Input;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

public interface DefaultBindProvider {
   DefaultBindProvider EMPTY = bind -> null;

   @Nullable
   Input getDefaultBind(Identifier bindId);
}
