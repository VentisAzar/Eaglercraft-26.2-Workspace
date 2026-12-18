package net.lax1dude.eaglercraft.mods;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.MappingResolver;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.SemanticVersion;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.entrypoint.EntrypointContainer;
import net.fabricmc.loader.api.metadata.ModMetadata;
import net.minecraft.client.Minecraft;

public final class EaglerModLoader implements FabricLoader {
	private static final EaglerModLoader INSTANCE = new EaglerModLoader();

	private final Map<String, SimpleModContainer> mods = new LinkedHashMap<>();
	private final Map<String, List<EntrypointEntry<?>>> entrypoints = new LinkedHashMap<>();
	private boolean initializedCommon = false;
	private boolean initializedClient = false;

	private EaglerModLoader() {
		registerMod("minecraft", "Minecraft", "26.2");
		registerMod("fabricloader", "Fabric Loader", "0.18.0");
		registerMod("fabric-api", "Fabric API", "0.161.0+26.2");
		registerMod("fabric-api-base", "Fabric API Base", "2.0.4");
		registerMod("fabric-lifecycle-events-v1", "Fabric Lifecycle Events (v1)", "4.1.4");
		registerMod("fabric-resource-loader-v0", "Fabric Resource Loader (v0)", "3.3.20");
		registerMod("fabric-resource-loader-v1", "Fabric Resource Loader (v1)", "2.0.13");
		registerMod("fabric-events-interaction-v0", "Fabric Events Interaction (v0)", "5.2.8");
		registerMod("fabric-biome-api-v1", "Fabric Biome API (v1)", "18.0.6");
		registerMod("fabric-item-api-v1", "Fabric Item API (v1)", "14.5.0");
		registerMod("fabric-object-builder-api-v1", "Fabric Object Builder API (v1)", "24.1.1");
		registerMod("fabric-networking-api-v1", "Fabric Networking API (v1)", "6.3.4");
		registerMod("fabric-command-api-v2", "Fabric Command API (v2)", "2.2.40");

		// Phase 1.2 / 1.3 Libraries
		registerMod("midnightlib", "MidnightLib", "1.10.0");
		registerEntrypoint("midnightlib", "client", eu.midnightdust.core.MidnightLib::new);
		registerEntrypoint("midnightlib", "modmenu", eu.midnightdust.core.MidnightLib.ModMenuInit::new);

		registerMod("prism", "Prism", "1.1.2");

		registerMod("forgeconfigapiport", "Forge Config API Port", "26.2.1");
		registerEntrypoint("forgeconfigapiport", "main", fuzs.forgeconfigapiport.fabric.impl.ForgeConfigAPIPortFabric::new);
		registerEntrypoint("forgeconfigapiport", "client", fuzs.forgeconfigapiport.fabric.impl.client.ForgeConfigAPIPortFabricClient::new);
		registerEntrypoint("forgeconfigapiport", "modmenu", fuzs.forgeconfigapiport.fabric.impl.integration.modmenu.ModMenuApiImpl::new);

		registerMod("cloth-config", "Cloth Config v26.2", "26.2.155");
		registerMod("cloth-config2", "Cloth Config v26.2", "26.2.155");

		registerMod("mru", "MRU", "1.0.45+26.2");
		registerEntrypoint("mru", "main", cc.cassian.mru.fabric.FabricEvents::new);
		registerEntrypoint("mru", "client", cc.cassian.mru.client.fabric.FabricClientEvents::new);

		registerMod("cristellib", "Cristel Lib", "3.1.13");
		registerEntrypoint("cristellib", "main", de.cristelknight.cristellib.CristelLibFabric::new);
		registerEntrypoint("cristellib", "client", de.cristelknight.cristellib.client.CristelLibFabricClient::new);
		registerEntrypoint("cristellib", "cristellib", de.cristelknight.cristellib.api.BuiltInAPI::new);
		registerEntrypoint("cristellib", "modmenu", de.cristelknight.cristellib.client.ModMenuIntegration::new);

		registerMod("iceberg", "Iceberg", "1.4.2.2");
		registerEntrypoint("iceberg", "client", com.anthonyhilyard.iceberg.fabric.client.IcebergFabricClient::new);
		registerEntrypoint("iceberg", "server", com.anthonyhilyard.iceberg.fabric.server.IcebergFabricServer::new);

		registerMod("glitchcore", "GlitchCore", "26.2.0.0.0");
		registerEntrypoint("glitchcore", "main", glitchcore.fabric.core.GlitchCoreFabric::new);
		registerEntrypoint("glitchcore", "client", glitchcore.fabric.core.GlitchCoreFabricClient::new);

		registerMod("terrablender", "TerraBlender", "26.2.0.0.2");
		registerEntrypoint("terrablender", "main", terrablender.core.TerraBlenderFabric::new);
	}

	public static EaglerModLoader getInstance() {
		return INSTANCE;
	}

	public void registerMod(String id, String name, String version) {
		mods.put(id, new SimpleModContainer(id, name, version));
	}

	public <T> void registerEntrypoint(String modId, String key, Supplier<T> factory) {
		entrypoints.computeIfAbsent(key, k -> new ArrayList<>()).add(new EntrypointEntry<>(modId, factory));
	}

	public void initCommon() {
		if (initializedCommon) return;
		initializedCommon = true;
		for (ModInitializer init : getEntrypoints("main", ModInitializer.class)) {
			try {
				init.onInitialize();
			} catch (Throwable t) {
				System.err.println("[EaglerModLoader] Error initializing common mod: " + init.getClass().getName());
				t.printStackTrace();
			}
		}
	}

