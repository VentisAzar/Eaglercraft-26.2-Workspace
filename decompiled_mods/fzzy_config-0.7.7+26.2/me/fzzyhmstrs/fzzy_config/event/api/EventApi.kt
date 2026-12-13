package me.fzzyhmstrs.fzzy_config.event.api

import net.minecraft.resources.Identifier

public interface EventApi {
   public abstract fun onSyncClient(listener: OnSyncClientListener) {
   }

   public abstract fun onSyncServer(listener: OnSyncServerListener) {
   }

   public abstract fun onUpdateClient(listener: OnUpdateClientListener) {
   }

   @Deprecated(message = "Scheduled for removal 0.9.0. Will stop functioning by 0.8.0. Will not crash in 0.8.0, but will not be wired in any more. Replace with the version that uses a V2 input. This may not be called in all cases, potentially skipping needed events")
   public abstract fun onUpdateServer(listener: OnUpdateServerListener) {
   }

   public abstract fun onUpdateServer(listener: me.fzzyhmstrs.fzzy_config.event.api.v2.OnUpdateServerListener) {
   }

   public abstract fun onRegisteredClient(configId: Identifier, listener: OnRegisteredClientListener) {
   }

   public abstract fun onRegisteredServer(configId: Identifier, listener: OnRegisteredServerListener) {
   }
}
