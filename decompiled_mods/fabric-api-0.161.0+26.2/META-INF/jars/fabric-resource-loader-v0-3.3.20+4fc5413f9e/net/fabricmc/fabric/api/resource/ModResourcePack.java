package net.fabricmc.fabric.api.resource;

import net.fabricmc.fabric.api.resource.v1.pack.ModPackResources;
import net.fabricmc.loader.api.metadata.ModMetadata;

@Deprecated
public interface ModResourcePack extends ModPackResources {
   ModMetadata getFabricModMetadata();

   ModResourcePack createOverlay(String var1);
}
