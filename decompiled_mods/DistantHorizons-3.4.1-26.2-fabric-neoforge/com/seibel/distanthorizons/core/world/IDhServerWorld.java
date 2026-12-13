package com.seibel.distanthorizons.core.world;

import com.seibel.distanthorizons.core.level.IDhServerLevel;
import com.seibel.distanthorizons.core.multiplayer.server.ServerPlayerStateManager;
import com.seibel.distanthorizons.core.wrapperInterfaces.misc.IServerPlayerWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.ILevelWrapper;
import org.jetbrains.annotations.Nullable;

public interface IDhServerWorld extends IDhWorld {
   ServerPlayerStateManager getServerPlayerStateManager();

   void addPlayer(IServerPlayerWrapper var1);

   void removePlayer(IServerPlayerWrapper var1);

   @Nullable
   default IDhServerLevel getOrLoadServerLevel(ILevelWrapper levelWrapper) {
      return (IDhServerLevel)this.getOrLoadLevel(levelWrapper);
   }
}
