package com.seibel.distanthorizons.api.methods.events.abstractEvents;

import com.seibel.distanthorizons.api.methods.events.interfaces.IDhApiEvent;
import com.seibel.distanthorizons.api.methods.events.interfaces.IDhApiEventParam;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiEventParam;

public abstract class DhApiEBeforeRenderDataCacheClearEvent implements IDhApiEvent<DhApiEBeforeRenderDataCacheClearEvent.EventParam> {
   public abstract void onRenderCacheCleared(DhApiEventParam<DhApiEBeforeRenderDataCacheClearEvent.EventParam> var1);

   @Override
   public final void fireEvent(DhApiEventParam<DhApiEBeforeRenderDataCacheClearEvent.EventParam> event) {
      this.onRenderCacheCleared(event);
   }

   public static class EventParam implements IDhApiEventParam {
      public DhApiEBeforeRenderDataCacheClearEvent.EventParam copy() {
         return new DhApiEBeforeRenderDataCacheClearEvent.EventParam();
      }
   }
}
