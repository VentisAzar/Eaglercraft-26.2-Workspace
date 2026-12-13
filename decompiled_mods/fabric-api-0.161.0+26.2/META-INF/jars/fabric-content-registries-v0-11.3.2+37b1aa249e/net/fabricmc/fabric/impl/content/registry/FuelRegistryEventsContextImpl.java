package net.fabricmc.fabric.impl.content.registry;

import net.fabricmc.fabric.api.registry.FuelValueEvents;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.world.flag.FeatureFlagSet;

public record FuelRegistryEventsContextImpl(Provider registries, FeatureFlagSet enabledFeatures, int baseSmeltTime) implements FuelValueEvents.Context {
}
