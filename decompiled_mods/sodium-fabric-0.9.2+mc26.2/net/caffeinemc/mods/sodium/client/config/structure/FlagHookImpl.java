package net.caffeinemc.mods.sodium.client.config.structure;

import java.util.Collection;
import java.util.function.BiConsumer;
import net.caffeinemc.mods.sodium.api.config.ConfigState;
import net.caffeinemc.mods.sodium.api.config.option.FlagHook;
import net.minecraft.resources.Identifier;

public class FlagHookImpl implements FlagHook {
   private final BiConsumer<Collection<Identifier>, ConfigState> hook;
   private final Collection<Identifier> triggers;

   public FlagHookImpl(BiConsumer<Collection<Identifier>, ConfigState> hook, Collection<Identifier> triggers) {
      this.hook = hook;
      this.triggers = triggers;
   }

   @Override
   public Collection<Identifier> getTriggers() {
      return this.triggers;
   }

   public void accept(Collection<Identifier> flags, ConfigState state) {
      this.hook.accept(flags, state);
   }
}
