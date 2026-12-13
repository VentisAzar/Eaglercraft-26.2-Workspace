package net.caffeinemc.mods.sodium.api.config.option;

import java.util.Collection;
import java.util.function.BiConsumer;
import net.caffeinemc.mods.sodium.api.config.ConfigState;
import net.minecraft.resources.Identifier;

public interface FlagHook extends BiConsumer<Collection<Identifier>, ConfigState> {
   Collection<Identifier> getTriggers();
}
