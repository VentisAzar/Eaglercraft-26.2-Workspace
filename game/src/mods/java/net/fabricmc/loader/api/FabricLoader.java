package net.fabricmc.loader.api;

import java.nio.file.Path;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.entrypoint.EntrypointContainer;
import net.lax1dude.eaglercraft.mods.EaglerModLoader;

public interface FabricLoader {
	static FabricLoader getInstance() {
		return EaglerModLoader.getInstance();
	}

	<T> List<T> getEntrypoints(String key, Class<T> type);

	<T> List<EntrypointContainer<T>> getEntrypointContainers(String key, Class<T> type);

	default <T> void invokeEntrypoints(String key, Class<T> type, Consumer<? super T> invoker) {
		for (T entrypoint : getEntrypoints(key, type)) {
			invoker.accept(entrypoint);
		}
	}

	MappingResolver getMappingResolver();

	Optional<ModContainer> getModContainer(String id);

	Collection<ModContainer> getAllMods();

	boolean isModLoaded(String id);

	boolean isDevelopmentEnvironment();

	EnvType getEnvironmentType();

	Path getGameDir();

	Path getConfigDir();

	Object getGameInstance();
}
