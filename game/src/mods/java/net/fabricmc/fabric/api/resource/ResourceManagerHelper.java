package net.fabricmc.fabric.api.resource;

import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.PreparableReloadListener;

public final class ResourceManagerHelper {
	private static final ResourceManagerHelper SERVER_DATA = new ResourceManagerHelper(PackType.SERVER_DATA);
	private static final ResourceManagerHelper CLIENT_RESOURCES = new ResourceManagerHelper(PackType.CLIENT_RESOURCES);

	private final PackType type;

	private ResourceManagerHelper(PackType type) {
		this.type = type;
	}

	public static ResourceManagerHelper get(PackType type) {
		return type == PackType.CLIENT_RESOURCES ? CLIENT_RESOURCES : SERVER_DATA;
	}

	public void registerReloadListener(IdentifiableResourceReloadListener listener) {
		// Handled directly by ResourcePackManager or game reload points
	}
}
