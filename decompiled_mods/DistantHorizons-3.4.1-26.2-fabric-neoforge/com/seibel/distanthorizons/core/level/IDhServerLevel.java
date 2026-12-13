package com.seibel.distanthorizons.core.level;

import com.seibel.distanthorizons.core.pos.DhChunkPos;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IServerLevelWrapper;
import java.util.Map;

public interface IDhServerLevel extends IDhLevel {
   IServerLevelWrapper getServerLevelWrapper();

   void saveChunkHashes(Map<DhChunkPos, Integer> var1);
}
