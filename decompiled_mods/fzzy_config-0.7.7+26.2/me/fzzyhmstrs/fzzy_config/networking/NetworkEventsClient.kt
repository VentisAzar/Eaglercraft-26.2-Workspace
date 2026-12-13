package me.fzzyhmstrs.fzzy_config.networking

import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.builder.RequiredArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import com.mojang.realmsclient.RealmsMainScreen
import java.util.UUID
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.FC
import me.fzzyhmstrs.fzzy_config.FCC
import me.fzzyhmstrs.fzzy_config.api.ConfigApi
import me.fzzyhmstrs.fzzy_config.impl.ValidScopesArgumentType
import me.fzzyhmstrs.fzzy_config.impl.ValidSubScopesArgumentType
import me.fzzyhmstrs.fzzy_config.networking.api.ClientPlayNetworkContext
import me.fzzyhmstrs.fzzy_config.networking.api.NetworkApi
import me.fzzyhmstrs.fzzy_config.registry.ClientConfigRegistry
import me.fzzyhmstrs.fzzy_config.screen.PopupController
import me.fzzyhmstrs.fzzy_config.screen.context.ContextType
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.PortingUtils
import me.fzzyhmstrs.fzzy_config.util.ThreadingUtils
import me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIdentifier
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
import net.fabricmc.fabric.api.client.command.v2.ClientCommands
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking.Context
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.TitleScreen
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.multiplayer.ServerData
import net.minecraft.client.player.LocalPlayer
import net.minecraft.commands.CommandBuildContext
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.world.entity.player.Player

@SourceDebugExtension(["SMAP\nNetworkEventsClient.kt\nKotlin\n*S Kotlin\n*F\n+ 1 NetworkEventsClient.kt\nme/fzzyhmstrs/fzzy_config/networking/NetworkEventsClient\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,189:1\n1#2:190\n*E\n"])
internal object NetworkEventsClient {
   public fun forwardSetting(update: String, player: UUID, scope: String, summary: String) {
      val var10000: NetworkApi = ConfigApi.INSTANCE.network()
      val var10001: Identifier = SettingForwardCustomPayload.Companion.type.id()
      if (!var10000.canSend(var10001, null)) {
         val var5: LocalPlayer = Minecraft.getInstance().player
         if (var5 != null) {
            PortingUtils.INSTANCE.sendChat(var5 as Player, FcText.INSTANCE.translate("fc.config.forwarded_error.c2s") as Component)
         }

         FC.INSTANCE.LOGGER.error("Can't forward setting; not connected to a server or server isn't accepting this type of data")
         FC.INSTANCE.LOGGER.error("Setting not sent:")
         FC.INSTANCE.LOGGER.warn(scope)
         FC.INSTANCE.LOGGER.warn(summary)
      } else {
         ConfigApi.INSTANCE.network().send(SettingForwardCustomPayload(update, player, scope, summary), null)
      }
   }

   public fun updateServer(serializedConfigs: Map<String, String>, changeHistory: List<String>, playerPerm: Int) {
      val var10000: NetworkApi = ConfigApi.INSTANCE.network()
      val var10001: Identifier = ConfigUpdateC2SCustomPayload.Companion.type.id()
      if (var10000.canSend(var10001, null)) {
         ConfigApi.INSTANCE.network().send(ConfigUpdateC2SCustomPayload(serializedConfigs, changeHistory, playerPerm), null)
      } else {
         FC.INSTANCE.LOGGER.error("Can't send Config Update; not connected to a server or server isn't accepting this type of data")
         FC.INSTANCE.LOGGER.error("changes not sent:")

         for (change in changeHistory) {
            FC.INSTANCE.LOGGER.warn(change)
         }
      }
   }

   public fun receiveSync(payload: ConfigSyncS2CCustomPayload, context: ClientPlayNetworkContext) {
      ClientConfigRegistry.INSTANCE.receiveSync$fzzy_config(payload.id, payload.serializedConfig, { text: Component ->
         `$context`.disconnect(text)
      })
   }

   public fun receivePerms(payload: ConfigPermissionsS2CCustomPayload, context: ClientPlayNetworkContext) {
      ClientConfigRegistry.INSTANCE.receivePerms$fzzy_config(payload.id, payload.permissions)
   }

   public fun receiveUpdate(payload: ConfigUpdateS2CCustomPayload, context: ClientPlayNetworkContext) {
      ClientConfigRegistry.INSTANCE.receiveUpdate$fzzy_config(payload.updates, context.player() as Player)
   }

   public fun receiveForward(payload: SettingForwardCustomPayload, context: ClientPlayNetworkContext) {
      ClientConfigRegistry.INSTANCE.handleForwardedUpdate$fzzy_config(payload.update, payload.player, payload.scope, payload.summary)
   }

