package net.fabricmc.loader.api;

public interface Version extends Comparable<Version> {
	String getFriendlyString();

	static Version parse(String version) throws VersionParsingException {
		return net.lax1dude.eaglercraft.mods.EaglerModLoader.getInstance().parseVersion(version);
	}
}
