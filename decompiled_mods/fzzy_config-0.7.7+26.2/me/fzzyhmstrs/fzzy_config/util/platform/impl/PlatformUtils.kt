package me.fzzyhmstrs.fzzy_config.util.platform.impl

import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.builder.RequiredArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import java.io.File
import java.util.ArrayList
import java.util.Optional
import java.util.UUID
import java.util.function.Predicate
import me.fzzyhmstrs.fzzy_config.registry.SyncedConfigRegistry
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.lucko.fabric.api.permissions.v0.Permissions
import net.fabricmc.api.EnvType
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback
import net.fabricmc.loader.api.FabricLoader
import net.fabricmc.loader.api.ModContainer
import net.fabricmc.loader.api.metadata.CustomValue
import net.fabricmc.loader.api.metadata.ModMetadata
import net.fabricmc.loader.api.metadata.CustomValue.CvType
import net.minecraft.commands.CommandBuildContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.commands.Commands.CommandSelection
import net.minecraft.network.chat.Component
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player

internal object PlatformUtils {
   public fun isClient(): Boolean {
      return FabricLoader.getInstance().getEnvironmentType() === EnvType.CLIENT
   }

   public fun configDir(): File {
      val var10000: File = FabricLoader.getInstance().getConfigDir().toFile()
      return var10000
   }

   public fun gameDir(): File {
      val var10000: File = FabricLoader.getInstance().getGameDir().toFile()
      return var10000
   }

   public fun isModLoaded(mod: String): Boolean {
      return FabricLoader.getInstance().isModLoaded(mod)
   }

   public fun isDev(): Boolean {
      return FabricLoader.getInstance().isDevelopmentEnvironment()
   }

   public fun configName(scope: String, fallback: String): String {
      val var10000: Optional = FabricLoader.getInstance().getModContainer(scope)
      if (var10000 != null) {
         val var3: ModContainer = var10000.get() as ModContainer
         if (var3 != null) {
            val var4: ModMetadata = var3.getMetadata()
            if (var4 != null) {
               val var5: java.lang.String = var4.getName()
               if (var5 != null) {
                  return var5
               }
            }
         }
      }

      return fallback
   }

   public fun customScopes(): List<String> {
      val list: java.util.List = ArrayList()

      for (container in FabricLoader.getInstance().getAllMods()) {
         val var10000: CustomValue = container.getMetadata().getCustomValue("fzzy_config")
         if (var10000 != null && var10000.getType() === CvType.ARRAY) {
            for (thing in var10000.getAsArray()) {
               if (thing.getType() === CvType.STRING) {
                  val var10001: java.lang.String = thing.getAsString()
                  list.add(var10001)
               }
            }
         }
      }

      return list
   }

   public fun hasPermission(player: Player, permission: String): Boolean {
      return Permissions.check(player as Entity, permission)
   }

   public fun registerCommands() {
      CommandRegistrationCallback.EVENT.register({ dispatcher: CommandDispatcher, var1: CommandBuildContext, var2: CommandSelection ->
         INSTANCE.registerCommands(dispatcher)
      })
   }

   private fun registerCommands(dispatcher: CommandDispatcher<CommandSourceStack>) {
      dispatcher.register(
         (Commands.literal("configure_update").requires(Commands.hasPermission(Commands.LEVEL_ADMINS) as Predicate) as LiteralArgumentBuilder)
            .then(
               ((Commands.argument("id", StringArgumentType.string() as ArgumentType)
                        .then(Commands.literal("inspect").executes(lambda_1@{ context: CommandContext ->
                           val id: java.lang.String = StringArgumentType.getString(context, "id")
                           if (id == null) {
                              (context.getSource() as CommandSourceStack).sendFailure(FcText.INSTANCE.translate("fc.command.error.no_id") as Component)
                              return@lambda_1 0
                           } else {
                              SyncedConfigRegistry.INSTANCE.inspectQuarantine$fzzy_config(id, { uuid: UUID ->
                                 val var10000: ServerPlayer = (`$context`.getSource() as CommandSourceStack).getServer().getPlayerList().getPlayer(uuid)
                                 if (var10000 != null) var10000.getName() else null
                              }, { message: Component ->
                                 (`$context`.getSource() as CommandSourceStack).sendSystemMessage(message)
                              })
                              return@lambda_1 1
                           }
                        })) as RequiredArgumentBuilder)
                     .then(Commands.literal("accept").executes(lambda_2@{ context: CommandContext ->
                        val id: java.lang.String = StringArgumentType.getString(context, "id")
                        if (id == null) {
                           (context.getSource() as CommandSourceStack).sendFailure(FcText.INSTANCE.translate("fc.command.error.no_id") as Component)
                           return@lambda_2 0
                        } else {
                           val var10000: SyncedConfigRegistry = SyncedConfigRegistry.INSTANCE
                           val var10002: MinecraftServer = (context.getSource() as CommandSourceStack).getServer()
                           var10000.acceptQuarantine$fzzy_config(id, var10002)
                           (context.getSource() as CommandSourceStack).sendSuccess({ 
                              FcText.INSTANCE.translate("fc.command.accepted", `$id`) as Component
                           }, true)
                           return@lambda_2 1
                        }
                     })) as RequiredArgumentBuilder)
                  .then(Commands.literal("reject").executes(lambda_3@{ context: CommandContext ->
                     val id: java.lang.String = StringArgumentType.getString(context, "id")
                     if (id == null) {
                        (context.getSource() as CommandSourceStack).sendFailure(FcText.INSTANCE.translate("fc.command.error.no_id") as Component)
                        return@lambda_3 0
                     } else {
                        SyncedConfigRegistry.INSTANCE.rejectQuarantine$fzzy_config(id)
                        (context.getSource() as CommandSourceStack).sendSuccess({ 
                           FcText.INSTANCE.translate("fc.command.rejected", `$id`) as Component
                        }, true)
                        return@lambda_3 1
                     }
                  }))
            ) as LiteralArgumentBuilder
      )
   }
}
