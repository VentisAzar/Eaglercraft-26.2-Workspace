package net.fabricmc.fabric.api.registry;

import net.fabricmc.fabric.api.util.Item2ObjectMap;
import net.fabricmc.fabric.impl.content.registry.CompostableRegistryImpl;

public interface CompostableRegistry extends Item2ObjectMap<Float> {
   CompostableRegistry INSTANCE = new CompostableRegistryImpl();
}
