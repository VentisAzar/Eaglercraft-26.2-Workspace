package me.fzzyhmstrs.fzzy_config.registry

import com.google.common.collect.HashMultimap
import java.util.ArrayList
import java.util.Collections
import java.util.HashMap
import java.util.HashSet
import java.util.LinkedHashMap
import java.util.UUID
import java.util.Vector
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executor
import java.util.concurrent.atomic.AtomicBoolean
import java.util.function.Consumer
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.FC
import me.fzzyhmstrs.fzzy_config.annotations.Action
import me.fzzyhmstrs.fzzy_config.api.SaveType
import me.fzzyhmstrs.fzzy_config.config.Config
import me.fzzyhmstrs.fzzy_config.config.ConfigEntry
import me.fzzyhmstrs.fzzy_config.entry.EntryFlag
import me.fzzyhmstrs.fzzy_config.event.impl.EventApiImpl
import me.fzzyhmstrs.fzzy_config.impl.ConfigApiImpl
import me.fzzyhmstrs.fzzy_config.impl.ConfigApiImplClient
import me.fzzyhmstrs.fzzy_config.networking.NetworkEventsClient
import me.fzzyhmstrs.fzzy_config.screen.ConfigScreenProvider
import me.fzzyhmstrs.fzzy_config.screen.internal.ConfigBaseUpdateManager
import me.fzzyhmstrs.fzzy_config.screen.internal.ConfigScreenManager
import me.fzzyhmstrs.fzzy_config.updates.UpdateManager
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.PortingUtils
import me.fzzyhmstrs.fzzy_config.util.ThreadingUtils
import me.fzzyhmstrs.fzzy_config.util.ValidationResult
import me.fzzyhmstrs.fzzy_config.util.platform.impl.PlatformUtils
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.player.LocalPlayer
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.player.Player
import net.peanuuutz.tomlkt.TomlElement

@SourceDebugExtension(["SMAP\nClientConfigRegistry.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ClientConfigRegistry.kt\nme/fzzyhmstrs/fzzy_config/registry/ClientConfigRegistry\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 4 Maps.kt\nkotlin/collections/MapsKt__MapsKt\n*L\n1#1,401:1\n1807#2,3:402\n1586#2:406\n1661#2,3:407\n1266#2,4:419\n1586#2:423\n1661#2,3:424\n1266#2,4:436\n777#2:440\n873#2,2:441\n1#3:405\n567#4:410\n552#4,6:411\n493#4:417\n442#4:418\n518#4,7:427\n493#4:434\n442#4:435\n*S KotlinDebug\n*F\n+ 1 ClientConfigRegistry.kt\nme/fzzyhmstrs/fzzy_config/registry/ClientConfigRegistry\n*L\n195#1:402,3\n201#1:406\n201#1:407,3\n204#1:419,4\n251#1:423\n251#1:424,3\n254#1:436,4\n315#1:440\n315#1:441,2\n202#1:410\n202#1:411,6\n204#1:417\n204#1:418\n252#1:427,7\n254#1:434\n254#1:435\n*E\n"])
internal object ClientConfigRegistry {
   private final val clientConfigs: MutableMap<String, me.fzzyhmstrs.fzzy_config.registry.ClientConfigRegistry.ClientConfigEntry<*>> =
      LinkedHashMap() as java.util.Map
      private final val configScreenManagers: MutableMap<String, ConfigScreenManager> = HashMap() as java.util.Map
   private final val customPermissions: MutableMap<String, Map<String, Boolean>> = HashMap() as java.util.Map
   private final var validScopes: MutableSet<String>
   private final var validSubScopes: HashMultimap<String, String>
   private final var validCustomScopes: MutableSet<String> = HashSet() as java.util.Set
   private final var hasScrapedMetadata: AtomicBoolean = AtomicBoolean(false)
   private final val screenProviders: HashMultimap<String, ConfigScreenProvider>

   internal fun hasClientConfig(scope: String): Boolean {
      return this.getClientConfig$fzzy_config(scope) != null
   }

   internal fun getClientConfig(scope: String): Config? {
      val var10000: ClientConfigRegistry.ClientConfigEntry = clientConfigs.get(scope)
      return if (var10000 != null) var10000.config else null
   }

   internal fun getValidClientConfig(scope: String): Pair<Config?, String> {
      val var10000: java.lang.String = this.getValidConfigScope(scope)
      if (var10000 == null) {
         return Pair(null, scope)
      } else {
         val var10002: ClientConfigRegistry.ClientConfigEntry = clientConfigs.get(var10000)
         return Pair(if (var10002 != null) var10002.config else null, var10000)
      }
   }

