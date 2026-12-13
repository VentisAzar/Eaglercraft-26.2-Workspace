package net.fabricmc.loader.api;

public interface SemanticVersion extends Version {
	int getVersionComponentCount();
	int getVersionComponent(int pos);
}
