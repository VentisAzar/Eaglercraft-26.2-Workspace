package me.fzzyhmstrs.fzzy_config.impl

import it.unimi.dsi.fastutil.objects.ReferenceSet
import java.util.LinkedHashSet
import java.util.NoSuchElementException
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.FC
import me.fzzyhmstrs.fzzy_config.annotations.Action
import me.fzzyhmstrs.fzzy_config.annotations.ClientModifiable
import me.fzzyhmstrs.fzzy_config.annotations.WithCustomPerms
import me.fzzyhmstrs.fzzy_config.annotations.WithPerms
import me.fzzyhmstrs.fzzy_config.api.SaveType
import me.fzzyhmstrs.fzzy_config.config.Config
import me.fzzyhmstrs.fzzy_config.entry.EntryFlag
import me.fzzyhmstrs.fzzy_config.entry.EntryParent
import me.fzzyhmstrs.fzzy_config.entry.EntryPermissible
import me.fzzyhmstrs.fzzy_config.entry.EntryFlag.Flag
import me.fzzyhmstrs.fzzy_config.registry.ClientConfigRegistry
import me.fzzyhmstrs.fzzy_config.screen.ConfigScreenProvider
import me.fzzyhmstrs.fzzy_config.screen.internal.ConfigBaseUpdateManager
import me.fzzyhmstrs.fzzy_config.screen.internal.RestartScreen
import me.fzzyhmstrs.fzzy_config.util.Translatable
import me.fzzyhmstrs.fzzy_config.util.Translatable.Result
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientPacketListener
import net.minecraft.client.server.IntegratedServer
import net.minecraft.resources.Identifier
import net.minecraft.server.permissions.LevelBasedPermissionSet
import net.minecraft.server.permissions.PermissionSet
import net.minecraft.server.permissions.PermissionSetUnion

@SourceDebugExtension(["SMAP\nConfigApiImplClient.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ConfigApiImplClient.kt\nme/fzzyhmstrs/fzzy_config/impl/ConfigApiImplClient\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,265:1\n1#2:266\n*E\n"])
internal object ConfigApiImplClient {
   internal fun setClipboard(value: Any?) {
      Minecraft.getInstance().keyboardHandler.setClipboard(java.lang.String.valueOf(value))
   }

   internal fun getClipboard(): String? {
      val var1: java.lang.String = Minecraft.getInstance().keyboardHandler.getClipboard()
      return if (var1.length() > 0) var1 else null
   }

   internal fun getPerms(): Map<String, Map<String, Boolean>> {
      return ClientConfigRegistry.INSTANCE.getPerms$fzzy_config()
   }

   internal fun getPermsRef(): Map<String, Map<String, Boolean>> {
      return ClientConfigRegistry.INSTANCE.getPermsRef$fzzy_config()
   }

   internal fun <T : Config> registerConfig(config: T, baseConfig: T, configCreator: () -> T, noGui: Boolean) {
      ClientConfigRegistry.INSTANCE.registerConfig$fzzy_config(config, baseConfig, configCreator, noGui)
   }

   internal fun isConfigLoaded(id: Identifier): Boolean {
      val var10000: ClientConfigRegistry = ClientConfigRegistry.INSTANCE
      val var10001: java.lang.String = id.toLanguageKey()
      return var10000.hasClientConfig$fzzy_config(var10001)
   }

   internal fun isConfigLoaded(scope: String): Boolean {
      var startIndex: Int = 0

      while (startIndex < scope.length()) {
         val nextStartIndex: Int = StringsKt.indexOf$default(scope, ".", startIndex, false, 4, null)
         if (nextStartIndex == -1) {
            return false
         }

         startIndex = nextStartIndex + 1
         val var10000: java.lang.String = scope.substring(0, nextStartIndex)
         if (ClientConfigRegistry.INSTANCE.hasClientConfig$fzzy_config(var10000)) {
            return true
         }
      }

      return false
   }

   internal fun getClientConfig(scope: String): Config? {
      return ClientConfigRegistry.INSTANCE.getClientConfig$fzzy_config(scope)
   }

   internal fun getClientConfig(id: Identifier): Config? {
      val var10000: ClientConfigRegistry = ClientConfigRegistry.INSTANCE
      val var10001: java.lang.String = id.toLanguageKey()
      return var10000.getClientConfig$fzzy_config(var10001)
   }

   internal fun openScreen(scope: String) {
      Minecraft.getInstance().execute({ 
         ClientConfigRegistry.INSTANCE.openScreen$fzzy_config(`$scope`)
      })
   }

   internal fun isScreenOpen(scope: String): Boolean {
      return ClientConfigRegistry.INSTANCE.isScreenOpen$fzzy_config(scope)
   }

