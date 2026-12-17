package net.fabricmc.loader.api.metadata.version;

import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.VersionParsingException;

@FunctionalInterface
public interface VersionPredicate {
	boolean test(Version version);

	static VersionPredicate parse(String predicate) throws VersionParsingException {
		return version -> true;
	}
}
