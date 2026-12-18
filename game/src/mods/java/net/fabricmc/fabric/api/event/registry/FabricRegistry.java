package net.fabricmc.fabric.api.event.registry;

import net.minecraft.resources.Identifier;

public interface FabricRegistry {
	default void addAlias(Identifier oldId, Identifier newId) {
	}
}