   private fun getValidConfigScope(scope: String): String? {
      val configScopes: java.util.Set = clientConfigs.keySet()
      if (configScopes.contains(scope)) {
         return scope
      } else {
         var validScopeTry: java.lang.String = StringsKt.substringBeforeLast$default(scope, '.', null, 2, null)
         if (validScopeTry == scope) {
            return null
         } else {
            while (!configScopes.contains(validScopeTry) && StringsKt.contains$default(validScopeTry, '.', false, 2, null)) {
               validScopeTry = StringsKt.substringBeforeLast$default(validScopeTry, '.', null, 2, null)
            }

            return if (configScopes.contains(validScopeTry)) validScopeTry else null
         }
      }
   }

   internal fun receiveSync(id: String, configString: String, disconnector: Consumer<Component>) {
      if (SyncedConfigRegistry.INSTANCE.syncedConfigs$fzzy_config().containsKey(id)) {
         val var10000: SyncedConfigRegistry.SyncedConfigEntry = SyncedConfigRegistry.INSTANCE.syncedConfigs$fzzy_config().get(id)
         if (var10000 == null) {
            return
         }

         Minecraft.getInstance().execute({ 
            val var10000: java.lang.String = getValidScope$default(INSTANCE, `$id`, false, 2, null)
            if (var10000 != null) {
               val var11: ConfigScreenManager = configScreenManagers.remove(var10000)
            }

            if ((`$result`.get() as Config).saveType() === SaveType.OVERWRITE) {
               (`$result`.get() as Config).save()
            }

            if (`$result`.has(ValidationResult.Errors.INSTANCE.RESTART)) {
               FC.INSTANCE.LOGGER.info("Client prompted for a restart due to received config updates")
               FC.INSTANCE.LOGGER.info("Restart-prompting updates:")

               for (var10 in `$result`.iterate(ValidationResult.Errors.INSTANCE.RESTART)) {
                  var10.log(ValidationResult.ErrorEntry.Companion.ENTRY_INFO_LOGGER)
               }

               `$disconnector`.accept(FcText.INSTANCE.translatable("fc.networking.restart"))
               ConfigApiImpl.INSTANCE.openRestartScreen$fzzy_config()
            } else {
               try {
                  `$configEntry`.config.onSyncClient()
               } catch (var9: java.lang.Throwable) {
                  FC.INSTANCE.LOGGER.error("Error encountered with onSyncClient method of config $`$id`!", var9)
               }

               try {
                  EventApiImpl.INSTANCE.fireOnSyncClient$fzzy_config((`$result`.get() as Config).getId(), `$result`.get() as Config)
               } catch (var8: java.lang.Throwable) {
                  FC.INSTANCE.LOGGER.error("Error encountered while running onSyncClient event for config $`$id`!", var8)
               }
            }
         })
      }
   }

   internal fun receivePerms(id: String, perms: Map<String, Boolean>) {
      this.updatePerms(id, perms)
   }

   internal fun receiveUpdate(serializedConfigs: Map<String, String>, player: Player) {
      for (var4 in serializedConfigs.entrySet()) {
         val id: java.lang.String = var4.getKey() as java.lang.String
         val configString: java.lang.String = var4.getValue() as java.lang.String
         if (SyncedConfigRegistry.INSTANCE.syncedConfigs$fzzy_config().containsKey(id)) {
            val var10000: SyncedConfigRegistry.SyncedConfigEntry = SyncedConfigRegistry.INSTANCE.syncedConfigs$fzzy_config().get(id)
            if (var10000 == null) {
               return
            }

            Minecraft.getInstance()
               .execute(
                  { 
                     val var10000: java.lang.String = getValidScope$default(INSTANCE, `$id`, false, 2, null)
                     if (var10000 != null) {
                        val var10: ConfigScreenManager = configScreenManagers.remove(var10000)
                     }

                     if ((`$result`.get() as Config).saveType() === SaveType.OVERWRITE) {
                        (`$result`.get() as Config).save()
                     }

                     for (var9 in `$result`.iterate(ValidationResult.Errors.INSTANCE.ACTION)) {
                        val var11: LocalPlayer = Minecraft.getInstance().player
                        if (var11 != null) {
                           PortingUtils.INSTANCE.sendChat(var11 as Player, (var9.content as Action).clientPrompt)
                        }
                     }

                     try {
                        `$configEntry`.config.onUpdateClient()
                     } catch (var8: java.lang.Throwable) {
                        FC.INSTANCE.LOGGER
                           .error("Error encountered with onUpdateClient method of config $`$id` while receiving an update from the server!", var8)
                        }

                     try {
                        EventApiImpl.INSTANCE.fireOnUpdateClient$fzzy_config((`$result`.get() as Config).getId(), `$result`.get() as Config)
                     } catch (var7: java.lang.Throwable) {
                        FC.INSTANCE.LOGGER
                           .error("Error encountered while running onUpdateClient event for config $`$id` while receiving an update from the server!", var7)
                        }
                  }
               )
            }
      }
   }