	public void initClient() {
		if (initializedClient) return;
		initializedClient = true;
		initCommon();
		for (ClientModInitializer init : getEntrypoints("client", ClientModInitializer.class)) {
			try {
				init.onInitializeClient();
			} catch (Throwable t) {
				System.err.println("[EaglerModLoader] Error initializing client mod: " + init.getClass().getName());
				t.printStackTrace();
			}
		}
	}

	@Override
	@SuppressWarnings("unchecked")
	public <T> List<T> getEntrypoints(String key, Class<T> type) {
		List<EntrypointEntry<?>> list = entrypoints.get(key);
		if (list == null) return Collections.emptyList();
		List<T> result = new ArrayList<>();
		for (EntrypointEntry<?> entry : list) {
			Object obj = entry.get();
			if (type.isInstance(obj)) {
				result.add((T) obj);
			}
		}
		return result;
	}

	@Override
	@SuppressWarnings("unchecked")
	public <T> List<EntrypointContainer<T>> getEntrypointContainers(String key, Class<T> type) {
		List<EntrypointEntry<?>> list = entrypoints.get(key);
		if (list == null) return Collections.emptyList();
		List<EntrypointContainer<T>> result = new ArrayList<>();
		for (EntrypointEntry<?> entry : list) {
			Object obj = entry.get();
			if (type.isInstance(obj)) {
				T typed = (T) obj;
				ModContainer container = mods.getOrDefault(entry.modId, new SimpleModContainer(entry.modId, entry.modId, "1.0.0"));
				result.add(new EntrypointContainer<>() {
					@Override
					public T getEntrypoint() { return typed; }
					@Override
					public ModContainer getProvider() { return container; }
				});
			}
		}
		return result;
	}

	@Override
	public MappingResolver getMappingResolver() {
		return IdentityMappingResolver.INSTANCE;
	}

	@Override
	public Optional<ModContainer> getModContainer(String id) {
		return Optional.ofNullable(mods.get(id));
	}

	@Override
	public Collection<ModContainer> getAllMods() {
		return Collections.unmodifiableCollection(mods.values());
	}

	@Override
	public boolean isModLoaded(String id) {
		return mods.containsKey(id);
	}

	@Override
	public boolean isDevelopmentEnvironment() {
		return false;
	}

	@Override
	public EnvType getEnvironmentType() {
		return EnvType.CLIENT;
	}

	@Override
	public Path getGameDir() {
		Minecraft mc = Minecraft.getInstance();
		if (mc != null && mc.gameDirectory != null) {
			return mc.gameDirectory.toPath();
		}
		return new File(".").toPath();
	}

	@Override
	public Path getConfigDir() {
		return getGameDir().resolve("config");
	}

	@Override
	public Object getGameInstance() {
		return Minecraft.getInstance();
	}

	public Version parseVersion(String version) {
		return new SimpleVersion(version);
	}

	private static final class EntrypointEntry<T> {
		final String modId;
		final Supplier<T> factory;
		T instance;

		EntrypointEntry(String modId, Supplier<T> factory) {
			this.modId = modId;
			this.factory = factory;
		}

		T get() {
			if (instance == null) {
				instance = factory.get();
			}
			return instance;
		}
	}

	private static final class IdentityMappingResolver implements MappingResolver {
		static final IdentityMappingResolver INSTANCE = new IdentityMappingResolver();

		@Override
		public String mapClassName(String namespace, String className) { return className; }
		@Override
		public String unmapClassName(String targetNamespace, String className) { return className; }
		@Override
		public String mapFieldName(String namespace, String owner, String name, String descriptor) { return name; }
		@Override
		public String mapMethodName(String namespace, String owner, String name, String descriptor) { return name; }
		@Override
		public String getCurrentRuntimeNamespace() { return "official"; }
	}

	private static final class SimpleModContainer implements ModContainer {
		private final ModMetadata metadata;

		SimpleModContainer(String id, String name, String versionStr) {
			final Version ver = new SimpleVersion(versionStr);
			this.metadata = new ModMetadata() {
				@Override public String getId() { return id; }
				@Override public String getName() { return name; }
				@Override public Version getVersion() { return ver; }
			};
		}

		@Override public ModMetadata getMetadata() { return metadata; }
		@Override public List<Path> getRootPaths() { return Collections.emptyList(); }
		@Override public Optional<Path> findPath(String file) { return Optional.empty(); }
		@Override public Optional<ModContainer> getContainingMod() { return Optional.empty(); }
		@Override public Collection<ModContainer> getContainedMods() { return Collections.emptyList(); }
	}

	private static final class SimpleVersion implements SemanticVersion {
		private final String raw;
		private final int[] parts;

		SimpleVersion(String raw) {
			this.raw = raw;
			String core = raw.split("[+-]")[0];
			String[] segs = core.split("\\.");
			this.parts = new int[segs.length];
			for (int i = 0; i < segs.length; i++) {
				try {
					this.parts[i] = Integer.parseInt(segs[i]);
				} catch (NumberFormatException e) {
					this.parts[i] = 0;
				}
			}
		}

		@Override public String getFriendlyString() { return raw; }
		@Override public int getVersionComponentCount() { return parts.length; }
		@Override public int getVersionComponent(int pos) { return pos < parts.length ? parts[pos] : 0; }
		@Override public int compareTo(Version o) { return raw.compareTo(o.getFriendlyString()); }
	}
}
