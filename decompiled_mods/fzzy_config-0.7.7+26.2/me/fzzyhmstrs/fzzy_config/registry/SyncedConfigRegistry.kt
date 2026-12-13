package me.fzzyhmstrs.fzzy_config.registry

import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.HashMap
import java.util.LinkedHashMap
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executor
import java.util.function.BiConsumer
import java.util.function.BiPredicate
import java.util.function.Consumer
import java.util.function.Function
import java.util.function.Predicate
import kotlin.reflect.KFunction
import me.fzzyhmstrs.fzzy_config.FC
import me.fzzyhmstrs.fzzy_config.annotations.Action
import me.fzzyhmstrs.fzzy_config.api.ConfigApi
import me.fzzyhmstrs.fzzy_config.api.RegisterType
import me.fzzyhmstrs.fzzy_config.api.SaveType
import me.fzzyhmstrs.fzzy_config.config.Config
import me.fzzyhmstrs.fzzy_config.config.ConfigEntry
import me.fzzyhmstrs.fzzy_config.event.api.ServerUpdateContext
import me.fzzyhmstrs.fzzy_config.event.impl.EventApiImpl
import me.fzzyhmstrs.fzzy_config.impl.ConfigApiImpl
import me.fzzyhmstrs.fzzy_config.impl.PermResult
import me.fzzyhmstrs.fzzy_config.networking.ConfigPermissionsS2CCustomPayload
import me.fzzyhmstrs.fzzy_config.networking.ConfigSyncS2CCustomPayload
import me.fzzyhmstrs.fzzy_config.networking.ConfigUpdateS2CCustomPayload
import me.fzzyhmstrs.fzzy_config.networking.DynamicIdsS2CCustomPayload
import me.fzzyhmstrs.fzzy_config.networking.NetworkEvents
import me.fzzyhmstrs.fzzy_config.networking.SettingForwardCustomPayload
import me.fzzyhmstrs.fzzy_config.networking.api.NetworkApi
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.PortingUtils
import me.fzzyhmstrs.fzzy_config.util.ThreadingUtils
import me.fzzyhmstrs.fzzy_config.util.ValidationResult
import me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIdentifier
import net.minecraft.network.chat.ClickEvent
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Style
import net.minecraft.network.chat.ClickEvent.RunCommand
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type
import net.minecraft.resources.Identifier
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.players.PlayerList
import net.minecraft.world.entity.player.Player
import net.peanuuutz.tomlkt.TomlElement

internal object SyncedConfigRegistry {
   private final val syncedConfigs: MutableMap<String, me.fzzyhmstrs.fzzy_config.registry.SyncedConfigRegistry.SyncedConfigEntry<*>> =
      HashMap() as java.util.Map
      private final val quarantinedUpdates: Object2ObjectLinkedOpenHashMap<String, me.fzzyhmstrs.fzzy_config.registry.SyncedConfigRegistry.QuarantinedUpdate> =
      Object2ObjectLinkedOpenHashMap()

   internal fun syncedConfigs(): Map<String, me.fzzyhmstrs.fzzy_config.registry.SyncedConfigRegistry.SyncedConfigEntry<*>> {
      return syncedConfigs
   }