   private fun scrape() {
      if (!hasScrapedMetadata.get()) {
         for (scope in PlatformUtils.INSTANCE.customScopes()) {
            if (scope.length() != 0) {
               if (StringsKt.contains$default(scope, ".", false, 2, null)) {
                  val scopes: java.util.List = StringsKt.split$default(scope, arrayOf("."), false, 0, 6, null)
                  validCustomScopes.add((java.lang.String)scopes.get(0))
                  if (scopes.size() > 1) {
                     validSubScopes.put(scopes.get(0), scopes.get(1))
                  }
               } else {
                  validCustomScopes.add(scope)
               }
            }
         }

         hasScrapedMetadata.set(true)
      }
   }

   @Synchronized
   internal fun getScreenScopes(): Set<String> {
      this.scrape()
      return SetsKt.plus(validScopes, validCustomScopes)
   }

   internal fun getSubScreenScopes(parentScope: String): Set<String> {
      val var10000: java.util.Set = validSubScopes.get(parentScope)
      return var10000
   }

   internal fun openScreen(scope: String) {
      val namespaceScope: java.lang.String = this.getValidScope(scope, true)
      if (namespaceScope == null) {
         FC.INSTANCE.LOGGER.error("Failed to open a FzzyConfig screen. Invalid scope provided: [$scope]")
      } else {
         var var10000: java.util.Set = screenProviders.get(namespaceScope)
         val manager: java.lang.Iterable = var10000
         var var11: Boolean
         if (var10000 is java.util.Collection && (var10000 as java.util.Collection).isEmpty()) {
            var11 = false
         } else {
            val var6: java.util.Iterator = manager.iterator()

            while (true) {
               if (!var6.hasNext()) {
                  var11 = false
                  break
               }

               if ((var6.next() as ConfigScreenProvider).openScreen(namespaceScope, scope)) {
                  var11 = true
                  break
               }
            }
         }

         if (!var11) {
            var10000 = configScreenManagers.computeIfAbsent(namespaceScope, { p0: Any ->
               `$tmp0`(p0) as ConfigScreenManager
            })
            (var10000 as ConfigScreenManager).openScreen$fzzy_config(scope)
         }
      }
   }

   internal fun isScreenOpen(scope: String): Boolean {
      val namespaceScope: java.lang.String = getValidScope$default(this, scope, false, 2, null)
      label16@
      if (namespaceScope == null) {
         FC.INSTANCE.LOGGER.error("Failed to determine if a config screen is open. Invalid scope provided: [$scope]")
         return false
      } else {
         val var10000: ConfigScreenManager = configScreenManagers.get(namespaceScope)
         return var10000 != null && var10000.isScreenOpen$fzzy_config(scope)
      }
   }

   internal fun registerScreenProvider(namespace: String, provider: ConfigScreenProvider) {
      validScopes.add(namespace)
      screenProviders.put(namespace, provider)
   }

   internal fun provideUpdateManager(scope: String): ConfigBaseUpdateManager? {
      val namespaceScope: java.lang.String = this.getValidScope(scope, true)
      label16@
      if (namespaceScope == null) {
         FC.INSTANCE.LOGGER.error("Failed to provide an update manager. Invalid scope provided: [$scope]")
         return null
      } else {
         val var10000: ConfigScreenManager = configScreenManagers.get(namespaceScope)
         return if (var10000 == null) null else var10000.provideUpdateManager$fzzy_config(scope)
      }
   }

   internal fun provideScreen(scope: String): Screen? {
      val namespaceScope: java.lang.String = this.getValidScope(scope, true)
      if (namespaceScope == null) {
         FC.INSTANCE.LOGGER.error("Failed to provide a FzzyConfig screen. Invalid scope provided: [$scope]")
         return null
      } else {
         var var10000: java.util.Set = screenProviders.get(namespaceScope)
         val var6: java.util.Iterator = var10000.iterator()

         while (true) {
            if (var6.hasNext()) {
               val var9: Screen = (var6.next() as ConfigScreenProvider).provideScreen(namespaceScope, scope)
               if (var9 == null) {
                  continue
               }

               var10000 = var9
               break
            }

            var10000 = null
            break
         }

         if (var10000 != null) {
            return var10000
         } else {
            var10000 = configScreenManagers.computeIfAbsent(namespaceScope, { p0: Any ->
               `$tmp0`(p0) as ConfigScreenManager
            })
            return (var10000 as ConfigScreenManager).provideScreen$fzzy_config(scope)
         }
      }
   }

