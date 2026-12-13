package net.fabricmc.loader.api.metadata;

import java.util.Collection;
import java.util.Collections;
import java.util.Optional;
import net.fabricmc.loader.api.Version;

public interface ModMetadata {
	String getId();
	String getName();
	Version getVersion();
	default String getDescription() { return ""; }
	default Collection<String> getProvides() { return Collections.emptyList(); }
	default Optional<String> getIconPath(int size) { return Optional.empty(); }
}