   internal fun manualSync(config: Config, server: MinecraftServer) {
      val var10000: java.lang.String = config.getId().toLanguageKey()
      val id: java.lang.String = var10000
      val var11: SyncedConfigRegistry.SyncedConfigEntry = syncedConfigs.get(var10000)
      if (var11 != null) {
         val configEntry: SyncedConfigRegistry.SyncedConfigEntry = var11
         if (var11.skipSync()) {
            FC.INSTANCE.LOGGER.error("syncConfig called on a non-syncing config [$var10000]")
         }

         for (var12 in server.getPlayerList().getPlayers()) {
            val player: ServerPlayer = var12 as ServerPlayer
            val var13: NetworkApi = ConfigApi.INSTANCE.network()
            val var10001: Identifier = ConfigSyncS2CCustomPayload.Companion.type.id()
            if (var13.canSend(var10001, player as Player) && !configEntry.skipSync()) {
               ConfigApi.INSTANCE
                  .network()
                  .send(
                     ValidationResult.Companion
                        .map(
                           ConfigApiImpl.serializeConfigSafe$fzzy_config$default(
                              ConfigApiImpl.INSTANCE,
                              configEntry.config,
                              "Error(s) encountered serializing config for S2C configuration sync.",
                              (byte)0,
                              null,
                              8,
                              null
                           ),
                           { it: java.lang.String ->
                              ConfigSyncS2CCustomPayload(`$id`, it)
                           }
                        )
                        .log(ValidationResult.ErrorEntry.Companion.ENTRY_ERROR_LOGGER)
                        .get(),
                     player as Player
                  )

               try {
                  configEntry.config.onSyncServer()
               } catch (var10: java.lang.Throwable) {
                  FC.INSTANCE.LOGGER.error("Error encountered with login onSyncServer method of config $id!", var10)
               }

               try {
                  EventApiImpl.INSTANCE.fireOnSyncServer$fzzy_config(configEntry.getId(), configEntry.config)
               } catch (var9: java.lang.Throwable) {
                  FC.INSTANCE.LOGGER.error("Error encountered while running login onSyncServer event for config $id!", var9)
               }
            }
         }
      }
   }

   internal fun onConfigure(canSender: Predicate<Type<*>>, sender: Consumer<CustomPacketPayload>) {
      if (canSender.test(ConfigSyncS2CCustomPayload.Companion.type)) {
         for (var4 in syncedConfigs.entrySet()) {
            val id: java.lang.String = var4.getKey() as java.lang.String
            val configEntry: SyncedConfigRegistry.SyncedConfigEntry = var4.getValue() as SyncedConfigRegistry.SyncedConfigEntry
            if (!configEntry.skipSync()) {
               sender.accept(
                  ValidationResult.Companion
                     .map(
                        ConfigApiImpl.serializeConfigSafe$fzzy_config$default(
                           ConfigApiImpl.INSTANCE,
                           configEntry.config,
                           "Error(s) encountered serializing config for S2C configuration sync.",
                           (byte)0,
                           null,
                           8,
                           null
                        ),
                        { it: java.lang.String ->
                           ConfigSyncS2CCustomPayload(`$id`, it)
                        }
                     )
                     .log(ValidationResult.ErrorEntry.Companion.ENTRY_ERROR_LOGGER)
                     .get()
               )

               try {
                  configEntry.config.onSyncServer()
               } catch (var10: java.lang.Throwable) {
                  FC.INSTANCE.LOGGER.error("Error encountered with login onSyncServer method of config $id!", var10)
               }

               try {
                  EventApiImpl.INSTANCE.fireOnSyncServer$fzzy_config(configEntry.getId(), configEntry.config)
               } catch (var9: java.lang.Throwable) {
                  FC.INSTANCE.LOGGER.error("Error encountered while running login onSyncServer event for config $id!", var9)
               }
            }
         }
      }
   }

   internal fun onJoin(
      player: ServerPlayer,
      server: MinecraftServer,
      canSender: BiPredicate<ServerPlayer, Type<*>>,
      sender: BiConsumer<ServerPlayer, CustomPacketPayload>
   ) {
      if (server.isSingleplayer()) {
         ValidatedIdentifier.Companion.createSpSyncs$fzzy_config(PortingUtils.INSTANCE.getDynamicManager(player))
      } else {
         if (canSender.test(player, ConfigPermissionsS2CCustomPayload.Companion.type)) {
            for (var6 in syncedConfigs.entrySet()) {
               val sync: java.lang.String = var6.getKey() as java.lang.String
               val configEntry: SyncedConfigRegistry.SyncedConfigEntry = var6.getValue() as SyncedConfigRegistry.SyncedConfigEntry
               if (!configEntry.skipSync()) {
                  sender.accept(
                     player,
                     ConfigPermissionsS2CCustomPayload(sync, ConfigApiImpl.INSTANCE.generatePermissionsReport$fzzy_config(player, configEntry.config, (byte)0))
                  )
               }
            }
         }

         if (canSender.test(player, DynamicIdsS2CCustomPayload.Companion.type)) {
            val var11: java.util.List = ValidatedIdentifier.Companion.createSyncs$fzzy_config(PortingUtils.INSTANCE.getDynamicManager(player))
            if (!var11.isEmpty()) {
               for (var13 in var11) {
                  sender.accept(player, var13)
               }
            }
         }
      }
   }