   public fun receiveDynamicIds(payload: DynamicIdsS2CCustomPayload, context: ClientPlayNetworkContext) {
      ValidatedIdentifier.Companion.receiveSync$fzzy_config(payload)
   }

   public fun registerClient() {
      ContextType.Companion.init$fzzy_config()
      ClientCommandRegistrationCallback.EVENT.register({ dispatcher: CommandDispatcher, var1: CommandBuildContext ->
         INSTANCE.registerClientCommands(dispatcher)
      })
      ClientTickEvents.START_CLIENT_TICK.register({ var2: Minecraft ->
         FCC.INSTANCE.withScope(`$scopeConsumer`)
         FCC.INSTANCE.withRestart(`$restartFunction`)
         PopupController.Companion.popAll$fzzy_config()
      })
      ClientConfigurationNetworking.registerGlobalReceiver(
         ConfigSyncS2CCustomPayload.Companion.type, { payload: ConfigSyncS2CCustomPayload, handler: Context ->
            ClientConfigRegistry.INSTANCE.receiveSync$fzzy_config(payload.id, payload.serializedConfig, { text: Component ->
               `$handler`.responseSender().disconnect(text)
            })
         }
      )
      ClientLifecycleEvents.CLIENT_STARTED.register({ it: Minecraft ->
         ClientConfigRegistry.INSTANCE.start$fzzy_config()
      })
      ClientLifecycleEvents.CLIENT_STOPPING.register({ it: Minecraft ->
         ThreadingUtils.INSTANCE.stop()
      })
   }

   private fun registerClientCommands(dispatcher: CommandDispatcher<FabricClientCommandSource>) {
      dispatcher.register(
         ClientCommands.literal("configure").then((ClientCommands.argument("base_scope", ValidScopesArgumentType()).executes({ context: CommandContext ->
            val var10000: ValidScopesArgumentType.Companion = ValidScopesArgumentType.Companion
            val scope: java.lang.String = var10000.getValidScope(context, "base_scope")
            var var10001: java.lang.String = scope
            if (scope == null) {
               var10001 = ""
            }

            FCC.INSTANCE.openScopedScreen(var10001)
            1
         }) as RequiredArgumentBuilder).then(ClientCommands.argument("sub_scope", ValidSubScopesArgumentType()).executes({ context: CommandContext ->
            var var8: FCC
            var var9: java.lang.String
            run label27@{
               val var10000: ValidScopesArgumentType.Companion = ValidScopesArgumentType.Companion
               val scope: java.lang.String = var10000.getValidScope(context, "base_scope")
               val subScope: java.lang.String = ValidSubScopesArgumentType.Companion.getValidSubScope(context, "sub_scope")
               var8 = FCC.INSTANCE
               var9 = scope
               if (scope != null) {
                  var var10002: java.lang.String
                  run label23@{
                     if (subScope != null) {
                        val var7: java.lang.String = ".$subScope"
                        var8 = FCC.INSTANCE
                        var9 = scope
                        var10002 = var7
                        if (var7 != null) {
                           return@label23
                        }
                     }

                     var10002 = ""
                  }

                  var9 = "$var9$var10002"
                  if ("$var9$var10002" != null) {
                     return@label27
                  }
               }

               var9 = ""
            }

            var8.openScopedScreen(var9)
            1
         }))) as LiteralArgumentBuilder
      )
      dispatcher.register(ClientCommands.literal("fzzy_config_restart").executes({ var0: CommandContext ->
         Minecraft.getInstance().stop()
         1
      }) as LiteralArgumentBuilder)
      dispatcher.register(ClientCommands.literal("fzzy_config_leave_game").executes({ var0: CommandContext ->
         val var10000: Minecraft = Minecraft.getInstance()
         val sp: Boolean = var10000.isLocalServer()
         val serverInfo: ServerData = var10000.getCurrentServer()
         if (var10000.level != null) {
            var10000.level.disconnect(ClientLevel.DEFAULT_QUIT_MESSAGE)
         }

         val titleScreen: TitleScreen = TitleScreen()
         if (sp) {
            var10000.disconnect(titleScreen as Screen, false, true)
         } else if (serverInfo != null && serverInfo.isRealm()) {
            var10000.disconnect(RealmsMainScreen(titleScreen as Screen) as Screen, false, true)
         } else {
            var10000.disconnect(JoinMultiplayerScreen(titleScreen as Screen) as Screen, false, true)
         }

         1
      }) as LiteralArgumentBuilder)
      dispatcher.register(ClientCommands.literal("fzzy_config_reload_resources").executes({ var0: CommandContext ->
         Minecraft.getInstance().reloadResourcePacks()
         1
      }) as LiteralArgumentBuilder)
   }
}
