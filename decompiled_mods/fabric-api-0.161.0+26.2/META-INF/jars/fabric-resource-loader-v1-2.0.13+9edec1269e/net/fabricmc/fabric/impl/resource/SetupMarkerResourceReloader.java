package net.fabricmc.fabric.impl.resource;

import net.fabricmc.fabric.api.resource.v1.DataResourceLoader;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.server.packs.resources.PreparableReloadListener.SharedState;
import net.minecraft.world.flag.FeatureFlagSet;

public record SetupMarkerResourceReloader(ReloadableServerResources reloadableServerResources, Provider registries, FeatureFlagSet featureSet)
   implements ResourceManagerReloadListener {
   public void prepareSharedState(SharedState store) {
      store.set(DataResourceLoader.REGISTRY_LOOKUP_KEY, this.registries);
      store.set(DataResourceLoader.FEATURE_FLAG_SET_KEY, this.featureSet);
      store.set(DataResourceLoader.ADVANCEMENT_LOADER_KEY, this.reloadableServerResources.getAdvancements());
      store.set(DataResourceLoader.RECIPE_MANAGER_KEY, this.reloadableServerResources.getRecipeManager());
      store.set(DataResourceLoader.DATA_RESOURCE_STORE_KEY, ((FabricDataResourceStoreHolder)this.reloadableServerResources).fabric$getDataResourceStore());
   }

   public void onResourceManagerReload(ResourceManager manager) {
   }
}