   internal fun hasScreen(scope: String): Boolean {
      return getValidScope$default(this, scope, false, 2, null) != null
   }

   internal fun start() {
      val updates: ConcurrentHashMap = ConcurrentHashMap()
      val serverActions: Vector = Vector(2)
      val clientActions: Vector = Vector(2)
      val var10000: ThreadingUtils = ThreadingUtils.INSTANCE
      val var10002: Minecraft = Minecraft.getInstance()
      var10000.start(
         (byte)11,
         var10002 as Executor,
         { entry: ConfigEntry, result: ValidationResult ->
            if (result.isError()) {
               ValidationResult.Companion.reportTo(result, ValidationResult.ErrorEntry.Companion.ENTRY_ERROR_LOGGER)
            } else {
               val config: Config = entry.config
               val var10000: java.lang.String = config.getId().toLanguageKey()
               val update: ValidationResult = config.fileType().encode(result.get() as TomlElement)
               if (update.isError()) {
                  ValidationResult.Companion.reportTo(update, ValidationResult.ErrorEntry.Companion.ENTRY_ERROR_LOGGER)
               } else {
                  for (action in result.iterate(ValidationResult.Errors.INSTANCE.ACTION)) {
                     `$clientActions`.add(action.content)
                  }

                  if (!entry.skipSync()) {
                     `$updates`.put(var10000, update.get())
                  }

                  try {
                     entry.config.onUpdateClient()
                  } catch (var10: java.lang.Throwable) {
                     FC.INSTANCE.LOGGER.error("Error encountered with onUpdateClient method of config $var10000!", var10)
                  }

                  try {
                     EventApiImpl.INSTANCE.fireOnUpdateClient$fzzy_config(entry.config.getId(), entry.config)
                  } catch (var9: java.lang.Throwable) {
                     FC.INSTANCE.LOGGER.error("Error encountered while running onUpdateClient event for config $var10000!", var9)
                  }
               }
            }

            Unit.INSTANCE
         },
         { 
            for (action in CollectionsKt.toSet(`$serverActions`)) {
               if (Minecraft.getInstance().isLocalServer()) {
                  val var10000: LocalPlayer = Minecraft.getInstance().player
                  if (var10000 != null) {
                     PortingUtils.INSTANCE.sendChat(var10000 as Player, action.clientUpdateMessage)
                  }
               } else {
                  val var9: LocalPlayer = Minecraft.getInstance().player
                  if (var9 != null) {
                     PortingUtils.INSTANCE.sendChat(var9 as Player, action.serverUpdateMessage)
                  }
               }
            }

            for (var8 in CollectionsKt.toSet(`$clientActions`)) {
               val var10: LocalPlayer = Minecraft.getInstance().player
               if (var10 != null) {
                  PortingUtils.INSTANCE.sendChat(var10 as Player, var8.clientUpdateMessage)
               }
            }

            if (!`$updates`.isEmpty()) {
               NetworkEventsClient.INSTANCE
                  .updateServer(`$updates`, CollectionsKt.emptyList(), ConfigApiImplClient.INSTANCE.getPlayerPermissionLevel$fzzy_config())
               }

            Unit.INSTANCE
         },
         { thing: Any, config: Any, configId: java.lang.String, id: java.lang.String, annotations: java.util.List, clientOnly: Boolean ->
            val var10000: java.util.List
            if (thing is EntryFlag) {
               val `$this$filterTo$iv$iv`: java.lang.Iterable = EntryFlag.Flag.getEntries() as java.lang.Iterable
               val `destination$iv$iv`: java.util.Collection = ArrayList()

               for (`element$iv$iv` in `$this$filterTo$iv$iv`) {
                  if ((thing as EntryFlag).hasFlag(`element$iv$iv` as EntryFlag.Flag)) {
                     `destination$iv$iv`.add(`element$iv$iv`)
                  }
               }

               var10000 = `destination$iv$iv` as java.util.List
            } else {
               var10000 = EntryFlag.Flag.Companion.NONE
            }

            ConfigApiImplClient.INSTANCE
               .hasNeededPermLevel$fzzy_config(
                  thing,
                  ConfigApiImplClient.INSTANCE.getPlayerPermissionLevel$fzzy_config(),
                  config,
                  configId,
                  id,
                  annotations,
                  clientOnly,
                  CollectionsKt.toMutableList(var10000),
                  INSTANCE.getPerms$fzzy_config()
               )
            }
      )
   }

