package com.seibel.distanthorizons.core.level;

import com.seibel.distanthorizons.core.wrapperInterfaces.world.IClientLevelWrapper;
import com.seibel.distanthorizons.coreapi.interfaces.dependencyInjection.IBindable;

public interface IKeyedClientLevelManager extends IBindable {
   IServerKeyedClientLevel getServerKeyedLevel(IClientLevelWrapper var1);

   IServerKeyedClientLevel setServerKeyedLevel(IClientLevelWrapper var1, String var2, String var3, String var4);

   void clearKeyedLevel();

   boolean isEnabled();

   void disable();
}
