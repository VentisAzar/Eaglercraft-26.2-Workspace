package me.fzzyhmstrs.fzzy_config.event.impl

import java.util.ArrayList
import java.util.HashMap
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.FC
import me.fzzyhmstrs.fzzy_config.config.Config
import me.fzzyhmstrs.fzzy_config.event.api.EventApi
import me.fzzyhmstrs.fzzy_config.event.api.OnRegisteredClientListener
import me.fzzyhmstrs.fzzy_config.event.api.OnRegisteredServerListener
import me.fzzyhmstrs.fzzy_config.event.api.OnSyncClientListener
import me.fzzyhmstrs.fzzy_config.event.api.OnSyncServerListener
import me.fzzyhmstrs.fzzy_config.event.api.OnUpdateClientListener
import me.fzzyhmstrs.fzzy_config.event.api.OnUpdateServerListener
import me.fzzyhmstrs.fzzy_config.event.api.ServerUpdateContext
import me.fzzyhmstrs.fzzy_config.impl.ConfigApiImpl
import net.minecraft.resources.Identifier
import net.minecraft.server.level.ServerPlayer

@SourceDebugExtension(["SMAP\nEventApiImpl.kt\nKotlin\n*S Kotlin\n*F\n+ 1 EventApiImpl.kt\nme/fzzyhmstrs/fzzy_config/event/impl/EventApiImpl\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,133:1\n1915#2,2:134\n1915#2,2:136\n1#3:138\n*S KotlinDebug\n*F\n+ 1 EventApiImpl.kt\nme/fzzyhmstrs/fzzy_config/event/impl/EventApiImpl\n*L\n123#1:134,2\n129#1:136,2\n*E\n"])
internal object EventApiImpl : EventApi {
   private final val onSyncClientListeners: MutableList<OnSyncClientListener> = ArrayList() as java.util.List
   private final val onSyncServerListeners: MutableList<OnSyncServerListener> = ArrayList() as java.util.List
   private final val onUpdateClientListeners: MutableList<OnUpdateClientListener> = ArrayList() as java.util.List

   @Deprecated(message = "Soft-remove by 0.8.0, remove by 0.9.0")
   private final val onUpdateServerListeners: MutableList<OnUpdateServerListener> = ArrayList() as java.util.List

   private final val onUpdateServerListenersNew: MutableList<me.fzzyhmstrs.fzzy_config.event.api.v2.OnUpdateServerListener> = ArrayList() as java.util.List
   private final val onRegisteredClientListeners: MutableMap<Identifier, MutableList<OnRegisteredClientListener>> = HashMap() as java.util.Map
   private final val onRegisteredServerListeners: MutableMap<Identifier, MutableList<OnRegisteredServerListener>> = HashMap() as java.util.Map

   public override fun onSyncClient(listener: OnSyncClientListener) {
      onSyncClientListeners.add(listener)
   }

   public override fun onSyncServer(listener: OnSyncServerListener) {
      onSyncServerListeners.add(listener)
   }

   public override fun onUpdateClient(listener: OnUpdateClientListener) {
      onUpdateClientListeners.add(listener)
   }

   @Deprecated(message = "Soft-remove by 0.8.0, remove by 0.9.0")
   public override fun onUpdateServer(listener: OnUpdateServerListener) {
      onUpdateServerListeners.add(listener)
   }

   public override fun onUpdateServer(listener: me.fzzyhmstrs.fzzy_config.event.api.v2.OnUpdateServerListener) {
      onUpdateServerListenersNew.add(listener)
   }

   public override fun onRegisteredClient(configId: Identifier, listener: OnRegisteredClientListener) {
      if (ConfigApiImpl.INSTANCE.isClientConfigLoaded$fzzy_config(configId)) {
         val config: Config = ConfigApiImpl.INSTANCE.getClientConfig$fzzy_config(configId)
         if (config == null) {
            FC.INSTANCE.LOGGER.error("Unexpected error encountered while listening to client config registration: Config $configId was null")
            return
         }

         listener.onRegistered(config)
      } else {
         onRegisteredClientListeners.compute(configId, { p0: Any, p1: Any ->
            `$tmp0`(p0, p1) as java.util.List
         })
      }
   }

   public override fun onRegisteredServer(configId: Identifier, listener: OnRegisteredServerListener) {
      if (ConfigApiImpl.INSTANCE.isSyncedConfigLoaded$fzzy_config(configId)) {
         val config: Config = ConfigApiImpl.INSTANCE.getSyncedConfig$fzzy_config(configId)
         if (config == null) {
            FC.INSTANCE.LOGGER.error("Unexpected error encountered while listening to server config registration: Config $configId was null")
            return
         }

         listener.onRegistered(config)
      } else {
         onRegisteredServerListeners.compute(configId, { p0: Any, p1: Any ->
            `$tmp0`(p0, p1) as java.util.List
         })
      }
   }

   internal fun fireOnSyncClient(id: Identifier, config: Config) {
      for (listener in onSyncClientListeners) {
         listener.onSync(id, config)
      }
   }

   internal fun fireOnSyncServer(id: Identifier, config: Config) {
      for (listener in onSyncServerListeners) {
         listener.onSync(id, config)
      }
   }

   internal fun fireOnUpdateClient(id: Identifier, config: Config) {
      for (listener in onUpdateClientListeners) {
         listener.onChanged(id, config)
      }
   }

   @Deprecated(message = "Soft-remove by 0.8.0, remove by 0.9.0")
   internal fun fireOnUpdateServer(id: Identifier, config: Config, player: ServerPlayer) {
      for (listener in onUpdateServerListeners) {
         listener.onChanged(id, config, player)
      }
   }

   internal fun fireOnUpdateServer(id: Identifier, config: Config, context: ServerUpdateContext) {
      val player: ServerPlayer = context.getPlayer()
      if (player != null) {
         this.fireOnUpdateServer$fzzy_config(id, config, player)
      }

      for (listener in onUpdateServerListenersNew) {
         listener.onChanged(id, config, context)
      }
   }

   internal fun fireOnRegisteredClient(id: Identifier, config: Config) {
      val var10000: java.util.List = onRegisteredClientListeners.get(id)
      if (var10000 != null) {
         for (`element$iv` in var10000) {
            (`element$iv` as OnRegisteredClientListener).onRegistered(config)
         }
      }
   }

   internal fun fireOnRegisteredServer(id: Identifier, config: Config) {
      val var10000: java.util.List = onRegisteredServerListeners.get(id)
      if (var10000 != null) {
         for (`element$iv` in var10000) {
            (`element$iv` as OnRegisteredServerListener).onRegistered(config)
         }
      }
   }
}
