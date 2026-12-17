package net.fabricmc.fabric.impl.resource.pack;

import java.io.InputStream;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Set;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.repository.KnownPack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.IoSupplier;
import org.jetbrains.annotations.Nullable;

public class ModNioPackResources implements PackResources {
	private final String name;
	private final PackLocationInfo locationInfo;

	public ModNioPackResources(String name, PackLocationInfo locationInfo) {
		this.name = name;
		this.locationInfo = locationInfo;
	}

	public static ModNioPackResources create(String id, ModContainer mod, String subPath, PackType type, PackActivationType activationType, boolean hidden) {
		PackLocationInfo info = new PackLocationInfo(id, Component.literal(id), PackSource.BUILT_IN, Optional.empty());
		return new ModNioPackResources(id, info);
	}

	public PackResources createOverlay(String overlay) {
		return this;
	}

	@Override
	public String packId() {
		return this.name;
	}

	@Override
	public PackLocationInfo location() {
		return this.locationInfo;
	}

	@Nullable
	@Override
	public IoSupplier<InputStream> getRootResource(String... segments) {
		return null;
	}

	@Nullable
	@Override
	public IoSupplier<InputStream> getResource(PackType type, Identifier location) {
		return null;
	}

	@Override
	public void listResources(PackType type, String namespace, String path, ResourceOutput output) {
	}

	@Override
	public Set<String> getNamespaces(PackType type) {
		return Set.of();
	}

	@Nullable
	@Override
	public <T> T getMetadataSection(MetadataSectionType<T> type) {
		return null;
	}

	@Override
	public void close() {
	}
}