   internal fun getPerms(): Map<String, Map<String, Boolean>> {
      return HashMap<>(customPermissions)
   }

   internal fun getPermsRef(): Map<String, Map<String, Boolean>> {
      return customPermissions
   }

   private fun updatePerms(id: String, perms: Map<String, Boolean>) {
      customPermissions.put(id, perms)
   }

   internal fun handleForwardedUpdate(update: String, player: UUID, scope: String, summary: String) {
      val namespaceScope: java.lang.String = getValidScope$default(this, scope, false, 2, null)
      if (namespaceScope == null) {
         FC.INSTANCE.LOGGER.error("Failed to handle a forwarded setting. Invalid scope provided: [$scope]")
      } else {
         val manager: ConfigScreenManager = configScreenManagers.get(namespaceScope)
         if (manager == null) {
            FC.INSTANCE.LOGGER.error("Failed to handle a forwarded setting. Unknown scope provided: [$scope]")
         } else {
            manager.receiveForwardedUpdate$fzzy_config(update, player, scope, summary)
         }
      }
   }

   private fun getValidScope(scope: String, useCustom: Boolean = false): String? {
      val scopes: java.util.Set = if (useCustom) this.getScreenScopes$fzzy_config() else validScopes
      if (scopes.contains(scope)) {
         return scope
      } else {
         var validScopeTry: java.lang.String = StringsKt.substringBeforeLast$default(scope, '.', null, 2, null)
         if (validScopeTry == scope) {
            return null
         } else {
            while (!scopes.contains(validScopeTry) && StringsKt.contains$default(validScopeTry, '.', false, 2, null)) {
               validScopeTry = StringsKt.substringBeforeLast$default(validScopeTry, '.', null, 2, null)
            }

            return if (scopes.contains(validScopeTry)) validScopeTry else null
         }
      }
   }

   @Synchronized
   internal fun <T : Config> registerConfig(config: T, baseConfig: T, configCreator: () -> T, noGui: Boolean) {
      if (!noGui) {
         val var10000: java.lang.String = config.getId().getNamespace()
         validScopes.add(var10000)
         validSubScopes.put(var10000, config.getId().getPath())
         if (configScreenManagers.containsKey(var10000)) {
            configScreenManagers.remove(var10000)
         }
      }

      val var8: java.lang.String = config.getId().toLanguageKey()
      SyncedConfigRegistry.INSTANCE.notServerOnly$fzzy_config(var8)
      val entry: ClientConfigRegistry.ClientConfigEntry = ClientConfigRegistry.ClientConfigEntry<>(config, baseConfig, configCreator, noGui)
      clientConfigs.put(var8, entry)
      ThreadingUtils.INSTANCE.register(entry)
      EventApiImpl.INSTANCE.fireOnRegisteredClient$fzzy_config(config.getId(), config)
   }

   @JvmStatic
   fun {
      val var10000: java.util.Set = Collections.synchronizedSet(HashSet())
      validScopes = var10000
      val var0: HashMultimap = HashMultimap.create()
      validSubScopes = var0
      val var1: HashMultimap = HashMultimap.create()
      screenProviders = var1
   }

   private class ClientConfigEntry<T extends Config>(_active: Any, base: Any, configCreator: () -> Any, noGui: Boolean) : ConfigEntry<T> {
      private final val _active: Any
      public final val base: Any
      public open val configCreator: () -> Any
      public final val noGui: Boolean

      public final var i: Boolean
         internal set

      public open val client: Boolean

      init {
         this._active = (T)_active
         this.base = (T)base
         this.configCreator = configCreator
         this.noGui = noGui
         this.client = true
      }

      public override fun skipSync(): Boolean {
         if (this.base.saveType() != SaveType.SEPARATE) {
            val var10000: SyncedConfigRegistry = SyncedConfigRegistry.INSTANCE
            val var10001: java.lang.String = this.base.getId().toLanguageKey()
            if (var10000.hasConfig$fzzy_config(var10001)) {
               return false
            }
         }

         return true
      }

      public open val config: Any
         public open get() {
            if (!this.i) {
               this.i = true
               UpdateManager.Base.applyKeys(this._active)
            }

            return this._active
         }

   }
}