   internal fun registerScreenProvider(namespace: String, provider: ConfigScreenProvider) {
      ClientConfigRegistry.INSTANCE.registerScreenProvider$fzzy_config(namespace, provider)
   }

   internal fun getScreenUpdateManager(scope: String): ConfigBaseUpdateManager? {
      return ClientConfigRegistry.INSTANCE.provideUpdateManager$fzzy_config(scope)
   }

   internal fun openRestartScreen(): Boolean {
      if (Minecraft.getInstance().gui.screen() is RestartScreen) {
         return false
      } else {
         Minecraft.getInstance().execute({ 
            if (Minecraft.getInstance().gui.screen() !is RestartScreen) {
               Minecraft.getInstance().gui.setScreen(RestartScreen())
            }
         })
         return true
      }
   }

   internal fun getPlayerPermissionLevel(): Int {
      val var10000: Minecraft = Minecraft.getInstance()
      if (var10000.getSingleplayerServer() != null) {
         val var4: IntegratedServer = var10000.getSingleplayerServer()
         if (var4 != null && var4.isSingleplayer()) {
            return 4
         }
      }

      val var6: Int
      if (var10000.player != null) {
         val var5: ConfigApiImplClient = INSTANCE
         val var10001: PermissionSet = var10000.player.permissions()
         var6 = var5.getPermissionPredicateLevel(var10001)
      } else {
         var6 = 0
      }

      return var6
   }

   public fun getPermissionPredicateLevel(permissions: PermissionSet): Int {
      val var10000: Int
      if (permissions == PermissionSet.ALL_PERMISSIONS) {
         var10000 = 4
      } else if (permissions == PermissionSet.NO_PERMISSIONS) {
         var10000 = 0
      } else if (permissions is LevelBasedPermissionSet) {
         var10000 = (permissions as LevelBasedPermissionSet).level().id()
      } else if (permissions is PermissionSetUnion) {
         val var10: ReferenceSet = (permissions as PermissionSetUnion).getPermissions()
         val var3: java.util.Iterator = (var10 as java.lang.Iterable).iterator()
         if (!var3.hasNext()) {
            throw NoSuchElementException()
         }

         val it: PermissionSet = var3.next() as PermissionSet
         val var11: ConfigApiImplClient = INSTANCE
         var var7: Int = var11.getPermissionPredicateLevel(it)

         while (var3.hasNext()) {
            val itx: PermissionSet = var3.next() as PermissionSet
            val var12: ConfigApiImplClient = INSTANCE
            val var9: Int = var12.getPermissionPredicateLevel(itx)
            if (var7 < var9) {
               var7 = var9
            }
         }

         var10000 = var7
      } else {
         FC.INSTANCE.LOGGER.warn("Unknow permissions predicate found! {}", permissions.getClass().getSimpleName())
         var10000 = 0
      }

      return var10000
   }

   internal fun getText(
      thing: Any,
      scope: String,
      fieldName: String,
      annotations: List<Annotation>,
      globalAnnotations: List<Annotation>,
      fallback: String = ...
   ): Result {
      return Translatable.Impls.INSTANCE.getText$fzzy_config(thing, scope, fieldName, annotations, globalAnnotations, fallback)
   }

   internal fun prepare(
      thing: Any?,
      playerPermLevel: Int,
      config: Any,
      configId: String,
      id: String,
      annotations: List<Annotation>,
      globalAnnotations: List<Annotation>,
      clientOnly: Boolean,
      flags: List<Flag>
   ): me.fzzyhmstrs.fzzy_config.impl.ConfigApiImplClient.PrepareResult {
      if (thing == null) {
         return ConfigApiImplClient.PrepareResult.Companion.FAIL
      } else {
         val texts: Translatable.Result = getText$fzzy_config$default(
            this, thing, id, StringsKt.substringAfterLast$default(id, '.', null, 2, null), annotations, globalAnnotations, null, 32, null
         )
         val permResult: PermResult = this.hasNeededPermLevel$fzzy_config(
            thing, playerPermLevel, config, configId, id, annotations, clientOnly, flags, this.getPerms$fzzy_config()
         )
         if (!permResult.success) {
            return ConfigApiImplClient.PrepareResult(permResult, SetsKt.emptySet(), texts, thing is EntryParent && (thing as EntryParent).continueWalk(), false)
         } else {
            var var10000: java.util.Set
            run label41@{
               val action: Action = ConfigApiImpl.INSTANCE.requiredAction$fzzy_config(annotations, globalAnnotations)
               if (action != null) {
                  var10000 = SetsKt.mutableSetOf(arrayOf(action))
                  if (var10000 != null) {
                     return@label41
                  }
               }

               var10000 = LinkedHashSet()
            }

            if (thing is EntryParent) {
               var10000.addAll((thing as EntryParent).actions())
               return ConfigApiImplClient.PrepareResult(permResult, var10000, texts, (thing as EntryParent).continueWalk(), false)
            } else {
               return ConfigApiImplClient.PrepareResult(permResult, var10000, texts, false, false)
            }
         }
      }
   }

