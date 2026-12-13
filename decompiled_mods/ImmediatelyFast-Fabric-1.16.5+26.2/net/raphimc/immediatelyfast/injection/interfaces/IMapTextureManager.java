package net.raphimc.immediatelyfast.injection.interfaces;

import java.util.Collection;
import net.raphimc.immediatelyfast.feature.map_atlas_generation.MapAtlas;

public interface IMapTextureManager {
   MapAtlas immediatelyFast$getAtlas(int var1);

   int immediatelyFast$getAtlasLocation(int var1);

   Collection<MapAtlas> immediatelyFast$getAtlases();
}
