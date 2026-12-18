package net.fabricmc.fabric.api.event.lifecycle.v1;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.core.HolderLookup;

public final class CommonLifecycleEvents {
	private CommonLifecycleEvents() {}

	public static final Event<TagsLoaded> TAGS_LOADED = EventFactory.createArrayBacked(TagsLoaded.class, callbacks -> (registries, client) -> {
		for (TagsLoaded callback : callbacks) {
			callback.onTagsLoaded(registries, client);
		}
	});

	@FunctionalInterface
	public interface TagsLoaded {
		void onTagsLoaded(HolderLookup.Provider registries, boolean client);
	}
}