   internal fun onEndDataReload(
      players: List<ServerPlayer>,
      canSender: BiPredicate<ServerPlayer, Type<*>>,
      sender: BiConsumer<ServerPlayer, CustomPacketPayload>
   ) {
      for (player in players) {
         val var10000: MinecraftServer = player.level().getServer()
         if (var10000 != null && var10000.isSingleplayer()) {
            ValidatedIdentifier.Companion.createSpSyncs$fzzy_config(PortingUtils.INSTANCE.getDynamicManager(player))
         } else if (canSender.test(player, ConfigSyncS2CCustomPayload.Companion.type)) {
            for (var7 in syncedConfigs.entrySet()) {
               val sync: java.lang.String = var7.getKey() as java.lang.String
               val configEntry: SyncedConfigRegistry.SyncedConfigEntry = var7.getValue() as SyncedConfigRegistry.SyncedConfigEntry
               if (!configEntry.skipSync()) {
                  sender.accept(
                     player,
                     ValidationResult.Companion
                        .map(
                           ConfigApiImpl.serializeConfigSafe$fzzy_config$default(
                              ConfigApiImpl.INSTANCE,
                              configEntry.config,
                              "Error encountered serializing config for S2C data reload sync.",
                              (byte)0,
                              null,
                              8,
                              null
                           ),
                           { it: java.lang.String ->
                              ConfigSyncS2CCustomPayload(`$id`, it)
                           }
                        )
                        .log(ValidationResult.ErrorEntry.Companion.ENTRY_ERROR_LOGGER)
                        .get()
                  )
                  if (canSender.test(player, ConfigPermissionsS2CCustomPayload.Companion.type)) {
                     sender.accept(
                        player,
                        ConfigPermissionsS2CCustomPayload(sync, ConfigApiImpl.INSTANCE.generatePermissionsReport$fzzy_config(player, configEntry, (byte)0))
                     )

                     try {
                        configEntry.config.onSyncServer()
                     } catch (var15: java.lang.Throwable) {
                        FC.INSTANCE.LOGGER.error("Error encountered with reload onSyncServer method of config $sync, for player $player!", var15)
                     }

                     try {
                        EventApiImpl.INSTANCE.fireOnSyncServer$fzzy_config(configEntry.getId(), configEntry.config)
                     } catch (var14: java.lang.Throwable) {
                        FC.INSTANCE.LOGGER.error("Error encountered while running reload onSyncServer event for config $sync, for player $player!", var14)
                     }
                  }
               }
            }

            val var16: java.util.List = ValidatedIdentifier.Companion.createSyncs$fzzy_config(PortingUtils.INSTANCE.getDynamicManager(player))
            if (!var16.isEmpty()) {
               for (var18 in var16) {
                  sender.accept(player, var18)
               }
            }
         }
      }
   }

