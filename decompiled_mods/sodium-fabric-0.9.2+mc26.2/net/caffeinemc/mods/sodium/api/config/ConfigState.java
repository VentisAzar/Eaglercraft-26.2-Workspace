package net.caffeinemc.mods.sodium.api.config;

import net.minecraft.resources.Identifier;

public interface ConfigState {
   Identifier UPDATE_ON_REBUILD = Identifier.parse("__meta__:update_on_rebuild");
   Identifier UPDATE_ON_APPLY = Identifier.parse("__meta__:update_on_apply");

   boolean readBooleanOption(Identifier var1);

   int readIntOption(Identifier var1);

   <E extends Enum<E>> E readEnumOption(Identifier var1, Class<E> var2);
}