   internal fun hasNeededPermLevel(
      thing: Any?,
      playerPermLevel: Int,
      config: Any,
      configId: String,
      id: String,
      annotations: List<Annotation>,
      clientOnly: Boolean,
      flags: List<Flag>,
      cachedPerms: Map<String, Map<String, Boolean>>
   ): PermResult {
      if (thing is EntryPermissible) {
         return PermResult.SUCCESS
      } else {
         val var10000: Minecraft = Minecraft.getInstance()
         val needsWorld: Boolean = flags.contains(EntryFlag.Flag.REQUIRES_WORLD)
         if (var10000.isLocalServer()) {
            return PermResult.SUCCESS
         } else if (clientOnly && !needsWorld) {
            return PermResult.SUCCESS
         } else {
            if (this.outOfGame(var10000)) {
               if (needsWorld) {
                  return PermResult.OUT_OF_GAME
               }

               if (this.isSeparate(config, flags)) {
                  return PermResult.SUCCESS
               }
            }

            if (ConfigApiImpl.INSTANCE.isNonSync$fzzy_config(annotations)) {
               return PermResult.SUCCESS
            } else {
               val configAnnotations: java.util.List = (config.getClass()::class).getAnnotations()

               for (annotation in configAnnotations) {
                  if (annotation is ClientModifiable) {
                     return PermResult.SUCCESS
                  }
               }

               for (var18 in annotations) {
                  if (var18 is ClientModifiable) {
                     return PermResult.SUCCESS
                  }
               }

               if (this.outOfGame(var10000)) {
                  return PermResult.OUT_OF_GAME
               } else {
                  for (var19 in annotations) {
                     if (var19 is WithCustomPerms) {
                        val var21: java.util.Map = cachedPerms.get(configId) as java.util.Map
                        if (var21 != null && var21.get(id) == true) {
                           return PermResult.SUCCESS
                        }

                        return if ((var19 as WithCustomPerms).fallback >= 0)
                           (if (playerPermLevel >= (var19 as WithCustomPerms).fallback) PermResult.SUCCESS else PermResult.FAILURE)
                           else
                           PermResult.FAILURE
                        }

                     if (var19 is WithPerms) {
                        return if (playerPermLevel >= (var19 as WithPerms).opLevel) PermResult.SUCCESS else PermResult.FAILURE
                     }
                  }

                  for (var20 in configAnnotations) {
                     if (var20 is WithCustomPerms) {
                        val var22: java.util.Map = cachedPerms.get(configId) as java.util.Map
                        if (var22 != null && var22.get(id) == true) {
                           return PermResult.SUCCESS
                        }

                        return if ((var20 as WithCustomPerms).fallback >= 0)
                           (if (playerPermLevel >= (var20 as WithCustomPerms).fallback) PermResult.SUCCESS else PermResult.FAILURE)
                           else
                           PermResult.FAILURE
                        }

                     if (var20 is WithPerms) {
                        return if (playerPermLevel >= (var20 as WithPerms).opLevel) PermResult.SUCCESS else PermResult.FAILURE
                     }
                  }

                  return if (config is Config && playerPermLevel < (config as Config).defaultPermLevel()) PermResult.FAILURE else PermResult.SUCCESS
               }
            }
         }
      }
   }

   private fun outOfGame(client: Minecraft): Boolean {
      if (client.level != null && client.getConnection() != null) {
         val var10000: ClientPacketListener = client.getConnection()
         if (var10000 == null || var10000.isAcceptingMessages()) {
            return false
         }
      }

      return true
   }

   private fun isSeparate(config: Any, flags: List<Flag>): Boolean {
      return if (config is Config) (config as Config).saveType() === SaveType.SEPARATE else flags.contains(EntryFlag.Flag.SEPARATE)
   }

   public class PrepareResult(perms: PermResult, actions: Set<Action>, texts: Result, cont: Boolean, fail: Boolean) {
      public final val perms: PermResult
      public final val actions: Set<Action>
      public final val texts: Result
      public final val cont: Boolean
      public final val fail: Boolean

      init {
         this.perms = perms
         this.actions = actions
         this.texts = texts
         this.cont = cont
         this.fail = fail
      }

      public companion object {
         public final val FAIL: me.fzzyhmstrs.fzzy_config.impl.ConfigApiImplClient.PrepareResult
      }
   }
}