   internal fun receiveConfigUpdate(
      serializedConfigs: Map<String, String>,
      server: MinecraftServer,
      serverPlayer: ServerPlayer,
      clientPerm: Int,
      changes: List<String>,
      canSender: BiPredicate<ServerPlayer, Type<*>>,
      sender: BiConsumer<ServerPlayer, CustomPacketPayload>
   ) {
      val successfulUpdates: java.util.Map = LinkedHashMap()
      val formatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")

      for (player in serializedConfigs.entrySet()) {
         val newPayload: java.lang.String = player.getKey() as java.lang.String
         val configString: java.lang.String = player.getValue() as java.lang.String
         val configEntry: SyncedConfigRegistry.SyncedConfigEntry = syncedConfigs.get(newPayload)
         if (configEntry == null) {
            FC.INSTANCE.LOGGER.error("Config $newPayload wasn't found!, Skipping update")
         } else {
            if (!server.isSingleplayer()) {
               val result: ValidationResult = ConfigApiImpl.INSTANCE
                  .validatePermissions$fzzy_config(serverPlayer, newPayload, configEntry.config, configString, clientPerm)
                  if (result.isError()) {
                  FC.INSTANCE.LOGGER
                     .error(
                        "Player [${serverPlayer.getName()}] may have tried to cheat changes onto the Server Config! Problem settings found: ${CollectionsKt.joinToString$default(
                           result.get() as java.lang.Iterable, " | ", null, null, 0, null, null, 62, null
                        )}"
                     )
                     FC.INSTANCE.LOGGER
                     .error(
                        "This update has not been applied, and has been moved to quarantine. Use the configure_update command to inspect and permit or deny the update."
                     )
                     FC.INSTANCE.LOGGER
                     .warn("If no action is taken, the quarantined update will be flushed on the next server restart, and its changes will not be applied")
                     ConfigApiImpl.INSTANCE.printChangeHistory$fzzy_config(changes, serializedConfigs.keySet().toString(), serverPlayer as Player)
                  val var10002: UUID = serverPlayer.getUUID()
                  (quarantinedUpdates as java.util.Map)
                     .put(
                        "$newPayload @${serverPlayer.getName().getString()} @${formatter.format(
                           LocalDateTime.ofInstant(Instant.ofEpochMilli(System.currentTimeMillis()), ZoneId.systemDefault())
                        )}",
                        SyncedConfigRegistry.QuarantinedUpdate(var10002, changes, newPayload, configString)
                     )
                     if (quarantinedUpdates.size() > 128) {
                     quarantinedUpdates.pollFirstEntry()
                  }

                  for (var10000 in server.getPlayerList().getPlayers()) {
                     val playerx: ServerPlayer = var10000 as ServerPlayer
                     if (ConfigApiImpl.INSTANCE.isConfigAdmin$fzzy_config(var10000 as ServerPlayer, configEntry.config)) {
                        val var10001: FcText = FcText.INSTANCE
                        val var20: Array<Any> = arrayOfNulls(1)
                        val var10005: Component = serverPlayer.getName()
                        var20[0] = var10005
                        playerx.sendSystemMessage(var10001.translate("fc.networking.permission.cheat", var20) as Component, false)
                     }

                     playerx.sendSystemMessage(FcText.INSTANCE.translate("fc.command.accept").withStyle({ s: Style ->
                        s.withClickEvent(RunCommand("/configure_update \"$`$id`\" inspect") as ClickEvent)
                     }) as Component, false)
                     playerx.sendSystemMessage(FcText.INSTANCE.translate("fc.command.accept").withStyle({ s: Style ->
                        s.withClickEvent(RunCommand("/configure_update \"$`$id`\" accept") as ClickEvent)
                     }) as Component, false)
                     playerx.sendSystemMessage(FcText.INSTANCE.translate("fc.command.accept").withStyle({ s: Style ->
                        s.withClickEvent(RunCommand("/configure_update \"$`$id`\" reject") as ClickEvent)
                     }) as Component, false)
                  }
                  continue
               }
            }

            val var24: ValidationResult = ConfigApiImpl.INSTANCE
               .deserializeUpdate$fzzy_config(configEntry.config, configString, "Error(s) encountered while receiving config update for $newPayload", (byte)10)
               .log(ValidationResult.ErrorEntry.Companion.ENTRY_ERROR_LOGGER)
               (var24.get() as Config).save()
            if (var24.test(ValidationResult.Errors.INSTANCE.ACTION, { it: ValidationResult.ErrorEntry.Entry ->
               (it.content as Action).restartPrompt
            })) {
               FC.INSTANCE.LOGGER
                  .warn(
                     "The server has received a config update that may require a restart. Connected clients have been automatically updated and notified of the potential for restart."
                  )
                  if (var24.has(ValidationResult.Errors.INSTANCE.RESTART)) {
                  FC.INSTANCE.LOGGER.info("Server prompted for a restart due to received config changes")
                  FC.INSTANCE.LOGGER.info("Restart-prompting changes:")

                  for (record in var24.iterate(ValidationResult.Errors.INSTANCE.RESTART)) {
                     record.log(ValidationResult.ErrorEntry.Companion.ENTRY_INFO_LOGGER)
                  }
               }
            }

            successfulUpdates.put(newPayload, configString)
            server.execute({ 
               val context: ServerUpdateContext = ServerUpdateContext(`$server`, `$serverPlayer`)

               try {
                  `$configEntry`.config.onUpdateServer(context)
               } catch (var7: java.lang.Throwable) {
                  FC.INSTANCE.LOGGER.error("Error encountered with onUpdateServer method of config $`$id`!", var7)
               }

               try {
                  EventApiImpl.INSTANCE.fireOnUpdateServer$fzzy_config(`$configEntry`.getId(), `$configEntry`.config, context)
               } catch (var6: java.lang.Throwable) {
                  FC.INSTANCE.LOGGER.error("Error encountered while running onUpdateServer event for config $`$id`!", var6)
               }
            })
         }
      }

      if (!server.isSingleplayer()) {
         for (var27 in server.getPlayerList().getPlayers()) {
            val var22: ServerPlayer = var27 as ServerPlayer
            if (!(var27 as ServerPlayer == serverPlayer) && canSender.test(var27 as ServerPlayer, ConfigUpdateS2CCustomPayload.Companion.type)) {
               sender.accept(var22, ConfigUpdateS2CCustomPayload(successfulUpdates))
            }
         }
      }

      ConfigApiImpl.INSTANCE.printChangeHistory$fzzy_config(changes, serializedConfigs.keySet().toString(), serverPlayer as Player)
   }

   internal fun receiveSettingForward(
      uuid: UUID,
      player: ServerPlayer,
      scope: String,
      update: String,
      summary: String,
      canSender: BiPredicate<ServerPlayer, Type<*>>,
      sender: BiConsumer<ServerPlayer, CustomPacketPayload>
   ) {
      val var10000: MinecraftServer = player.level().getServer()
      if (var10000 != null) {
         val var9: PlayerList = var10000.getPlayerList()
         if (var9 != null) {
            val var10: ServerPlayer = var9.getPlayer(uuid)
            if (var10 != null) {
               if (!canSender.test(var10, SettingForwardCustomPayload.Companion.type)) {
                  player.sendSystemMessage(FcText.INSTANCE.translate("fc.config.forwarded_error.s2c") as Component)
                  return
               }

               val var10005: UUID = player.getUUID()
               sender.accept(var10, SettingForwardCustomPayload(update, var10005, scope, summary))
               return
            }
         }
      }
   }

   internal fun quarantineList(): Set<String> {
      val var10000: java.util.Set = quarantinedUpdates.keySet()
      return var10000
   }

   internal fun inspectQuarantine(id: String, nameFinder: Function<UUID, Component?>, messageSender: Consumer<Component>) {
      val var10000: SyncedConfigRegistry.QuarantinedUpdate = quarantinedUpdates.get(id) as SyncedConfigRegistry.QuarantinedUpdate
      if (var10000 != null) {
         messageSender.accept(FcText.INSTANCE.translate("fc.command.config"))
         messageSender.accept(FcText.INSTANCE.translate(var10000.configId))
         messageSender.accept(FcText.INSTANCE.translate("fc.command.player"))
         val var10001: FcText = FcText.INSTANCE
         val var10002: java.lang.String = var10000.playerUuid.toString()
         messageSender.accept(var10001.lit(var10002))
         val var9: Component = nameFinder.apply(var10000.playerUuid) as Component
         if (var9 != null) {
            messageSender.accept(var9)
         }

         messageSender.accept(FcText.INSTANCE.translate("fc.command.history"))

         for (str in var10000.changeHistory) {
            messageSender.accept(FcText.INSTANCE.lit(str))
         }

         messageSender.accept(FcText.INSTANCE.translate("fc.command.accept").withStyle({ s: Style ->
            s.withClickEvent(RunCommand("/configure_update \"$`$id`\" accept") as ClickEvent)
         }))
         messageSender.accept(FcText.INSTANCE.translate("fc.command.reject").withStyle({ s: Style ->
            s.withClickEvent(RunCommand("/configure_update \"$`$id`\" reject") as ClickEvent)
         }))
      }
   }

   internal fun acceptQuarantine(id: String, server: MinecraftServer) {
      val var10000: SyncedConfigRegistry.QuarantinedUpdate = quarantinedUpdates.get(id) as SyncedConfigRegistry.QuarantinedUpdate
      if (var10000 != null) {
         val quarantinedUpdate: SyncedConfigRegistry.QuarantinedUpdate = var10000
         val configEntry: SyncedConfigRegistry.SyncedConfigEntry = syncedConfigs.get(var10000.configId)
         val player: ServerPlayer = server.getPlayerList().getPlayer(var10000.playerUuid)
         if (configEntry != null) {
            val result: ValidationResult = ConfigApiImpl.INSTANCE
               .deserializeUpdate$fzzy_config(configEntry.config, var10000.configString, "Error(s) encountered while receiving config update for $id", (byte)10)
               .log(ValidationResult.ErrorEntry.Companion.ENTRY_ERROR_LOGGER)
               (result.get() as Config).save()
            if (result.test(ValidationResult.Errors.INSTANCE.ACTION, { it: ValidationResult.ErrorEntry.Entry ->
               (it.content as Action).restartPrompt
            })) {
               FC.INSTANCE.LOGGER
                  .warn(
                     "A quarantined update has been accepted that may require a restart. Connected clients have been automatically updated and notified of the potential for restart."
                  )
                  if (result.has(ValidationResult.Errors.INSTANCE.RESTART)) {
                  FC.INSTANCE.LOGGER.info("Quarantined update requires a restart due to received config changes")
                  FC.INSTANCE.LOGGER.info("Restart-prompting updates:")

                  for (var8 in result.iterate(ValidationResult.Errors.INSTANCE.RESTART)) {
                     var8.log(ValidationResult.ErrorEntry.Companion.ENTRY_INFO_LOGGER)
                  }
               }
            }

            for (var19 in server.getPlayerList().getPlayers()) {
               val var16: ServerPlayer = var19 as ServerPlayer
               if (!(var19 as ServerPlayer == player) && NetworkEvents.INSTANCE.canSend(var19 as ServerPlayer, ConfigUpdateS2CCustomPayload.Companion.type)) {
                  NetworkEvents.INSTANCE
                     .send(var16, ConfigUpdateS2CCustomPayload(MapsKt.mapOf(TuplesKt.to(quarantinedUpdate.configId, quarantinedUpdate.configString))))
                  }
            }
         }

         if (player != null) {
            if (NetworkEvents.INSTANCE.canSend(player, ConfigPermissionsS2CCustomPayload.Companion.type)) {
               for (var10 in syncedConfigs.entrySet()) {
                  NetworkEvents.INSTANCE
                     .send(
                        player,
                        ConfigPermissionsS2CCustomPayload(
                           var10.getKey() as java.lang.String,
                           ConfigApiImpl.INSTANCE
                              .generatePermissionsReport$fzzy_config(player, var10.getValue() as SyncedConfigRegistry.SyncedConfigEntry, (byte)0)
                        )
                     )
                  }
            }
         }

         quarantinedUpdates.remove(id)
      }
   }

   internal fun rejectQuarantine(id: String) {
      quarantinedUpdates.remove(id)
   }

   internal fun start(server: MinecraftServer) {
      val updates: ConcurrentHashMap = ConcurrentHashMap()
      ThreadingUtils.INSTANCE
         .start(
            (byte)1,
            server as Executor,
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
                     if (!entry.skipSync()) {
                        `$updates`.put(var10000, update.get())
                     }

                     val var12: java.util.List = `$server`.getPlayerList().getPlayers()
                     val context: ServerUpdateContext = ServerUpdateContext(`$server`, CollectionsKt.getOrNull(var12, 0) as ServerPlayer)

                     try {
                        entry.config.onUpdateServer(context)
                     } catch (var11: java.lang.Throwable) {
                        FC.INSTANCE.LOGGER.error("Error encountered with onUpdateServer method of config $var10000!", var11)
                     }

                     try {
                        EventApiImpl.INSTANCE.fireOnUpdateServer$fzzy_config(entry.config.getId(), entry.config, context)
                     } catch (var10: java.lang.Throwable) {
                        FC.INSTANCE.LOGGER.error("Error encountered while running onUpdateServer event for config $var10000!", var10)
                     }
                  }
               }

               Unit.INSTANCE
            },
            { 
               // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
               // java.lang.IllegalStateException: Anonymous class does not have Class Kotlin metadata
               //   at org.vineflower.kotlin.KotlinWriter.writeClassDefinition(KotlinWriter.java:742)
               //   at org.vineflower.kotlin.KotlinWriter.writeClass(KotlinWriter.java:309)
               //   at org.vineflower.kotlin.expr.KNewExprent.toJava(KNewExprent.java:178)
               //   at org.jetbrains.java.decompiler.modules.decompiler.exps.FunctionExprent.wrapOperandString(FunctionExprent.java:770)
               //   at org.jetbrains.java.decompiler.modules.decompiler.exps.FunctionExprent.wrapOperandString(FunctionExprent.java:736)
            },
            { var0: Any, var1: Any, var2: java.lang.String, var3: java.lang.String, var4: java.util.List, var5: Boolean ->
               PermResult.SUCCESS
            }
         )
      }

   internal fun hasConfig(scope: String): Boolean {
      return syncedConfigs.containsKey(scope)
   }

   internal fun getConfig(scope: String): Config? {
      val var10000: SyncedConfigRegistry.SyncedConfigEntry = syncedConfigs.get(scope)
      return if (var10000 != null) var10000.config else null
   }

   internal fun notServerOnly(scope: String) {
      val var10000: SyncedConfigRegistry.SyncedConfigEntry = syncedConfigs.get(scope)
      if (var10000 != null) {
         var10000.server = false
      }
   }

   @Synchronized
   internal fun <T : Config> registerConfig(config: T, registerType: RegisterType, configCreator: () -> T) {
      val var10000: java.lang.String = config.getId().toLanguageKey()
      val existingEntry: SyncedConfigRegistry.SyncedConfigEntry = syncedConfigs.get(var10000)
      val entry: SyncedConfigRegistry.SyncedConfigEntry = SyncedConfigRegistry.SyncedConfigEntry<>(
         config, registerType === RegisterType.SERVER && (existingEntry == null || existingEntry.server), configCreator
      )
      syncedConfigs.put(var10000, entry)
      ThreadingUtils.INSTANCE.register(entry)
      EventApiImpl.INSTANCE.fireOnRegisteredServer$fzzy_config(config.getId(), config)
   }

   internal class QuarantinedUpdate(playerUuid: UUID, changeHistory: List<String>, configId: String, configString: String) {
      public final val playerUuid: UUID
      public final val changeHistory: List<String>
      public final val configId: String
      public final val configString: String

      init {
         this.playerUuid = playerUuid
         this.changeHistory = changeHistory
         this.configId = configId
         this.configString = configString
      }
   }

   internal data class SyncedConfigEntry<T extends Config>(config: Any, server: Boolean, configCreator: () -> Any) : ConfigEntry<T> {
      public open val config: Any

      public final var server: Boolean
         internal set

      public open val configCreator: () -> Any
      public open val client: Boolean

      init {
         this.config = (T)config
         this.server = server
         this.configCreator = configCreator
      }

      public override fun skipSync(): Boolean {
         return this.config.saveType() === SaveType.SEPARATE && this.server
      }

      public fun getId(): Identifier {
         return this.config.getId()
      }

      public operator fun component1(): Any {
         return this.config
      }

      public operator fun component2(): Boolean {
         return this.server
      }

      public operator fun component3(): () -> Any {
         return this.configCreator
      }

      public fun copy(config: Any = ..., server: Boolean = ..., configCreator: () -> Any = ...): me.fzzyhmstrs.fzzy_config.registry.SyncedConfigRegistry.SyncedConfigEntry<
            Any
         > {
         return SyncedConfigRegistry.SyncedConfigEntry<>((T)config, server, configCreator)
      }

      public override fun toString(): String {
         return "SyncedConfigEntry(config=${this.config}, server=${this.server}, configCreator=${this.configCreator})"
      }

      public override fun hashCode(): Int {
         return (this.config.hashCode() * 31 + java.lang.Boolean.hashCode(this.server)) * 31 + this.configCreator.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         label34@
         if (this === other) {
            return true
         } else {
            return other is SyncedConfigRegistry.SyncedConfigEntry
               && this.config == (other as SyncedConfigRegistry.SyncedConfigEntry).config
               && this.server == (other as SyncedConfigRegistry.SyncedConfigEntry).server
               && this.configCreator == (other as SyncedConfigRegistry.SyncedConfigEntry).configCreator
            }
      }
   }
}
