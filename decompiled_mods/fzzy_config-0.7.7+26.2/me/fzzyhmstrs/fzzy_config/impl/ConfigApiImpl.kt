package me.fzzyhmstrs.fzzy_config.impl

import blue.endless.jankson.Jankson
import blue.endless.jankson.JsonObject
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonElement
import com.google.gson.JsonParser
import com.mojang.serialization.DynamicOps
import com.mojang.serialization.JsonOps
import java.io.BufferedReader
import java.io.Closeable
import java.io.File
import java.io.Reader
import java.lang.annotation.Annotation
import java.lang.reflect.Field
import java.lang.reflect.Method
import java.lang.reflect.Modifier
import java.nio.file.Path
import java.util.ArrayList
import java.util.HashMap
import java.util.HashSet
import java.util.LinkedHashMap
import java.util.SortedSet
import java.util.concurrent.CompletableFuture
import java.util.function.Supplier
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.reflect.KAnnotatedElement
import kotlin.reflect.KCallable
import kotlin.reflect.KClass
import kotlin.reflect.KMutableProperty
import kotlin.reflect.KProperty
import kotlin.reflect.KProperty1
import kotlin.reflect.KType
import kotlin.reflect.KVisibility
import kotlin.reflect.KMutableProperty1.Setter
import kotlin.reflect.full.KClasses
import kotlin.reflect.jvm.KCallablesJvm
import kotlin.reflect.jvm.ReflectJvmMapping
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationStrategy
import kotlinx.serialization.SerializersKt
import kotlinx.serialization.StringFormat
import kotlinx.serialization.internal.UnitSerializer
import me.fzzyhmstrs.fzzy_config.FC
import me.fzzyhmstrs.fzzy_config.FCC
import me.fzzyhmstrs.fzzy_config.annotations.Action
import me.fzzyhmstrs.fzzy_config.annotations.AdminAccess
import me.fzzyhmstrs.fzzy_config.annotations.ClientModifiable
import me.fzzyhmstrs.fzzy_config.annotations.Comment
import me.fzzyhmstrs.fzzy_config.annotations.ConfigDeprecated
import me.fzzyhmstrs.fzzy_config.annotations.ConvertFrom
import me.fzzyhmstrs.fzzy_config.annotations.IgnoreVisibility
import me.fzzyhmstrs.fzzy_config.annotations.NonSync
import me.fzzyhmstrs.fzzy_config.annotations.RequiresAction
import me.fzzyhmstrs.fzzy_config.annotations.RequiresRestart
import me.fzzyhmstrs.fzzy_config.annotations.RootConfig
import me.fzzyhmstrs.fzzy_config.annotations.TomlHeaderComment
import me.fzzyhmstrs.fzzy_config.annotations.Version
import me.fzzyhmstrs.fzzy_config.annotations.WithCustomPerms
import me.fzzyhmstrs.fzzy_config.annotations.WithPerms
import me.fzzyhmstrs.fzzy_config.api.FileType
import me.fzzyhmstrs.fzzy_config.api.RegisterType
import me.fzzyhmstrs.fzzy_config.config.Config
import me.fzzyhmstrs.fzzy_config.config.ConfigEntry
import me.fzzyhmstrs.fzzy_config.config.ConfigSection
import me.fzzyhmstrs.fzzy_config.entry.Entry
import me.fzzyhmstrs.fzzy_config.entry.EntryDeserializer
import me.fzzyhmstrs.fzzy_config.entry.EntryParent
import me.fzzyhmstrs.fzzy_config.entry.EntrySerializer
import me.fzzyhmstrs.fzzy_config.entry.EntryTransient
import me.fzzyhmstrs.fzzy_config.registry.SyncedConfigRegistry
import me.fzzyhmstrs.fzzy_config.result.impl.ResultApiImpl
import me.fzzyhmstrs.fzzy_config.screen.ConfigScreenProvider
import me.fzzyhmstrs.fzzy_config.updates.BasicValidationProvider
import me.fzzyhmstrs.fzzy_config.updates.UpdateManager
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.ThreadingUtils
import me.fzzyhmstrs.fzzy_config.util.TomlOps
import me.fzzyhmstrs.fzzy_config.util.ValidationResult
import me.fzzyhmstrs.fzzy_config.util.Walkable
import me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Mutable
import me.fzzyhmstrs.fzzy_config.util.platform.impl.PlatformUtils
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedByte
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedDouble
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedFloat
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedLong
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedShort
import net.minecraft.core.RegistryAccess
import net.minecraft.core.RegistrySetBuilder
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.core.RegistryAccess.Frozen
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.data.registries.VanillaRegistries
import net.minecraft.nbt.EndTag
import net.minecraft.nbt.NbtOps
import net.minecraft.nbt.Tag
import net.minecraft.resources.Identifier
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.permissions.Permissions
import net.minecraft.util.Mth
import net.minecraft.world.entity.player.Player
import net.peanuuutz.tomlkt.Toml
import net.peanuuutz.tomlkt.TomlBlockArray
import net.peanuuutz.tomlkt.TomlComment
import net.peanuuutz.tomlkt.TomlElement
import net.peanuuutz.tomlkt.TomlElementKt
import net.peanuuutz.tomlkt.TomlInline
import net.peanuuutz.tomlkt.TomlInteger
import net.peanuuutz.tomlkt.TomlLiteral
import net.peanuuutz.tomlkt.TomlLiteralString
import net.peanuuutz.tomlkt.TomlMultilineString
import net.peanuuutz.tomlkt.TomlNativeReader
import net.peanuuutz.tomlkt.TomlNull
import net.peanuuutz.tomlkt.TomlReader
import net.peanuuutz.tomlkt.TomlTable
import net.peanuuutz.tomlkt.TomlTableBuilder
import net.peanuuutz.tomlkt.Toml.Default

@SourceDebugExtension(["SMAP\nConfigApiImpl.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ConfigApiImpl.kt\nme/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 3 SerialFormat.kt\nkotlinx/serialization/SerialFormatKt\n+ 4 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 5 _Arrays.kt\nkotlin/collections/ArraysKt___ArraysKt\n+ 6 fzzy_config.kt\nme/fzzyhmstrs/fzzy_config/Fzzy_configKt\n+ 7 KAnnotatedElements.kt\nkotlin/reflect/full/KAnnotatedElements\n*L\n1#1,1610:1\n1#2:1611\n1#2:1696\n113#3:1612\n113#3:1759\n113#3:1760\n113#3:1761\n1586#4:1613\n1661#4,3:1614\n1205#4,2:1620\n1282#4,4:1622\n1205#4,2:1629\n1282#4,4:1631\n777#4:1635\n873#4,2:1636\n1068#4:1638\n777#4:1640\n873#4,2:1641\n1807#4,3:1644\n777#4:1647\n873#4,2:1648\n296#4,2:1650\n777#4:1653\n873#4,2:1654\n1807#4,3:1656\n1807#4,3:1659\n1807#4,3:1662\n1807#4,3:1665\n1807#4,3:1668\n296#4,2:1671\n296#4,2:1673\n2792#4,3:1675\n1586#4:1678\n1661#4,3:1679\n777#4:1682\n873#4,2:1683\n1642#4,10:1685\n1915#4:1695\n1916#4:1697\n1652#4:1698\n296#4,2:1702\n296#4,2:1704\n296#4,2:1707\n296#4,2:1710\n296#4,2:1713\n296#4,2:1716\n296#4,2:1719\n296#4,2:1722\n1205#4,2:1724\n1282#4,4:1726\n777#4:1730\n873#4,2:1731\n1068#4:1733\n1205#4,2:1734\n1282#4,4:1736\n777#4:1740\n873#4,2:1741\n1068#4:1743\n1220#4,2:1744\n1249#4,4:1746\n777#4:1750\n873#4,2:1751\n1220#4,2:1753\n1249#4,4:1755\n296#4,2:1762\n3938#5:1617\n4474#5,2:1618\n3938#5:1626\n4474#5,2:1627\n1401#5,2:1699\n27#6:1639\n27#6:1643\n27#6:1652\n27#6:1764\n20#7:1701\n20#7:1706\n20#7:1709\n20#7:1712\n20#7:1715\n20#7:1718\n20#7:1721\n*S KotlinDebug\n*F\n+ 1 ConfigApiImpl.kt\nme/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl\n*L\n1249#1:1696\n383#1:1612\n587#1:1759\n591#1:1760\n595#1:1761\n481#1:1613\n481#1:1614,3\n487#1:1620,2\n487#1:1622,4\n491#1:1629,2\n491#1:1631,4\n495#1:1635\n495#1:1636,2\n501#1:1638\n631#1:1640\n631#1:1641,2\n707#1:1644,3\n708#1:1647\n708#1:1648,2\n1014#1:1650,2\n1092#1:1653\n1092#1:1654,2\n1129#1:1656,3\n1133#1:1659,3\n1151#1:1662,3\n1155#1:1665,3\n1163#1:1668,3\n1168#1:1671,2\n1170#1:1673,2\n1231#1:1675,3\n1232#1:1678\n1232#1:1679,3\n1232#1:1682\n1232#1:1683,2\n1249#1:1685,10\n1249#1:1695\n1249#1:1697\n1249#1:1698\n1258#1:1702,2\n1266#1:1704,2\n1273#1:1707,2\n1277#1:1710,2\n1281#1:1713,2\n1285#1:1716,2\n1289#1:1719,2\n1293#1:1722,2\n1405#1:1724,2\n1405#1:1726,4\n1409#1:1730\n1409#1:1731,2\n1414#1:1733\n1455#1:1734,2\n1455#1:1736,4\n1458#1:1740\n1458#1:1741,2\n1463#1:1743\n1466#1:1744,2\n1466#1:1746,4\n1506#1:1750\n1506#1:1751,2\n1511#1:1753,2\n1511#1:1755,4\n967#1:1762,2\n487#1:1617\n487#1:1618,2\n491#1:1626\n491#1:1627,2\n1253#1:1699,2\n503#1:1639\n638#1:1643\n1014#1:1652\n967#1:1764\n1258#1:1701\n1273#1:1706\n1277#1:1709\n1281#1:1712\n1285#1:1715\n1289#1:1718\n1293#1:1721\n*E\n"])
internal object ConfigApiImpl {
   private final val gson: Gson by LazyKt.lazy({ 
      GsonBuilder().setPrettyPrinting().create()
   })
      private final get() {
         return gson$delegate.getValue() as Gson
      }


   private final val jankson: Jankson by LazyKt.lazy({ 
      Jankson.builder().build()
   })
      private final get() {
         return jankson$delegate.getValue() as Jankson
      }


   private final val isClient: Boolean by LazyKt.lazy({ 
      PlatformUtils.INSTANCE.isClient()
   })
      private final get() {
         return isClient$delegate.getValue() as java.lang.Boolean
      }


   private final var wrapperLookup: Provider?
   internal const val CHECK_NON_SYNC: Byte = 0
   internal const val IGNORE_NON_SYNC: Byte = 1
   internal const val CHECK_ACTIONS: Byte = 2
   internal const val IGNORE_NON_SYNC_AND_CHECK_ACTIONS: Byte = 3
   internal const val IGNORE_VISIBILITY: Byte = 4
   internal const val IGNORE_NON_SYNC_AND_IGNORE_VISIBILITY: Byte = 5
   internal const val RECORD_RESTARTS: Byte = 8
   internal const val CHECK_ACTIONS_AND_RECORD_RESTARTS: Byte = 10
   internal const val IGNORE_NON_SYNC_AND_CHECK_ACTIONS_AND_RECORD_RESTARTS: Byte = 11
   internal const val FLAT_WALK: Byte = 16
   internal const val IGNORE_NON_SYNC_AND_FLAT_WALK: Byte = 17
   internal const val CRITICAL_ERRORS_ONLY: Byte = 32
   internal const val IGNORE_NON_SYNC_AND_CRITICAL_ERRORS_ONLY: Byte = 33
   internal const val PROVIDE_UPDATE_TOML: Byte = 64
   internal const val MAX_CONFIG_SERIALIZATION_LENGTH: Int = Integer.MAX_VALUE
   internal final val configClass: KClass<Config> = Config::class
   internal final val configSectionClass: KClass<ConfigSection> = ConfigSection::class
   private final val seenLogs: MutableSet<String> = HashSet() as java.util.Set

   internal fun invalidateLookup() {
      ResultApiImpl.INSTANCE.invalidateProviderCaches$fzzy_config()
      wrapperLookup = null
   }

   internal fun getWrapperLookup(): Provider {
      var var10000: Provider = wrapperLookup
      if (wrapperLookup == null) {
         val it: ConfigApiImpl = this

         var immutable: Provider
         try {
            val var12: Frozen = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY)
            val fld: Field = VanillaRegistries.class.getDeclaredField("BUILDER")
            fld.setAccessible(true)
            val var13: Any = fld.get(null)
            val builder: RegistrySetBuilder = var13 as RegistrySetBuilder
            FC.INSTANCE.DEVLOG.warn("Created my own lookup without validation")
            immutable = builder.build(var12 as RegistryAccess)
         } catch (var8: Exception) {
            FC.INSTANCE.DEVLOG.error("couldn't create my own wrapper lookup")
            immutable = VanillaRegistries.createLookup()
         }

         wrapperLookup = immutable
         var10000 = immutable
      }

      return var10000
   }

   internal fun setClipboard(value: Any?) {
      if (this.isClient) {
         ConfigApiImplClient.INSTANCE.setClipboard$fzzy_config(value)
      }
   }

   internal fun getClipboard(): String? {
      return if (this.isClient) ConfigApiImplClient.INSTANCE.getClipboard$fzzy_config() else null
   }

   internal fun openScreen(scope: String) {
      if (this.isClient) {
         ConfigApiImplClient.INSTANCE.openScreen$fzzy_config(scope)
      }
   }

   internal fun isScreenOpen(scope: String): Boolean {
      return this.isClient && ConfigApiImplClient.INSTANCE.isScreenOpen$fzzy_config(scope)
   }

   internal fun registerScreenProvider(namespace: String, provider: ConfigScreenProvider) {
      if (this.isClient) {
         ConfigApiImplClient.INSTANCE.registerScreenProvider$fzzy_config(namespace, provider)
      }
   }

   internal fun openRestartScreen() {
      if (this.isClient) {
         FCC.INSTANCE.openRestartScreen()
      }
   }

   internal fun getConfig(scope: String): Config? {
      var var10000: Config = SyncedConfigRegistry.INSTANCE.getConfig$fzzy_config(scope)
      if (var10000 == null) {
         var10000 = if (this.isClient) ConfigApiImplClient.INSTANCE.getClientConfig$fzzy_config(scope) else null
      }

      return var10000
   }

   internal fun getSyncedConfig(id: Identifier): Config? {
      val var10000: SyncedConfigRegistry = SyncedConfigRegistry.INSTANCE
      val var10001: java.lang.String = id.toLanguageKey()
      return var10000.getConfig$fzzy_config(var10001)
   }

   internal fun getClientConfig(id: Identifier): Config? {
      return if (this.isClient) ConfigApiImplClient.INSTANCE.getClientConfig$fzzy_config(id) else null
   }

   internal fun <T : Config> registerConfig(config: T, configClass: () -> T, registerType: RegisterType, noGui: Boolean = ...): T {
      var var10000: Config
      when (ConfigApiImpl.WhenMappings.$EnumSwitchMapping$0[registerType.ordinal()]) {
         1 -> var10000 = this.registerBoth(config, configClass, noGui)
         2 -> var10000 = this.registerSynced(config, configClass)
         3 -> var10000 = this.registerClient(config, configClass, noGui)
         else -> throw NoWhenBranchMatchedException()
      }

      return (T)var10000
   }

   private fun <T : Config> registerBoth(config: T, configClass: () -> T, noGui: Boolean): T {
      SyncedConfigRegistry.INSTANCE.registerConfig$fzzy_config(config, RegisterType.BOTH, configClass)
      return (T)this.registerClient(config, configClass, noGui)
   }

   private fun <T : Config> registerSynced(config: T, configClass: () -> T): T {
      SyncedConfigRegistry.INSTANCE.registerConfig$fzzy_config(config, RegisterType.SERVER, configClass)
      return (T)config
   }

   private fun <T : Config> registerClient(config: T, configClass: () -> T, noGui: Boolean): T {
      if (this.isClient) {
         ConfigApiImplClient.INSTANCE.registerConfig$fzzy_config(config, configClass() as Config, configClass, noGui)
      }

      return (T)config
   }

   internal fun <T : Config> registerAndLoadConfig(configClass: () -> T, registerType: RegisterType, noGui: Boolean = ...): T {
      var var10000: Config
      when (ConfigApiImpl.WhenMappings.$EnumSwitchMapping$0[registerType.ordinal()]) {
         1 -> var10000 = this.registerAndLoadBoth(configClass, noGui)
         2 -> var10000 = this.registerAndLoadSynced(configClass)
         3 -> var10000 = this.registerAndLoadClient(configClass, noGui)
         else -> throw NoWhenBranchMatchedException()
      }

      return (T)var10000
   }

   private fun <T : Config> registerAndLoadBoth(configClass: () -> T, noGui: Boolean): T {
      return (T)this.registerBoth(readOrCreateAndValidate$fzzy_config$default(this, configClass, null, null, null, null, 30, null), configClass, noGui)
   }

   private fun <T : Config> registerAndLoadSynced(configClass: () -> T): T {
      return (T)this.registerSynced(readOrCreateAndValidate$fzzy_config$default(this, configClass, null, null, null, null, 30, null), configClass)
   }

   private fun <T : Config> registerAndLoadClient(configClass: () -> T, noGui: Boolean): T {
      return (T)this.registerClient(readOrCreateAndValidate$fzzy_config$default(this, configClass, null, null, null, null, 30, null), configClass, noGui)
   }

   internal fun isConfigLoaded(scope: String, type: RegisterType): Boolean {
      var var10000: Boolean
      when (ConfigApiImpl.WhenMappings.$EnumSwitchMapping$0[type.ordinal()]) {
         1 -> var10000 = this.isSyncedConfigLoaded$fzzy_config(scope) || this.isClientConfigLoaded$fzzy_config(scope)
         2 -> var10000 = this.isSyncedConfigLoaded$fzzy_config(scope)
         3 -> var10000 = this.isClientConfigLoaded$fzzy_config(scope)
         else -> throw NoWhenBranchMatchedException()
      }

      return var10000
   }

   internal fun isSyncedConfigLoaded(id: Identifier): Boolean {
      val var10000: SyncedConfigRegistry = SyncedConfigRegistry.INSTANCE
      val var10001: java.lang.String = id.toLanguageKey()
      return var10000.hasConfig$fzzy_config(var10001)
   }

   internal fun isSyncedConfigLoaded(scope: String): Boolean {
      var startIndex: Int = 0

      while (startIndex < scope.length()) {
         val nextStartIndex: Int = StringsKt.indexOf$default(scope, ".", startIndex, false, 4, null)
         if (nextStartIndex == -1) {
            return false
         }

         startIndex = nextStartIndex + 1
         val var10000: java.lang.String = scope.substring(0, nextStartIndex)
         if (SyncedConfigRegistry.INSTANCE.hasConfig$fzzy_config(var10000)) {
            return true
         }
      }

      return false
   }

   internal fun isClientConfigLoaded(id: Identifier): Boolean {
      return this.isClient && ConfigApiImplClient.INSTANCE.isConfigLoaded$fzzy_config(id)
   }

   internal fun isClientConfigLoaded(scope: String): Boolean {
      return this.isClient && ConfigApiImplClient.INSTANCE.isConfigLoaded$fzzy_config(scope)
   }

   internal fun <T : Config> readOrCreateAndValidate(
      configClass: () -> T,
      classInstance: T = ...,
      name: String = ...,
      folder: String = ...,
      subfolder: String = ...
   ): T {
      try {
         val start: Long = System.currentTimeMillis()
         val var8: Pair = this.makeDir$fzzy_config(folder, subfolder)
         val dir: File = var8.component1() as File
         if (!var8.component2() as java.lang.Boolean) {
            FC.INSTANCE.LOGGER
               .error("Failed to create directory [${if (subfolder.length() > 0) "./$folder/$subfolder" else "./$folder"}]. Using default config for [$name].")
               return (T)(configClass() as Config)
         } else {
            val files: ConfigApiImpl.FileResult = this.findFiles(dir, name, classInstance.fileType())
            if (files.fIn.exists()) {
               val var20: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Error(s) found while deserializing config [$name]!")
               val var21: java.lang.String = CollectionsKt.joinToString$default(
                  FilesKt.readLines$default(files.fIn, null, 1, null), "\n", null, null, 0, null, null, 62, null
               )
               val var22: Int = this.getVersion(classInstance.getClass()::class)
               val var23: ValidationResult = this.deserializeConfig$fzzy_config(classInstance, var21, var20, (byte)3, files.fInType)
               if (var23.test(ValidationResult.Errors.INSTANCE.ACTION, { it: ValidationResult.ErrorEntry.Entry ->
                  `$classInstance`.saveType().incompatibleWith$fzzy_config(it.content as Action)
               })) {
                  throw ConfigApiImpl.IncompatibleSaveTypeException(
                     "Config $name uses SaveType SEPARATE but also has incompatible @RequiresAction with Action.RESTART flags"
                  )
               } else {
                  val readConfig: Config = var23.get() as Config
                  if (!var23.isError() && !var23.test(ValidationResult.Errors.INSTANCE.VERSION, { it: ValidationResult.ErrorEntry.Entry ->
                     val bl: Boolean = `$classVersion` > (it.content as java.lang.Number).intValue()
                     if (bl) {
                        `$readConfig`.update((it.content as java.lang.Number).intValue())
                     }

                     bl
                  })) {
                     if (!(files.fIn == files.fOut)) {
                        this.writeFile(
                           readConfig,
                           files,
                           name,
                           "Error(s) encountered while re-serializing config [$name] to new file location/type! Output may not be complete."
                        )
                     }
                  } else {
                     ValidationResult.log$default(var23, null, 1, null)
                     this.writeFile(readConfig, files, name, "Error(s) encountered while re-serializing corrected config [$name]! Output may not be complete.")
                  }

                  readOrCreateAndValidate$log(folder, name, start)
                  return (T)readConfig
               }
            } else if (!files.fOut.createNewFile()) {
               FC.INSTANCE.LOGGER.error("Couldn't create new file for config [$name]. Using default config.")
               return (T)classInstance
            } else {
               val oldFilePair: Pair = this.getCompat(classInstance.getClass()::class)
               val oldFile: File = oldFilePair.getFirst() as File
               if (oldFile != null && oldFile.exists()) {
                  ValidationResult.log$default(
                     this.deserializeConfig$fzzy_config(
                        classInstance,
                        CollectionsKt.joinToString$default(FilesKt.readLines$default(oldFile, null, 1, null), "\n", null, null, 0, null, null, 62, null),
                        ValidationResult.Companion.createMutable("Error(s) encountered while converting old file for [$name]! Output may not be complete."),
                        (byte)3,
                        oldFilePair.getSecond() as FileType
                     ),
                     null,
                     1,
                     null
                  )
                  oldFile.delete()
               }

               this.writeFile(
                  classInstance, files, name, "Error(s) encountered while re-serializing config [$name] to new file location/type! Output may not be complete."
               )
               readOrCreateAndValidate$log(folder, name, start)
               return (T)classInstance
            }
         }
      } catch (var18: ConfigApiImpl.IncompatibleSaveTypeException) {
         throw IllegalStateException("Config can't be created!", var18)
      } catch (var19: java.lang.Throwable) {
         FC.INSTANCE.LOGGER.error("Critical error encountered while reading or creating [$name]. Using default config.", var19)
         return (T)(configClass() as Config)
      }
   }

   internal fun <T : Config> save(name: String, d: File, configClass: T) {
      try {
         val e: Pair = this.makeDir(d)
         val dir: File = e.component1() as File
         if (!e.component2() as java.lang.Boolean) {
            FC.INSTANCE.LOGGER.error("Couldn't create directory [$dir]. Failed to save config file $name!")
            return
         }

         val files: ConfigApiImpl.FileResult = this.findFiles(dir, name, configClass.fileType())
         if (!files.fOut.exists() && !files.fOut.createNewFile()) {
            FC.INSTANCE.LOGGER.error("Failed to save config file $name to ${files.fOut}, config not saved.")
         } else {
            val result: ValidationResult = ValidationResult.log$default(
               serializeConfig$fzzy_config$default(
                  this,
                  configClass,
                  ValidationResult.Companion.createMutable("Error(s) encountered while saving config [$name]! Output may not be complete."),
                  (byte)0,
                  files.fOutType,
                  4,
                  null
               ),
               null,
               1,
               null
            )
            FC.INSTANCE.LOGGER.info("Saved config $name to file ${files.fOut}")
            files.fOut.lastModified()
            this.writeFile(files.fOut, result.get() as java.lang.String, name, "saving config", files.fIn)
         }
      } catch (var10: java.lang.Throwable) {
         FC.INSTANCE.LOGGER.error("Critical error while trying to save config file $name!", var10)
      }
   }

   internal fun <T : Config> save(configClass: T) {
      this.save$fzzy_config(configClass.name, configClass.getDir(), configClass)
   }

   internal fun parseReader(reader: Reader): TomlElement {
      val r: BufferedReader = if (reader is BufferedReader) reader as BufferedReader else BufferedReader(reader)
      val var3: Closeable = r
      var var4: java.lang.Throwable = null

      var var11: TomlTable
      try {
         val it: BufferedReader = var3 as BufferedReader
         var11 = Toml.Default.parseToTomlTable(TomlNativeReader(r) as TomlReader)
      } catch (var9: java.lang.Throwable) {
         var4 = var9
         throw var9
      } finally {
         CloseableKt.closeFinally(var3, var4)
      }

      return var11 as TomlElement
   }

   internal fun encodeToml(toml: TomlElement): ValidationResult<String> {
      var `$this$encodeToString$iv`: ValidationResult
      try {
         val var10000: ValidationResult.Companion = ValidationResult.Companion
         val var6: StringFormat = Toml.Default as StringFormat
         (Toml.Default as StringFormat).getSerializersModule()
         `$this$encodeToString$iv` = var10000.success(var6.encodeToString(TomlElement.Companion.serializer() as SerializationStrategy, toml))
      } catch (var5: java.lang.Throwable) {
         `$this$encodeToString$iv` = ValidationResult.Companion.error("", FileType.TOML.encodeType, "Exception encountered while encoding TOML", var5)
      }

      return `$this$encodeToString$iv`
   }

   internal fun decodeToml(string: String): ValidationResult<TomlElement> {
      try {
         return ValidationResult.Companion.success(Toml.Default.parseToTomlTable(string))
      } catch (var4: java.lang.Throwable) {
         return ValidationResult.Companion.error(TomlNull.INSTANCE, FileType.TOML.decodeType, "Exception encountered while decoding TOML", var4)
      }
   }

   internal fun encodeJson(toml: TomlElement): ValidationResult<String> {
      var jsonElement: ValidationResult
      try {
         val var10000: TomlOps = TomlOps.Companion.INSTANCE
         val var10001: JsonOps = JsonOps.INSTANCE
         jsonElement = ValidationResult.Companion.success(this.gson.toJson(var10000.convertTo(var10001 as DynamicOps<JsonElement>, toml)))
      } catch (var4: java.lang.Throwable) {
         jsonElement = ValidationResult.Companion.error("", FileType.JSON.encodeType, "Exception encountered while encoding JSON", var4)
      }

      return jsonElement
   }

   internal fun decodeJson(string: String): ValidationResult<TomlElement> {
      try {
         return ValidationResult.Companion.success(JsonOps.INSTANCE.convertTo(TomlOps.Companion.INSTANCE, JsonParser.parseString(string)) as TomlElement)
      } catch (var4: java.lang.Throwable) {
         return ValidationResult.Companion.error(TomlNull.INSTANCE, FileType.JSON.decodeType, "Exception encountered while decoding JSON", var4)
      }
   }

   internal fun encodeJson5(toml: TomlElement): ValidationResult<String> {
      if (toml !is TomlTable) {
         return ValidationResult.Companion.error$default(
            ValidationResult.Companion, "", FileType.JSON5.encodeType, "Toml provided to json5 encoder not a table", null, 8, null
         )
      } else {
         var table: ValidationResult
         try {
            table = ValidationResult.Companion.success(TomlOps.Companion.convertToJson5(TomlElementKt.asTomlTable(toml)).toJson(true, true))
         } catch (var4: java.lang.Throwable) {
            table = ValidationResult.Companion.error("", FileType.JSON5.encodeType, "Exception encountered while encoding JSON5", var4)
         }

         return table
      }
   }

   internal fun decodeJson5(string: String): ValidationResult<TomlElement> {
      try {
         val var10000: JsonObject = this.jankson.load(string)
         return ValidationResult.Companion
            .success(JsonOps.INSTANCE.convertTo(TomlOps.Companion.INSTANCE, JsonParser.parseString(var10000.toJson(false, false))) as TomlElement)
         } catch (var5: java.lang.Throwable) {
         return ValidationResult.Companion.error(TomlNull.INSTANCE, FileType.JSON5.decodeType, "Critical error encountered while decoding JSON5", var5)
      }
   }

   internal fun encodeNbt(toml: TomlElement): ValidationResult<Tag> {
      var jsonElement: ValidationResult
      try {
         val var10000: TomlOps = TomlOps.Companion.INSTANCE
         val var10001: NbtOps = NbtOps.INSTANCE
         val var6: Any = var10000.convertTo(var10001 as DynamicOps, toml)
         jsonElement = ValidationResult.Companion.success(var6 as Tag)
      } catch (var4: java.lang.Throwable) {
         jsonElement = ValidationResult.Companion
            .error(
               EndTag.INSTANCE,
               ValidationResult.ErrorEntry.Type<>("NBT Encoding Problem", false, false, false, 14, null),
               "Exception encountered while encoding NBT",
               var4
            )
         }

      return jsonElement
   }

   internal fun decodeNbt(input: Tag): ValidationResult<TomlElement> {
      try {
         val var10000: Any = NbtOps.INSTANCE.convertTo(TomlOps.Companion.INSTANCE, input)
         return ValidationResult.Companion.success(var10000 as TomlElement)
      } catch (var4: java.lang.Throwable) {
         return ValidationResult.Companion
            .error(
               TomlNull.INSTANCE,
               ValidationResult.ErrorEntry.Type<>("NBT Decoding Problem", false, false, false, 14, null),
               "Exception encountered while decoding NBT",
               var4
            )
         }
   }

   @Deprecated(message = "Use overload with Mutable")
   internal fun <T : Any> serializeToToml(config: T, errorBuilder: MutableList<String>, flags: Byte = ...): ValidationResult<TomlTable> {
      val builder: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable$default(ValidationResult.Companion, null, 1, null)
      val result: ValidationResult = this.serializeToToml$fzzy_config(config, builder, flags)
      builder.entry.log({ s: java.lang.String, var2: java.lang.Throwable ->
         `$errorBuilder`.add(s)
      })
      return result
   }

   internal fun <T : Any> serializeToToml(config: T, errorHeader: String = ..., flags: Byte = ...): ValidationResult<TomlTable> {
      return this.serializeToToml$fzzy_config(config, ValidationResult.Companion.createMutable(errorHeader), flags)
   }

   internal fun <T : Any> serializeToToml(config: T, errorBuilder: Mutable, flags: Byte = ...): ValidationResult<TomlTable> {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.IllegalStateException: Anonymous class does not have Class Kotlin metadata
      //   at org.vineflower.kotlin.KotlinWriter.writeClassDefinition(KotlinWriter.java:742)
      //   at org.vineflower.kotlin.KotlinWriter.writeClass(KotlinWriter.java:309)
      //   at org.vineflower.kotlin.expr.KNewExprent.toJava(KNewExprent.java:178)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.getCastedExprent(ExprProcessor.java:1054)
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.appendParamList(InvocationExprent.java:1151)
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.toJava(InvocationExprent.java:921)
      //
      // Bytecode:
      // 000: aload 1
      // 001: ldc "config"
      // 003: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullParameter (Ljava/lang/Object;Ljava/lang/String;)V
      // 006: aload 2
      // 007: ldc_w "errorBuilder"
      // 00a: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullParameter (Ljava/lang/Object;Ljava/lang/String;)V
      // 00d: new net/peanuuutz/tomlkt/TomlTableBuilder
      // 010: dup
      // 011: bipush 0
      // 012: bipush 1
      // 013: aconst_null
      // 014: invokespecial net/peanuuutz/tomlkt/TomlTableBuilder.<init> (IILkotlin/jvm/internal/DefaultConstructorMarker;)V
      // 017: astore 4
      // 019: nop
      // 01a: aload 1
      // 01b: invokevirtual java/lang/Object.getClass ()Ljava/lang/Class;
      // 01e: invokestatic kotlin/jvm/internal/Reflection.getOrCreateKotlinClass (Ljava/lang/Class;)Lkotlin/reflect/KClass;
      // 021: astore 5
      // 023: aload 1
      // 024: instanceof me/fzzyhmstrs/fzzy_config/config/Config
      // 027: ifeq 0e3
      // 02a: aload 0
      // 02b: aload 5
      // 02d: invokespecial me/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl.getVersion (Lkotlin/reflect/KClass;)I
      // 030: istore 6
      // 032: aload 0
      // 033: aload 5
      // 035: invokespecial me/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl.tomlHeaderAnnotations (Lkotlin/reflect/KClass;)Ljava/util/List;
      // 038: checkcast java/util/Collection
      // 03b: invokestatic kotlin/collections/CollectionsKt.toMutableList (Ljava/util/Collection;)Ljava/util/List;
      // 03e: astore 7
      // 040: aload 7
      // 042: new me/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl$annotationImpl$me_fzzyhmstrs_fzzy_config_annotations_TomlHeaderComment$0
      // 045: dup
      // 046: ldc_w "Don't change this! Version used to track needed updates."
      // 049: invokespecial me/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl$annotationImpl$me_fzzyhmstrs_fzzy_config_annotations_TomlHeaderComment$0.<init> (Ljava/lang/String;)V
      // 04c: invokeinterface java/util/List.add (Ljava/lang/Object;)Z 2
      // 051: pop
      // 052: aload 4
      // 054: ldc_w "version"
      // 057: iload 6
      // 059: invokestatic net/peanuuutz/tomlkt/TomlElementKt.TomlLiteral (I)Lnet/peanuuutz/tomlkt/TomlLiteral;
      // 05c: checkcast net/peanuuutz/tomlkt/TomlElement
      // 05f: aload 7
      // 061: checkcast java/lang/Iterable
      // 064: astore 8
      // 066: astore 23
      // 068: astore 22
      // 06a: astore 21
      // 06c: bipush 0
      // 06d: istore 9
      // 06f: aload 8
      // 071: astore 10
      // 073: new java/util/ArrayList
      // 076: dup
      // 077: aload 8
      // 079: bipush 10
      // 07b: invokestatic kotlin/collections/CollectionsKt.collectionSizeOrDefault (Ljava/lang/Iterable;I)I
      // 07e: invokespecial java/util/ArrayList.<init> (I)V
      // 081: checkcast java/util/Collection
      // 084: astore 11
      // 086: bipush 0
      // 087: istore 12
      // 089: aload 10
      // 08b: invokeinterface java/lang/Iterable.iterator ()Ljava/util/Iterator; 1
      // 090: astore 13
      // 092: aload 13
      // 094: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 099: ifeq 0d0
      // 09c: aload 13
      // 09e: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 0a3: astore 14
      // 0a5: aload 11
      // 0a7: aload 14
      // 0a9: checkcast me/fzzyhmstrs/fzzy_config/annotations/TomlHeaderComment
      // 0ac: astore 15
      // 0ae: astore 24
      // 0b0: bipush 0
      // 0b1: istore 16
      // 0b3: new me/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl$annotationImpl$net_peanuuutz_tomlkt_TomlComment$0
      // 0b6: dup
      // 0b7: aload 15
      // 0b9: invokeinterface me/fzzyhmstrs/fzzy_config/annotations/TomlHeaderComment.text ()Ljava/lang/String; 1
      // 0be: invokespecial me/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl$annotationImpl$net_peanuuutz_tomlkt_TomlComment$0.<init> (Ljava/lang/String;)V
      // 0c1: checkcast net/peanuuutz/tomlkt/TomlComment
      // 0c4: aload 24
      // 0c6: swap
      // 0c7: invokeinterface java/util/Collection.add (Ljava/lang/Object;)Z 2
      // 0cc: pop
      // 0cd: goto 092
      // 0d0: aload 11
      // 0d2: checkcast java/util/List
      // 0d5: nop
      // 0d6: astore 24
      // 0d8: aload 21
      // 0da: aload 22
      // 0dc: aload 23
      // 0de: aload 24
      // 0e0: invokevirtual net/peanuuutz/tomlkt/TomlTableBuilder.element (Ljava/lang/Object;Lnet/peanuuutz/tomlkt/TomlElement;Ljava/util/List;)V
      // 0e3: aload 0
      // 0e4: aload 5
      // 0e6: invokespecial me/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl.isIgnoreVisibility (Lkotlin/reflect/KClass;)Z
      // 0e9: ifne 0f4
      // 0ec: aload 0
      // 0ed: iload 3
      // 0ee: invokespecial me/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl.ignoreVisibility (B)Z
      // 0f1: ifeq 0f8
      // 0f4: bipush 1
      // 0f5: goto 0f9
      // 0f8: bipush 0
      // 0f9: istore 6
      // 0fb: aload 5
      // 0fd: invokestatic kotlin/jvm/JvmClassMappingKt.getJavaClass (Lkotlin/reflect/KClass;)Ljava/lang/Class;
      // 100: invokevirtual java/lang/Class.getDeclaredFields ()[Ljava/lang/reflect/Field;
      // 103: dup
      // 104: ldc_w "getDeclaredFields(...)"
      // 107: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 10a: checkcast [Ljava/lang/Object;
      // 10d: astore 8
      // 10f: bipush 0
      // 110: istore 9
      // 112: aload 8
      // 114: astore 10
      // 116: new java/util/ArrayList
      // 119: dup
      // 11a: invokespecial java/util/ArrayList.<init> ()V
      // 11d: checkcast java/util/Collection
      // 120: astore 11
      // 122: bipush 0
      // 123: istore 12
      // 125: bipush 0
      // 126: istore 13
      // 128: aload 10
      // 12a: arraylength
      // 12b: istore 14
      // 12d: iload 13
      // 12f: iload 14
      // 131: if_icmpge 168
      // 134: aload 10
      // 136: iload 13
      // 138: aaload
      // 139: astore 15
      // 13b: aload 15
      // 13d: checkcast java/lang/reflect/Field
      // 140: astore 16
      // 142: bipush 0
      // 143: istore 17
      // 145: aload 16
      // 147: invokevirtual java/lang/reflect/Field.getModifiers ()I
      // 14a: invokestatic java/lang/reflect/Modifier.isTransient (I)Z
      // 14d: ifne 154
      // 150: bipush 1
      // 151: goto 155
      // 154: bipush 0
      // 155: ifeq 162
      // 158: aload 11
      // 15a: aload 15
      // 15c: invokeinterface java/util/Collection.add (Ljava/lang/Object;)Z 2
      // 161: pop
      // 162: iinc 13 1
      // 165: goto 12d
      // 168: aload 11
      // 16a: checkcast java/util/List
      // 16d: nop
      // 16e: checkcast java/lang/Iterable
      // 171: invokestatic kotlin/collections/CollectionsKt.withIndex (Ljava/lang/Iterable;)Ljava/lang/Iterable;
      // 174: astore 8
      // 176: bipush 0
      // 177: istore 9
      // 179: aload 8
      // 17b: bipush 10
      // 17d: invokestatic kotlin/collections/CollectionsKt.collectionSizeOrDefault (Ljava/lang/Iterable;I)I
      // 180: invokestatic kotlin/collections/MapsKt.mapCapacity (I)I
      // 183: bipush 16
      // 185: invokestatic kotlin/ranges/RangesKt.coerceAtLeast (II)I
      // 188: istore 10
      // 18a: aload 8
      // 18c: astore 11
      // 18e: new java/util/LinkedHashMap
      // 191: dup
      // 192: iload 10
      // 194: invokespecial java/util/LinkedHashMap.<init> (I)V
      // 197: checkcast java/util/Map
      // 19a: astore 12
      // 19c: bipush 0
      // 19d: istore 13
      // 19f: aload 11
      // 1a1: invokeinterface java/lang/Iterable.iterator ()Ljava/util/Iterator; 1
      // 1a6: astore 14
      // 1a8: aload 14
      // 1aa: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 1af: ifeq 1f6
      // 1b2: aload 14
      // 1b4: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 1b9: astore 15
      // 1bb: aload 12
      // 1bd: astore 16
      // 1bf: aload 15
      // 1c1: checkcast kotlin/collections/IndexedValue
      // 1c4: astore 17
      // 1c6: bipush 0
      // 1c7: istore 18
      // 1c9: aload 17
      // 1cb: invokevirtual kotlin/collections/IndexedValue.getValue ()Ljava/lang/Object;
      // 1ce: checkcast java/lang/reflect/Field
      // 1d1: invokevirtual java/lang/reflect/Field.getName ()Ljava/lang/String;
      // 1d4: aload 17
      // 1d6: invokevirtual kotlin/collections/IndexedValue.getIndex ()I
      // 1d9: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer;
      // 1dc: invokestatic kotlin/TuplesKt.to (Ljava/lang/Object;Ljava/lang/Object;)Lkotlin/Pair;
      // 1df: astore 17
      // 1e1: aload 16
      // 1e3: aload 17
      // 1e5: invokevirtual kotlin/Pair.getFirst ()Ljava/lang/Object;
      // 1e8: aload 17
      // 1ea: invokevirtual kotlin/Pair.getSecond ()Ljava/lang/Object;
      // 1ed: invokeinterface java/util/Map.put (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object; 3
      // 1f2: pop
      // 1f3: goto 1a8
      // 1f6: aload 12
      // 1f8: nop
      // 1f9: invokestatic kotlin/collections/MapsKt.toMutableMap (Ljava/util/Map;)Ljava/util/Map;
      // 1fc: astore 7
      // 1fe: aload 5
      // 200: invokestatic kotlin/reflect/full/KClasses.getAllSuperclasses (Lkotlin/reflect/KClass;)Ljava/util/Collection;
      // 203: invokeinterface java/util/Collection.iterator ()Ljava/util/Iterator; 1
      // 208: astore 8
      // 20a: aload 8
      // 20c: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 211: ifeq 348
      // 214: aload 8
      // 216: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 21b: checkcast kotlin/reflect/KClass
      // 21e: astore 9
      // 220: aload 9
      // 222: getstatic me/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl.configClass Lkotlin/reflect/KClass;
      // 225: invokestatic kotlin/jvm/internal/Intrinsics.areEqual (Ljava/lang/Object;Ljava/lang/Object;)Z
      // 228: ifne 20a
      // 22b: aload 9
      // 22d: getstatic me/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl.configSectionClass Lkotlin/reflect/KClass;
      // 230: invokestatic kotlin/jvm/internal/Intrinsics.areEqual (Ljava/lang/Object;Ljava/lang/Object;)Z
      // 233: ifne 20a
      // 236: aload 7
      // 238: aload 9
      // 23a: invokestatic kotlin/jvm/JvmClassMappingKt.getJavaClass (Lkotlin/reflect/KClass;)Ljava/lang/Class;
      // 23d: invokevirtual java/lang/Class.getDeclaredFields ()[Ljava/lang/reflect/Field;
      // 240: dup
      // 241: ldc_w "getDeclaredFields(...)"
      // 244: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 247: checkcast [Ljava/lang/Object;
      // 24a: astore 10
      // 24c: astore 21
      // 24e: bipush 0
      // 24f: istore 11
      // 251: aload 10
      // 253: astore 12
      // 255: new java/util/ArrayList
      // 258: dup
      // 259: invokespecial java/util/ArrayList.<init> ()V
      // 25c: checkcast java/util/Collection
      // 25f: astore 13
      // 261: bipush 0
      // 262: istore 14
      // 264: bipush 0
      // 265: istore 15
      // 267: aload 12
      // 269: arraylength
      // 26a: istore 16
      // 26c: iload 15
      // 26e: iload 16
      // 270: if_icmpge 2a7
      // 273: aload 12
      // 275: iload 15
      // 277: aaload
      // 278: astore 17
      // 27a: aload 17
      // 27c: checkcast java/lang/reflect/Field
      // 27f: astore 18
      // 281: bipush 0
      // 282: istore 19
      // 284: aload 18
      // 286: invokevirtual java/lang/reflect/Field.getModifiers ()I
      // 289: invokestatic java/lang/reflect/Modifier.isTransient (I)Z
      // 28c: ifne 293
      // 28f: bipush 1
      // 290: goto 294
      // 293: bipush 0
      // 294: ifeq 2a1
      // 297: aload 13
      // 299: aload 17
      // 29b: invokeinterface java/util/Collection.add (Ljava/lang/Object;)Z 2
      // 2a0: pop
      // 2a1: iinc 15 1
      // 2a4: goto 26c
      // 2a7: aload 13
      // 2a9: checkcast java/util/List
      // 2ac: nop
      // 2ad: aload 21
      // 2af: swap
      // 2b0: checkcast java/lang/Iterable
      // 2b3: invokestatic kotlin/collections/CollectionsKt.withIndex (Ljava/lang/Iterable;)Ljava/lang/Iterable;
      // 2b6: astore 10
      // 2b8: astore 21
      // 2ba: bipush 0
      // 2bb: istore 11
      // 2bd: aload 10
      // 2bf: bipush 10
      // 2c1: invokestatic kotlin/collections/CollectionsKt.collectionSizeOrDefault (Ljava/lang/Iterable;I)I
      // 2c4: invokestatic kotlin/collections/MapsKt.mapCapacity (I)I
      // 2c7: bipush 16
      // 2c9: invokestatic kotlin/ranges/RangesKt.coerceAtLeast (II)I
      // 2cc: istore 12
      // 2ce: aload 10
      // 2d0: astore 13
      // 2d2: new java/util/LinkedHashMap
      // 2d5: dup
      // 2d6: iload 12
      // 2d8: invokespecial java/util/LinkedHashMap.<init> (I)V
      // 2db: checkcast java/util/Map
      // 2de: astore 14
      // 2e0: bipush 0
      // 2e1: istore 15
      // 2e3: aload 13
      // 2e5: invokeinterface java/lang/Iterable.iterator ()Ljava/util/Iterator; 1
      // 2ea: astore 16
      // 2ec: aload 16
      // 2ee: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 2f3: ifeq 33a
      // 2f6: aload 16
      // 2f8: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 2fd: astore 17
      // 2ff: aload 14
      // 301: astore 18
      // 303: aload 17
      // 305: checkcast kotlin/collections/IndexedValue
      // 308: astore 19
      // 30a: bipush 0
      // 30b: istore 20
      // 30d: aload 19
      // 30f: invokevirtual kotlin/collections/IndexedValue.getValue ()Ljava/lang/Object;
      // 312: checkcast java/lang/reflect/Field
      // 315: invokevirtual java/lang/reflect/Field.getName ()Ljava/lang/String;
      // 318: aload 19
      // 31a: invokevirtual kotlin/collections/IndexedValue.getIndex ()I
      // 31d: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer;
      // 320: invokestatic kotlin/TuplesKt.to (Ljava/lang/Object;Ljava/lang/Object;)Lkotlin/Pair;
      // 323: astore 19
      // 325: aload 18
      // 327: aload 19
      // 329: invokevirtual kotlin/Pair.getFirst ()Ljava/lang/Object;
      // 32c: aload 19
      // 32e: invokevirtual kotlin/Pair.getSecond ()Ljava/lang/Object;
      // 331: invokeinterface java/util/Map.put (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object; 3
      // 336: pop
      // 337: goto 2ec
      // 33a: aload 14
      // 33c: nop
      // 33d: aload 21
      // 33f: swap
      // 340: invokeinterface java/util/Map.putAll (Ljava/util/Map;)V 2
      // 345: goto 20a
      // 348: aload 5
      // 34a: invokestatic kotlin/reflect/full/KClasses.getMemberProperties (Lkotlin/reflect/KClass;)Ljava/util/Collection;
      // 34d: checkcast java/lang/Iterable
      // 350: astore 9
      // 352: bipush 0
      // 353: istore 10
      // 355: aload 9
      // 357: astore 11
      // 359: new java/util/ArrayList
      // 35c: dup
      // 35d: invokespecial java/util/ArrayList.<init> ()V
      // 360: checkcast java/util/Collection
      // 363: astore 12
      // 365: bipush 0
      // 366: istore 13
      // 368: aload 11
      // 36a: invokeinterface java/lang/Iterable.iterator ()Ljava/util/Iterator; 1
      // 36f: astore 14
      // 371: aload 14
      // 373: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 378: ifeq 424
      // 37b: aload 14
      // 37d: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 382: astore 15
      // 384: aload 15
      // 386: checkcast kotlin/reflect/KProperty1
      // 389: astore 16
      // 38b: bipush 0
      // 38c: istore 17
      // 38e: aload 16
      // 390: instanceof kotlin/reflect/KMutableProperty
      // 393: ifeq 413
      // 396: getstatic me/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl.INSTANCE Lme/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl;
      // 399: iload 3
      // 39a: invokespecial me/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl.ignoreNonSync (B)Z
      // 39d: ifeq 3a4
      // 3a0: bipush 1
      // 3a1: goto 3b7
      // 3a4: getstatic me/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl.INSTANCE Lme/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl;
      // 3a7: aload 16
      // 3a9: checkcast kotlin/reflect/KProperty
      // 3ac: invokespecial me/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl.isNonSync (Lkotlin/reflect/KProperty;)Z
      // 3af: ifne 3b6
      // 3b2: bipush 1
      // 3b3: goto 3b7
      // 3b6: bipush 0
      // 3b7: ifeq 413
      // 3ba: aload 16
      // 3bc: checkcast kotlin/reflect/KProperty
      // 3bf: invokestatic kotlin/reflect/jvm/ReflectJvmMapping.getJavaField (Lkotlin/reflect/KProperty;)Ljava/lang/reflect/Field;
      // 3c2: dup
      // 3c3: ifnull 3cc
      // 3c6: invokevirtual java/lang/reflect/Field.getModifiers ()I
      // 3c9: goto 3d0
      // 3cc: pop
      // 3cd: sipush 128
      // 3d0: invokestatic java/lang/reflect/Modifier.isTransient (I)Z
      // 3d3: ifne 413
      // 3d6: getstatic me/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl.INSTANCE Lme/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl;
      // 3d9: aload 16
      // 3db: checkcast kotlin/reflect/KProperty
      // 3de: invokespecial me/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl.isDeprecated (Lkotlin/reflect/KProperty;)Z
      // 3e1: ifne 413
      // 3e4: iload 6
      // 3e6: ifeq 3f7
      // 3e9: getstatic me/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl.INSTANCE Lme/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl;
      // 3ec: aload 16
      // 3ee: checkcast kotlin/reflect/KMutableProperty
      // 3f1: invokespecial me/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl.trySetAccessible (Lkotlin/reflect/KMutableProperty;)Z
      // 3f4: goto 40c
      // 3f7: aload 16
      // 3f9: checkcast kotlin/reflect/KMutableProperty
      // 3fc: invokeinterface kotlin/reflect/KMutableProperty.getVisibility ()Lkotlin/reflect/KVisibility; 1
      // 401: getstatic kotlin/reflect/KVisibility.PUBLIC Lkotlin/reflect/KVisibility;
      // 404: if_acmpne 40b
      // 407: bipush 1
      // 408: goto 40c
      // 40b: bipush 0
      // 40c: ifeq 413
      // 40f: bipush 1
      // 410: goto 414
      // 413: bipush 0
      // 414: ifeq 371
      // 417: aload 12
      // 419: aload 15
      // 41b: invokeinterface java/util/Collection.add (Ljava/lang/Object;)Z 2
      // 420: pop
      // 421: goto 371
      // 424: aload 12
      // 426: checkcast java/util/List
      // 429: nop
      // 42a: checkcast java/lang/Iterable
      // 42d: astore 9
      // 42f: nop
      // 430: bipush 0
      // 431: istore 10
      // 433: aload 9
      // 435: new me/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl$serializeToToml$$inlined$sortedBy$1
      // 438: dup
      // 439: aload 7
      // 43b: invokespecial me/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl$serializeToToml$$inlined$sortedBy$1.<init> (Ljava/util/Map;)V
      // 43e: checkcast java/util/Comparator
      // 441: invokestatic kotlin/collections/CollectionsKt.sortedWith (Ljava/lang/Iterable;Ljava/util/Comparator;)Ljava/util/List;
      // 444: astore 8
      // 446: aload 8
      // 448: astore 10
      // 44a: bipush 0
      // 44b: istore 11
      // 44d: aload 10
      // 44f: dup
      // 450: ifnonnull 45e
      // 453: new java/lang/NullPointerException
      // 456: dup
      // 457: ldc_w "null cannot be cast to non-null type kotlin.collections.List<kotlin.reflect.KMutableProperty1<T, *>>"
      // 45a: invokespecial java/lang/NullPointerException.<init> (Ljava/lang/String;)V
      // 45d: athrow
      // 45e: invokeinterface java/util/List.iterator ()Ljava/util/Iterator; 1
      // 463: astore 9
      // 465: aload 9
      // 467: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 46c: ifeq 604
      // 46f: aload 9
      // 471: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 476: checkcast kotlin/reflect/KMutableProperty1
      // 479: astore 10
      // 47b: aload 10
      // 47d: aload 1
      // 47e: invokeinterface kotlin/reflect/KMutableProperty1.get (Ljava/lang/Object;)Ljava/lang/Object; 2
      // 483: astore 11
      // 485: aload 11
      // 487: instanceof me/fzzyhmstrs/fzzy_config/entry/EntryTransient
      // 48a: ifne 465
      // 48d: aload 10
      // 48f: invokeinterface kotlin/reflect/KMutableProperty1.getName ()Ljava/lang/String; 1
      // 494: astore 12
      // 496: aload 11
      // 498: instanceof me/fzzyhmstrs/fzzy_config/entry/EntrySerializer
      // 49b: ifeq 4ef
      // 49e: nop
      // 49f: iload 6
      // 4a1: ifne 4b2
      // 4a4: aload 0
      // 4a5: aload 10
      // 4a7: invokeinterface kotlin/reflect/KMutableProperty1.getAnnotations ()Ljava/util/List; 1
      // 4ac: invokespecial me/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl.isIgnoreVisibility (Ljava/util/List;)Z
      // 4af: ifeq 4b9
      // 4b2: iload 3
      // 4b3: bipush 4
      // 4b4: ior
      // 4b5: i2b
      // 4b6: goto 4ba
      // 4b9: iload 3
      // 4ba: istore 14
      // 4bc: aload 11
      // 4be: checkcast me/fzzyhmstrs/fzzy_config/entry/EntrySerializer
      // 4c1: aconst_null
      // 4c2: iload 14
      // 4c4: invokeinterface me/fzzyhmstrs/fzzy_config/entry/EntrySerializer.serializeEntry (Ljava/lang/Object;B)Lme/fzzyhmstrs/fzzy_config/util/ValidationResult; 3
      // 4c9: astore 14
      // 4cb: goto 4ea
      // 4ce: astore 15
      // 4d0: getstatic me/fzzyhmstrs/fzzy_config/util/ValidationResult.Companion Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion;
      // 4d3: getstatic net/peanuuutz/tomlkt/TomlNull.INSTANCE Lnet/peanuuutz/tomlkt/TomlNull;
      // 4d6: getstatic me/fzzyhmstrs/fzzy_config/util/ValidationResult$Errors.INSTANCE Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$Errors;
      // 4d9: invokevirtual me/fzzyhmstrs/fzzy_config/util/ValidationResult$Errors.getSERIALIZATION ()Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$ErrorEntry$Type;
      // 4dc: aload 12
      // 4de: invokedynamic makeConcatWithConstants (Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "Exception encountered serializing [\u0001]" ]
      // 4e3: aload 15
      // 4e5: invokevirtual me/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion.error (Ljava/lang/Object;Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$ErrorEntry$Type;Ljava/lang/String;Ljava/lang/Throwable;)Lme/fzzyhmstrs/fzzy_config/util/ValidationResult;
      // 4e8: astore 14
      // 4ea: aload 14
      // 4ec: goto 5c4
      // 4ef: getstatic me/fzzyhmstrs/fzzy_config/util/ValidationResult.Companion Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion;
      // 4f2: aload 11
      // 4f4: ifnull 5a6
      // 4f7: getstatic me/fzzyhmstrs/fzzy_config/updates/UpdateManager.Base Lme/fzzyhmstrs/fzzy_config/updates/UpdateManager$Base;
      // 4fa: aload 11
      // 4fc: aload 10
      // 4fe: checkcast kotlin/reflect/KCallable
      // 501: aload 12
      // 503: invokevirtual me/fzzyhmstrs/fzzy_config/updates/UpdateManager$Base.basicValidationStrategy (Ljava/lang/Object;Lkotlin/reflect/KCallable;Ljava/lang/String;)Lme/fzzyhmstrs/fzzy_config/validation/ValidatedField;
      // 506: astore 14
      // 508: aload 14
      // 50a: ifnull 536
      // 50d: iload 6
      // 50f: ifne 520
      // 512: aload 0
      // 513: aload 10
      // 515: invokeinterface kotlin/reflect/KMutableProperty1.getAnnotations ()Ljava/util/List; 1
      // 51a: invokespecial me/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl.isIgnoreVisibility (Ljava/util/List;)Z
      // 51d: ifeq 527
      // 520: iload 3
      // 521: bipush 4
      // 522: ior
      // 523: i2b
      // 524: goto 528
      // 527: iload 3
      // 528: istore 15
      // 52a: aload 14
      // 52c: aload 11
      // 52e: iload 15
      // 530: invokevirtual me/fzzyhmstrs/fzzy_config/validation/ValidatedField.trySerialize (Ljava/lang/Object;B)Lme/fzzyhmstrs/fzzy_config/util/ValidationResult;
      // 533: goto 5c0
      // 536: astore 21
      // 538: nop
      // 539: aload 21
      // 53b: aload 0
      // 53c: aload 11
      // 53e: aload 10
      // 540: invokeinterface kotlin/reflect/KMutableProperty1.getReturnType ()Lkotlin/reflect/KType; 1
      // 545: invokespecial me/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl.encodeToTomlElement (Ljava/lang/Object;Lkotlin/reflect/KType;)Lnet/peanuuutz/tomlkt/TomlElement;
      // 548: dup
      // 549: ifnull 563
      // 54c: astore 18
      // 54e: astore 22
      // 550: bipush 0
      // 551: istore 19
      // 553: getstatic me/fzzyhmstrs/fzzy_config/util/ValidationResult.Companion Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion;
      // 556: aload 18
      // 558: invokevirtual me/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion.success (Ljava/lang/Object;)Lme/fzzyhmstrs/fzzy_config/util/ValidationResult;
      // 55b: aload 22
      // 55d: swap
      // 55e: nop
      // 55f: dup
      // 560: ifnonnull 57e
      // 563: pop
      // 564: getstatic me/fzzyhmstrs/fzzy_config/util/ValidationResult.Companion Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion;
      // 567: getstatic net/peanuuutz/tomlkt/TomlNull.INSTANCE Lnet/peanuuutz/tomlkt/TomlNull;
      // 56a: getstatic me/fzzyhmstrs/fzzy_config/util/ValidationResult$Errors.INSTANCE Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$Errors;
      // 56d: invokevirtual me/fzzyhmstrs/fzzy_config/util/ValidationResult$Errors.getSERIALIZATION ()Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$ErrorEntry$Type;
      // 570: aload 12
      // 572: invokedynamic makeConcatWithConstants (Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "Couldn't serialize raw field [\u0001]" ]
      // 577: aconst_null
      // 578: bipush 8
      // 57a: aconst_null
      // 57b: invokestatic me/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion.error$default (Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion;Ljava/lang/Object;Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$ErrorEntry$Type;Ljava/lang/String;Ljava/lang/Throwable;ILjava/lang/Object;)Lme/fzzyhmstrs/fzzy_config/util/ValidationResult;
      // 57e: astore 15
      // 580: goto 5a1
      // 583: astore 16
      // 585: aload 21
      // 587: getstatic me/fzzyhmstrs/fzzy_config/util/ValidationResult.Companion Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion;
      // 58a: getstatic net/peanuuutz/tomlkt/TomlNull.INSTANCE Lnet/peanuuutz/tomlkt/TomlNull;
      // 58d: getstatic me/fzzyhmstrs/fzzy_config/util/ValidationResult$Errors.INSTANCE Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$Errors;
      // 590: invokevirtual me/fzzyhmstrs/fzzy_config/util/ValidationResult$Errors.getSERIALIZATION ()Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$ErrorEntry$Type;
      // 593: aload 12
      // 595: invokedynamic makeConcatWithConstants (Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "Exception encountered with raw data while serializing [\u0001]" ]
      // 59a: aload 16
      // 59c: invokevirtual me/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion.error (Ljava/lang/Object;Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$ErrorEntry$Type;Ljava/lang/String;Ljava/lang/Throwable;)Lme/fzzyhmstrs/fzzy_config/util/ValidationResult;
      // 59f: astore 15
      // 5a1: aload 15
      // 5a3: goto 5c0
      // 5a6: getstatic me/fzzyhmstrs/fzzy_config/util/ValidationResult.Companion Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion;
      // 5a9: getstatic net/peanuuutz/tomlkt/TomlNull.INSTANCE Lnet/peanuuutz/tomlkt/TomlNull;
      // 5ac: getstatic me/fzzyhmstrs/fzzy_config/util/ValidationResult$Errors.INSTANCE Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$Errors;
      // 5af: invokevirtual me/fzzyhmstrs/fzzy_config/util/ValidationResult$Errors.getSERIALIZATION ()Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$ErrorEntry$Type;
      // 5b2: aload 12
      // 5b4: invokedynamic makeConcatWithConstants (Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "Property [\u0001] was null during serialization!" ]
      // 5b9: aconst_null
      // 5ba: bipush 8
      // 5bc: aconst_null
      // 5bd: invokestatic me/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion.error$default (Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion;Ljava/lang/Object;Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$ErrorEntry$Type;Ljava/lang/String;Ljava/lang/Throwable;ILjava/lang/Object;)Lme/fzzyhmstrs/fzzy_config/util/ValidationResult;
      // 5c0: aload 2
      // 5c1: invokevirtual me/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion.attachTo (Lme/fzzyhmstrs/fzzy_config/util/ValidationResult;Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$ErrorEntry$Mutable;)Lme/fzzyhmstrs/fzzy_config/util/ValidationResult;
      // 5c4: astore 13
      // 5c6: aload 0
      // 5c7: aload 10
      // 5c9: checkcast kotlin/reflect/KAnnotatedElement
      // 5cc: invokevirtual me/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl.tomlAnnotations$fzzy_config (Lkotlin/reflect/KAnnotatedElement;)Ljava/util/List;
      // 5cf: astore 14
      // 5d1: aload 4
      // 5d3: aload 12
      // 5d5: aload 13
      // 5d7: invokevirtual me/fzzyhmstrs/fzzy_config/util/ValidationResult.get ()Ljava/lang/Object;
      // 5da: checkcast net/peanuuutz/tomlkt/TomlElement
      // 5dd: aload 14
      // 5df: invokevirtual net/peanuuutz/tomlkt/TomlTableBuilder.element (Ljava/lang/Object;Lnet/peanuuutz/tomlkt/TomlElement;Ljava/util/List;)V
      // 5e2: goto 465
      // 5e5: astore 5
      // 5e7: aload 2
      // 5e8: getstatic me/fzzyhmstrs/fzzy_config/util/ValidationResult$Errors.INSTANCE Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$Errors;
      // 5eb: invokevirtual me/fzzyhmstrs/fzzy_config/util/ValidationResult$Errors.getSERIALIZATION ()Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$ErrorEntry$Type;
      // 5ee: ldc_w "Exception encountered while serializing config, output may not be complete!"
      // 5f1: aload 5
      // 5f3: invokevirtual me/fzzyhmstrs/fzzy_config/util/ValidationResult$ErrorEntry$Mutable.addError (Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$ErrorEntry$Type;Ljava/lang/String;Ljava/lang/Throwable;)Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$ErrorEntry$Mutable;
      // 5f6: pop
      // 5f7: getstatic me/fzzyhmstrs/fzzy_config/util/ValidationResult.Companion Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion;
      // 5fa: aload 4
      // 5fc: invokevirtual net/peanuuutz/tomlkt/TomlTableBuilder.build ()Lnet/peanuuutz/tomlkt/TomlTable;
      // 5ff: aload 2
      // 600: invokevirtual me/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion.ofMutable (Ljava/lang/Object;Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$ErrorEntry$Mutable;)Lme/fzzyhmstrs/fzzy_config/util/ValidationResult;
      // 603: areturn
      // 604: getstatic me/fzzyhmstrs/fzzy_config/util/ValidationResult.Companion Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion;
      // 607: aload 4
      // 609: invokevirtual net/peanuuutz/tomlkt/TomlTableBuilder.build ()Lnet/peanuuutz/tomlkt/TomlTable;
      // 60c: aload 2
      // 60d: invokevirtual me/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion.ofMutable (Ljava/lang/Object;Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$ErrorEntry$Mutable;)Lme/fzzyhmstrs/fzzy_config/util/ValidationResult;
      // 610: areturn
   }

   internal fun <T : Config> serializeConfigSafe(config: T, errorHeader: String = ..., flags: Byte = ..., fileType: FileType = ...): ValidationResult<String> {
      return this.serializeConfig$fzzy_config(config, ValidationResult.Companion.createMutable(errorHeader), flags, fileType)
   }

   @Deprecated(message = "Use overload with Mutable param")
   internal fun <T : Any> serializeConfig(config: T, errorBuilder: MutableList<String>, flags: Byte = ..., fileType: FileType = ...): ValidationResult<String> {
      return ValidationResult.Companion
         .outmap(this.serializeToToml$fzzy_config(config, errorBuilder, flags), fileType.me/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl##Lambda_22_1373(fileType))
      }

   internal fun <T : Any> serializeConfig(config: T, errorHeader: String = ..., flags: Byte = ..., fileType: FileType = ...): ValidationResult<String> {
      return ValidationResult.Companion
         .outmap(
            this.serializeToToml$fzzy_config(config, ValidationResult.Companion.createMutable(errorHeader), flags),
            fileType.me/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl##Lambda_22_1373(fileType)
         )
      }

   internal fun <T : Any> serializeConfig(config: T, errorBuilder: Mutable, flags: Byte = ..., fileType: FileType = ...): ValidationResult<String> {
      return ValidationResult.Companion
         .outmap(this.serializeToToml$fzzy_config(config, errorBuilder, flags), fileType.me/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl##Lambda_22_1373(fileType))
      }

   private fun <T : Config, M> serializeUpdateToToml(config: T, manager: M, errorBuilder: Mutable, flags: Byte): ValidationResult<TomlTable>
      where M : UpdateManager
      
      M : BasicValidationProvider
   {
      val toml: TomlTableBuilder = TomlTableBuilder(0, 1, null)

      try {
         val var10002: java.lang.String = config.getId().toLanguageKey()
         this.walk$fzzy_config(
            config,
            var10002,
            flags,
            { var4: Any, var5: java.lang.String, str: java.lang.String, v: Any, prop: KMutableProperty, var9: java.util.List, var10: java.util.List, var11: ConfigApiImpl.WalkCallback ->
               if (`$manager`.hasUpdate(str)) {
                  if (v is EntrySerializer) {
                     TomlTableBuilder.element$default(
                        `$toml`,
                        str,
                        ValidationResult.Companion.attachTo((v as EntrySerializer).serializeEntry(null, `$flags`), `$errorBuilder`).get(),
                        null,
                        4,
                        null
                     )
                  } else if (v != null) {
                     val basicValidation: ValidatedField = (`$manager` as BasicValidationProvider).basicValidationStrategy(v, prop as KCallable<*>, str)
                     if (basicValidation != null) {
                        TomlTableBuilder.element$default(
                           `$toml`, str, ValidationResult.Companion.attachTo(basicValidation.trySerialize(v, `$flags`), `$errorBuilder`).get(), null, 4, null
                        )
                     }
                  }
               }
            }
         )
      } catch (var7: java.lang.Throwable) {
         errorBuilder.addError(
            ValidationResult.Errors.INSTANCE.SERIALIZATION, "Critical error encountered while serializing config update, update may be incomplete!", var7
         )
         return ValidationResult.Companion.ofMutable(toml.build(), errorBuilder)
      }

      return ValidationResult.Companion.ofMutable(toml.build(), errorBuilder)
   }

   internal fun <T : Config, M> serializeUpdate(config: T, manager: M, errorHeader: String = ..., flags: Byte = ...): ValidationResult<String>
      where M : UpdateManager
      
      M : BasicValidationProvider
   {
      return ValidationResult.Companion
         .map(
            this.serializeUpdateToToml(config, manager, ValidationResult.Companion.createMutable(errorHeader), flags),
            Toml.Default.me/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl##Lambda_24_1428(Toml.Default)
         )
      }

   internal fun <T : Config, M> serializeUpdate(config: T, manager: M, errorBuilder: Mutable, flags: Byte = ...): ValidationResult<String>
      where M : UpdateManager
      
      M : BasicValidationProvider
   {
      return ValidationResult.Companion
         .map(
            this.serializeUpdateToToml(config, manager, errorBuilder, flags),
            Toml.Default.me/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl##Lambda_25_1428(Toml.Default)
         )
      }

   internal fun serializeEntry(entry: Entry<*, *>, flags: Byte = ...): ValidationResult<String> {
      return ValidationResult.Companion.map(ValidationResult.Companion.map(entry.serializeEntry(null, flags), { it: TomlElement ->
         TomlTableBuilder.element$default(TomlTableBuilder(0, 1, null), "entry", it, null, 4, null)
         Unit.INSTANCE
      }), Toml.Default.me/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl##Lambda_27_1428(Toml.Default))
   }

   @Deprecated(message = "Use overload with Mutable input")
   internal fun <T : Any> deserializeFromToml(config: T, toml: TomlElement, errorBuilder: MutableList<String>, flags: Byte = ...): ValidationResult<T> {
      val result: ValidationResult = this.deserializeFromToml$fzzy_config(
         config, toml, ValidationResult.Companion.createMutable$default(ValidationResult.Companion, null, 1, null), flags
      )
      result.log({ s: java.lang.String, var2: java.lang.Throwable ->
         `$errorBuilder`.add(s)
      })
      return result
   }

   internal fun <T : Any> deserializeFromToml(config: T, toml: TomlElement, errorHeader: String = ..., flags: Byte = ...): ValidationResult<T> {
      return (ValidationResult<T>)this.deserializeFromToml$fzzy_config(config, toml, ValidationResult.Companion.createMutable(errorHeader), flags)
   }

   internal fun <T : Any> deserializeFromToml(config: T, toml: TomlElement, errorBuilder: Mutable, flags: Byte): ValidationResult<T> {
      if (toml !is TomlTable) {
         ValidationResult.ErrorEntry.Mutable.addError$default(
            errorBuilder,
            ValidationResult.Errors.INSTANCE.FILE_STRUCTURE,
            "TomlElement passed to deserializeFromToml not a TomlTable! Deserialization aborted.",
            null,
            4,
            null
         )
         return (ValidationResult<T>)ValidationResult.Companion.ofMutable(config, errorBuilder)
      } else {
         val clazz: KClass = config.getClass()::class
         val tomlMap: HashMap = HashMap(toml as java.util.Map)

         try {
            val `$this$filter$iv`: Boolean = this.checkActions(flags)
            val `$i$f$filter`: Boolean = `$this$filter$iv` && this.recordRestarts(flags)
            val `$this$filterTo$iv$iv`: Action = this.getAction$fzzy_config(clazz.getAnnotations())
            val `destination$iv$iv`: Boolean = this.ignoreVisibility(flags) || this.isIgnoreVisibility(clazz)
            val var15: java.lang.Iterable = KClasses.getMemberProperties(clazz)
            val name: java.util.Collection = ArrayList()

            for (action in var15) {
               var var74: Boolean
               run label342@{
                  val e: KProperty1 = action as KProperty1
                  if (action as KProperty1 is KMutableProperty
                     && (INSTANCE.ignoreNonSync(flags) || !INSTANCE.isNonSync((action as KProperty1) as KProperty<*>))) {
                     val var10000: Field = ReflectJvmMapping.getJavaField(e as KProperty)
                     if (!Modifier.isTransient(if (var10000 != null) var10000.getModifiers() else 128)
                        && (
                           if (`destination$iv$iv`)
                              INSTANCE.trySetAccessible(e as KMutableProperty<*>)
                              else
                              (e as KMutableProperty).getVisibility() === KVisibility.PUBLIC
                        )) {
                        var74 = true
                        return@label342
                     }
                  }

                  var74 = false
               }

               if (var74) {
                  name.add(action)
               }
            }

            for (var46 in name as java.util.List) {
               val var49: Any = var46.get(config)
               if (var49 !is EntryTransient) {
                  val var51: java.lang.String = var46.getName()
                  val var52: TomlElement = tomlMap.remove(var51) as TomlElement
                  if (var52 != null && var52 !is TomlNull) {
                     if (var49 is EntryDeserializer) {
                        val var54: Action = this.requiredAction(`$this$filter$iv`, var46 as KCallable<*>, `$this$filterTo$iv$iv`)
                        val var59: Byte = if (!`destination$iv$iv` && !this.isIgnoreVisibility(var46.getAnnotations())) flags else (byte)(flags or 4)
                        val var77: ValidationResult.Companion = ValidationResult.Companion
                        val var10001: ValidationResult
                        if (var49 is Supplier && var54 != null) {
                           errorBuilder.addError(ValidationResult.Errors.INSTANCE.ACTION, { b: ValidationResult.ErrorEntry.Builder ->
                              b.content(`$action`)
                           })
                           val var63: ValidationResult = (var49 as EntryDeserializer).deserializeEntry(var52, var51, var59)
                           if (var54.restartPrompt && var63.has(ValidationResult.Errors.INSTANCE.CHANGED)) {
                              var var88: java.lang.String
                              run label349@{
                                 val var86: Config = config as? Config
                                 if ((config as? Config) != null) {
                                    val var87: Identifier = var86.getId()
                                    if (var87 != null) {
                                       var88 = var87.toLanguageKey()
                                       if (var88 != null) {
                                          return@label349
                                       }
                                    }
                                 }

                                 var88 = ""
                              }

                              INSTANCE.addRestart(errorBuilder, `$i$f$filter`, var54, "$var88.$var51")
                           }

                           var10001 = var63
                        } else {
                           var10001 = (var49 as EntryDeserializer).deserializeEntry(var52, var51, var59)
                        }

                        var77.attachTo(var10001, errorBuilder)
                     } else {
                        val var53: ValidatedField = UpdateManager.Base.basicValidationStrategy(var49, var46 as KCallable<*>, var51)
                        if (var53 != null) {
                           val var58: Byte = if (!`destination$iv$iv` && !this.isIgnoreVisibility(var46.getAnnotations())) flags else (byte)(flags or 4)
                           var53.trySetQuiet(var49)
                           val var62: ValidationResult = var53.deserializeEntry(var52, var51, var58)

                           try {
                              val var65: Action = this.requiredAction(`$this$filter$iv`, var46 as KCallable<*>, `$this$filterTo$iv$iv`)
                              if (var65 != null) {
                                 errorBuilder.addError(ValidationResult.Errors.INSTANCE.ACTION, { b: ValidationResult.ErrorEntry.Builder ->
                                    b.content(`$action`)
                                 })
                                 if (var65.restartPrompt && var62.has(ValidationResult.Errors.INSTANCE.CHANGED)) {
                                    var var85: java.lang.String
                                    run label358@{
                                       val var83: Config = config as? Config
                                       if ((config as? Config) != null) {
                                          val var84: Identifier = var83.getId()
                                          if (var84 != null) {
                                             var85 = var84.toLanguageKey()
                                             if (var85 != null) {
                                                return@label358
                                             }
                                          }
                                       }

                                       var85 = ""
                                    }

                                    this.addRestart(errorBuilder, `$i$f$filter`, var65, "$var85.$var51")
                                 }
                              }

                              if (`destination$iv$iv`) {
                                 this.trySetAccessible(var46 as KMutableProperty<*>)
                              }

                              var46.getSetter().call(arrayOf(config, var62.get()))
                           } catch (var28: java.lang.Throwable) {
                              errorBuilder.addError(
                                 ValidationResult.Errors.INSTANCE.DESERIALIZATION, "Exception while deserializing basic validation [$var51]", var28
                              )
                           }

                           errorBuilder.addError(var62)
                        } else {
                           try {
                              val var56: Action = this.requiredAction(`$this$filter$iv`, var46 as KCallable<*>, `$this$filterTo$iv$iv`)
                              if (var56 != null) {
                                 errorBuilder.addError(ValidationResult.Errors.INSTANCE.ACTION, { b: ValidationResult.ErrorEntry.Builder ->
                                    b.content(`$action`)
                                 })
                                 if (`destination$iv$iv`) {
                                    this.trySetAccessible(var46 as KMutableProperty<*>)
                                 }

                                 val var75: Setter = var46.getSetter()
                                 val var61: Array<Any> = arrayOf(config, null)
                                 val var64: Any = this.validateNumber(this.decodeFromTomlElement(var52, var46.getReturnType()), var46 as KProperty<*>)
                                 if (var56.restartPrompt && !(var49 == var64)) {
                                    var var82: java.lang.String
                                    run label370@{
                                       val var10004: Config = config as? Config
                                       if ((config as? Config) != null) {
                                          val var81: Identifier = var10004.getId()
                                          if (var81 != null) {
                                             var82 = var81.toLanguageKey()
                                             if (var82 != null) {
                                                return@label370
                                             }
                                          }
                                       }

                                       var82 = ""
                                    }

                                    INSTANCE.addRestart(errorBuilder, `$i$f$filter`, var56, "$var82.$var51")
                                 }

                                 var61[1] = var64
                                 var75.call(var61)
                              } else {
                                 if (`destination$iv$iv`) {
                                    this.trySetAccessible(var46 as KMutableProperty<*>)
                                 }

                                 var46.getSetter()
                                    .call(arrayOf(config, this.validateNumber(this.decodeFromTomlElement(var52, var46.getReturnType()), var46 as KProperty<*>)))
                                 }
                           } catch (var29: java.lang.Throwable) {
                              val var55: ValidationResult.ErrorEntry.Mutable = errorBuilder.addError(
                                 ValidationResult.Errors.INSTANCE.DESERIALIZATION, "Exception while deserializing raw field [$var51]", var29
                              )
                           }
                        }
                     }
                  } else if (!this.isDeprecated(var46 as KProperty<*>)) {
                     ValidationResult.ErrorEntry.Mutable.addError$default(
                        errorBuilder, ValidationResult.Errors.INSTANCE.DESERIALIZATION, "TomlElement [$var51] was missing or null.", null, 4, null
                     )
                  }
               }
            }
         } catch (var30: java.lang.Throwable) {
            errorBuilder.addError(ValidationResult.Errors.INSTANCE.DESERIALIZATION, "Exception encountered while deserializing TOML", var30)
         }

         val var78: java.util.Set = tomlMap.keySet()
         var var31: java.lang.Iterable = var78
         var var79: Boolean
         if (var78 is java.util.Collection && (var78 as java.util.Collection).isEmpty()) {
            var79 = false
         } else {
            run label388@{
               for (var37 in var31) {
                  if (!(var37 as java.lang.String == "version")) {
                     var79 = true
                     return@label388
                  }
               }

               var79 = false
            }
         }

         if (var79) {
            val var80: ValidationResult.ErrorEntry.Type = ValidationResult.Errors.INSTANCE.FILE_STRUCTURE
            val var10002: java.lang.String = clazz.getSimpleName()
            val var10003: java.util.Set = tomlMap.keySet()
            var31 = var10003
            val var38: java.util.Collection = ArrayList()

            for (var44 in var31) {
               if (!(var44 as java.lang.String == "version")) {
                  var38.add(var44)
               }
            }

            ValidationResult.ErrorEntry.Mutable.addError$default(
               errorBuilder, var80, "Config file for $var10002 contained obsolete or non-matching keys: ${var38 as java.util.List}", null, 4, null
            )
         }

         return (ValidationResult<T>)ValidationResult.Companion.ofMutable(config, errorBuilder)
      }
   }

   internal fun <T : Config> deserializeConfigSafe(config: T, string: String, errorHeader: String = ..., flags: Byte = ..., fileType: FileType = ...): ValidationResult<
         T
      > {
      return (ValidationResult<T>)this.deserializeConfig$fzzy_config(config, string, errorHeader, flags, fileType)
   }

   @Deprecated(message = "Use overload with Mutable input")
   internal fun <T : Any> deserializeConfig(config: T, string: String, errorBuilder: MutableList<String>, flags: Byte = ..., fileType: FileType = ...): ValidationResult<
         T
      > {
      val builder: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable$default(ValidationResult.Companion, null, 1, null)
      val result: ValidationResult = this.deserializeConfig$fzzy_config(config, string, builder, flags, fileType)
      builder.entry.log({ s: java.lang.String, var2: java.lang.Throwable ->
         `$errorBuilder`.add(s)
      })
      return result
   }

   internal fun <T : Any> deserializeConfig(config: T, string: String, errorHeader: String = ..., flags: Byte = ..., fileType: FileType = ...): ValidationResult<
         T
      > {
      return (ValidationResult<T>)this.deserializeConfig$fzzy_config(config, string, ValidationResult.Companion.createMutable(errorHeader), flags, fileType)
   }

   internal fun <T : Any> deserializeConfig(config: T, string: String, errorBuilder: Mutable, flags: Byte = ..., fileType: FileType = ...): ValidationResult<T> {
      var var13: TomlTable
      try {
         val tomlResult: ValidationResult = fileType.decode(string)
         if (tomlResult.isError()) {
            ValidationResult.ErrorEntry.Mutable.addError$default(
               errorBuilder,
               ValidationResult.Errors.INSTANCE.FILE_STRUCTURE,
               "Toml for config ${config.getClass().getCanonicalName()} is corrupted or improperly formatted for parsing",
               null,
               4,
               null
            )
            return (ValidationResult<T>)ValidationResult.Companion.ofMutable(config, errorBuilder)
         }

         var13 = TomlElementKt.asTomlTable(tomlResult.get() as TomlElement)
      } catch (var12: java.lang.Throwable) {
         errorBuilder.addError(
            ValidationResult.Errors.INSTANCE.FILE_STRUCTURE,
            "Config file for ${config.getClass().getCanonicalName()} is critically corrupted or improperly formatted for parsing",
            var12
         )
         return (ValidationResult<T>)ValidationResult.Companion.ofMutable(config, errorBuilder)
      }

      val toml: TomlTable = var13
      if (var13.containsKey("version")) {
         try {
            val var10000: TomlElement = toml.get("version") as TomlElement
            if (var10000 != null) {
               val var14: TomlLiteral = TomlElementKt.asTomlLiteral(var10000)
               if (var14 != null) {
                  errorBuilder.addError(ValidationResult.Errors.INSTANCE.VERSION, { b: ValidationResult.ErrorEntry.Builder ->
                     b.content(`$it`)
                  })
               }
            }
         } catch (var11: java.lang.Throwable) {
            errorBuilder.addError(ValidationResult.Errors.INSTANCE.FILE_STRUCTURE, "Exception while parsing config version", var11)
         }
      }

      return (ValidationResult<T>)this.deserializeFromToml$fzzy_config(config, var13 as TomlElement, errorBuilder, flags)
   }

   private fun <T : Any> deserializeUpdateFromToml(config: T, toml: TomlElement, errorBuilder: Mutable, flags: Byte): ValidationResult<T> {
      try {
         val checkActions: Boolean = this.checkActions(flags)
         val e: Boolean = checkActions && this.recordRestarts(flags)
         val globalAction: Action = this.getAction$fzzy_config((config.getClass()::class).getAnnotations())
         if (toml !is TomlTable) {
            ValidationResult.ErrorEntry.Mutable.addError$default(
               errorBuilder,
               ValidationResult.Errors.INSTANCE.FILE_STRUCTURE,
               "TomlElement passed to deserializeUpdateFromToml not a TomlTable! Deserialization aborted.",
               null,
               4,
               null
            )
            return (ValidationResult<T>)ValidationResult.Companion.ofMutable(config, errorBuilder)
         }

         var var11: java.lang.String
         run label43@{
            val var10000: Config = config as? Config
            if ((config as? Config) != null) {
               val var10: Identifier = var10000.getId()
               if (var10 != null) {
                  var11 = var10.toLanguageKey()
                  if (var11 != null) {
                     return@label43
                  }
               }
            }

            var11 = ""
         }

         this.walk$fzzy_config(
            config,
            var11,
            flags,
            { c: Any, var8: java.lang.String, str: java.lang.String, v: Any, prop: KMutableProperty, var12: java.util.List, var13: java.util.List, var14: ConfigApiImpl.WalkCallback ->
               val var10000: TomlElement = (`$toml` as TomlTable).get(str) as TomlElement
               if (var10000 != null) {
                  if (v !is EntryDeserializer) {
                     if (v != null) {
                        val var23: Entry = UpdateManager.Base.getValidation(v, prop as KCallable<*>, str, `$id`, INSTANCE.isClient)
                        if (var23 != null) {
                           var23.trySetQuiet(v)
                           val var24: ValidationResult = var23.deserializeEntry(var10000, str, `$flags`)

                           try {
                              val var25: Action = INSTANCE.requiredAction(`$checkActions`, prop as KCallable<*>, `$globalAction`)
                              if (var25 != null) {
                                 `$errorBuilder`.addError(ValidationResult.Errors.INSTANCE.ACTION, { b: ValidationResult.ErrorEntry.Builder ->
                                    b.content(`$action`)
                                 })
                                 if (var25.restartPrompt && var24.has(ValidationResult.Errors.INSTANCE.CHANGED)) {
                                    INSTANCE.addRestart(`$errorBuilder`, `$recordRestarts`, var25, "$`$id`.$str")
                                 }
                              }

                              prop.getSetter().call(arrayOf(c, var24.get()))
                           } catch (var22: java.lang.Throwable) {
                              `$errorBuilder`.addError(
                                 ValidationResult.Errors.INSTANCE.DESERIALIZATION, "Exception while deserializing basic validation [$str] for update", var22
                              )
                           }

                           `$errorBuilder`.addError(var24)
                        }
                     }
                  } else {
                     val basicValidation: Action = INSTANCE.requiredAction(`$checkActions`, prop as KCallable<*>, `$globalAction`)
                     val var27: ValidationResult.Companion = ValidationResult.Companion
                     val var10001: ValidationResult
                     if (v is Supplier && basicValidation != null) {
                        `$errorBuilder`.addError(ValidationResult.Errors.INSTANCE.ACTION, { b: ValidationResult.ErrorEntry.Builder ->
                           b.content(`$action`)
                        })
                        val result: ValidationResult = (v as EntryDeserializer).deserializeEntry(var10000, str, `$flags`)
                        if (basicValidation.restartPrompt && result.has(ValidationResult.Errors.INSTANCE.CHANGED)) {
                           INSTANCE.addRestart(`$errorBuilder`, `$recordRestarts`, basicValidation, "$`$id`.$str")
                        }

                        var10001 = result
                     } else {
                        var10001 = (v as EntryDeserializer).deserializeEntry(var10000, str, `$flags`)
                     }

                     var27.attachTo(var10001, `$errorBuilder`)
                  }
               }
            }
         )
      } catch (var9: java.lang.Throwable) {
         errorBuilder.addError(ValidationResult.Errors.INSTANCE.DESERIALIZATION, "Exception encountered while deserializing TOML update", var9)
      }

      return (ValidationResult<T>)ValidationResult.Companion.ofMutable(config, errorBuilder)
   }

   internal fun <T : Config> deserializeUpdate(config: T, string: String, errorHeader: String = ..., flags: Byte = ...): ValidationResult<T> {
      return (ValidationResult<T>)this.deserializeUpdate(config, string, ValidationResult.Companion.createMutable(errorHeader), flags)
   }

   private fun <T : Config> deserializeUpdate(config: T, string: String, errorBuilder: Mutable, flags: Byte = 0): ValidationResult<T> {
      var var6: TomlTable
      try {
         var6 = Toml.Default.parseToTomlTable(string)
      } catch (var8: java.lang.Throwable) {
         return (ValidationResult<T>)ValidationResult.Companion
            .error(
               config,
               ValidationResult.Errors.INSTANCE.FILE_STRUCTURE,
               "Config ${config.getClass().getCanonicalName()} is corrupted or improperly formatted for parsing",
               var8
            )
         }

      return (ValidationResult<T>)this.deserializeUpdateFromToml(config, var6 as TomlElement, errorBuilder, flags)
   }

   private fun deserializeFileUpdateFromToml(
      entry: ConfigEntry<*>,
      toml: TomlElement,
      errorBuilder: Mutable,
      flags: Byte,
      permissionChecker: me.fzzyhmstrs.fzzy_config.impl.ConfigApiImpl.PermissionChecker
   ): ValidationResult<me.fzzyhmstrs.fzzy_config.impl.ConfigApiImpl.FileUpdateResult> {
      val outputBuilder: TomlTableBuilder = TomlTableBuilder(0, 1, null)

      try {
         val checkActions: Boolean = this.checkActions(flags)
         val e: Boolean = checkActions && this.recordRestarts(flags)
         val globalAction: Action = this.getAction$fzzy_config((entry.config.getClass()::class).getAnnotations())
         if (toml !is TomlTable) {
            ValidationResult.ErrorEntry.Mutable.addError$default(
               errorBuilder,
               ValidationResult.Errors.INSTANCE.FILE_STRUCTURE,
               "TomlElement passed to deserializeUpdateFromToml not a TomlTable! Deserialization aborted.",
               null,
               4,
               null
            )
            return ValidationResult.Companion.ofMutable(ConfigApiImpl.FileUpdateResult(entry.config, TomlTable.Companion.getEmpty()), errorBuilder)
         } else {
            var liveConfig: Config
            var writeConfig: Config
            var var18: java.lang.String
            run label59@{
               liveConfig = entry.config
               writeConfig = entry.configCreator() as Config
               val var10000: Config = if (liveConfig is Config) liveConfig else null
               if ((if (liveConfig is Config) liveConfig else null) != null) {
                  val var17: Identifier = var10000.getId()
                  if (var17 != null) {
                     var18 = var17.toLanguageKey()
                     if (var18 != null) {
                        return@label59
                     }
                  }
               }

               var18 = ""
            }

            this.biWalk$fzzy_config(
               liveConfig,
               writeConfig,
               var18,
               flags,
               { liveC: Any, writeC: Any, var13: java.lang.String, str: java.lang.String, liveV: Any, writeV: Any, liveProp: KMutableProperty, writeProp: KMutableProperty, annotations: java.util.List, var20: java.util.List ->
                  val var10000: TomlElement = `$flattenedToml`.get(str) as TomlElement
                  if (var10000 != null) {
                     if (writeV !is ConfigSection) {
                        if (writeV is EntryDeserializer && liveV is Supplier) {
                           if ((writeV as EntryDeserializer).deserializeEntry(var10000, str, `$flags`).has(ValidationResult.Errors.INSTANCE.CHANGED)) {
                              val var28: PermResult = `$permissionChecker`.check(liveV, liveC, `$id`, str, annotations, `$clientOnly`)
                              if (!var28.success) {
                                 ValidationResult.ErrorEntry.Mutable.addError$default(
                                    `$errorBuilder`, ValidationResult.Errors.INSTANCE.ACCESS_VIOLATION, "${var28.message}: $str", null, 4, null
                                 )
                              } else {
                                 val var29: Action = INSTANCE.requiredAction(`$checkActions`, liveProp as KCallable<*>, `$globalAction`)
                                 if (`$updateToml` && !INSTANCE.isNonSync$fzzy_config(annotations)) {
                                    TomlTableBuilder.element$default(`$outputBuilder`, str, var10000, null, 4, null)
                                 }

                                 if (var29 != null && var29.restartPrompt) {
                                    INSTANCE.addRestart(`$errorBuilder`, `$recordRestarts`, var29, "$`$id`.$str")
                                 }

                                 if (var29 != null) {
                                    `$errorBuilder`.addError(ValidationResult.Errors.INSTANCE.ACTION, { b: ValidationResult.ErrorEntry.Builder ->
                                       b.content(`$action`)
                                    })
                                 }
                              }
                           }
                        } else if (writeV != null) {
                           val basicValidation: Entry = UpdateManager.Base.getValidation(writeV, writeProp as KCallable<*>, str, `$id`, INSTANCE.isClient)
                           if (basicValidation != null) {
                              basicValidation.trySetQuiet(writeV)
                              val writeResult: ValidationResult = basicValidation.deserializeEntry(var10000, str, `$flags`)
                              if (writeResult.has(ValidationResult.Errors.INSTANCE.CHANGED)) {
                                 val permResult: PermResult = `$permissionChecker`.check(liveV, liveC, `$id`, str, annotations, `$clientOnly`)
                                 if (!permResult.success) {
                                    ValidationResult.ErrorEntry.Mutable.addError$default(
                                       `$errorBuilder`, ValidationResult.Errors.INSTANCE.ACCESS_VIOLATION, "${permResult.message}: $str", null, 4, null
                                    )
                                 } else {
                                    writeProp.getSetter().call(arrayOf(writeC, writeResult.get()))
                                    val var30: Action = INSTANCE.requiredAction(`$checkActions`, liveProp as KCallable<*>, `$globalAction`)
                                    if (`$updateToml` && !INSTANCE.isNonSync$fzzy_config(annotations)) {
                                       TomlTableBuilder.element$default(`$outputBuilder`, str, var10000, null, 4, null)
                                    }

                                    if (var30 != null && var30.restartPrompt) {
                                       INSTANCE.addRestart(`$errorBuilder`, `$recordRestarts`, var30, "$`$id`.$str")
                                    }

                                    if (var30 != null) {
                                       `$errorBuilder`.addError(ValidationResult.Errors.INSTANCE.ACTION, { b: ValidationResult.ErrorEntry.Builder ->
                                          b.content(`$action`)
                                       })
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            )
            return ValidationResult.Companion.ofMutable(ConfigApiImpl.FileUpdateResult(writeConfig, outputBuilder.build()), errorBuilder)
         }
      } catch (var16: java.lang.Throwable) {
         errorBuilder.addError(ValidationResult.Errors.INSTANCE.DESERIALIZATION, "Exception encountered while deserializing TOML update", var16)
         return ValidationResult.Companion.ofMutable(ConfigApiImpl.FileUpdateResult(entry.config, outputBuilder.build()), errorBuilder)
      }
   }

   internal fun deserializeFileUpdate(
      entry: ConfigEntry<*>,
      path: Path,
      errorHeader: String,
      flags: Byte,
      permissionChecker: me.fzzyhmstrs.fzzy_config.impl.ConfigApiImpl.PermissionChecker
   ): ValidationResult<me.fzzyhmstrs.fzzy_config.impl.ConfigApiImpl.FileUpdateResult> {
      val file: File = path.toFile()
      label16@
      if (!file.exists()) {
         return ValidationResult.Companion.error$default(
            ValidationResult.Companion,
            ConfigApiImpl.FileUpdateResult(entry.config, TomlTable.Companion.getEmpty()),
            ValidationResult.Errors.INSTANCE.FILE_STRUCTURE,
            "Unexpected file update error; $path is supposed to be the file for ${entry.config.getId()}, but it's missing.",
            null,
            8,
            null
         )
      } else {
         val tomlResult: ValidationResult = entry.config
            .fileType()
            .decode(CollectionsKt.joinToString$default(FilesKt.readLines$default(file, null, 1, null), "\n", null, null, 0, null, null, 62, null))
            return if (tomlResult.isError())
            ValidationResult.Companion
               .bimap(
                  tomlResult,
                  { var1: ValidationResult ->
                     ValidationResult.Companion
                        .error(
                           ConfigApiImpl.FileUpdateResult(`$entry`.config, TomlTable.Companion.getEmpty()),
                           ValidationResult.Errors.INSTANCE.INVALID,
                           { b: ValidationResult.ErrorEntry.Builder ->
                              b.content("Parse error after config file updated manually")
                           }
                        )
                     }
               )
            else
            this.deserializeFileUpdateFromToml(
               entry, tomlResult.get() as TomlElement, ValidationResult.Companion.createMutable(errorHeader), flags, permissionChecker
            )
         }
   }

   internal fun <T> deserializeEntry(entry: Entry<T, *>, string: String, scope: String, flags: Byte = ...): ValidationResult<out T?> {
      run label21@{
         var element: TomlTable
         try {
            element = Toml.Default.parseToTomlTable(string)
         } catch (var8: java.lang.Throwable) {
            return ValidationResult.Companion
               .error(null, ValidationResult.Errors.INSTANCE.FILE_STRUCTURE, "Toml $string isn't properly formatted to be deserialized", var8)
            }

         val var10000: TomlElement = element.get("entry") as TomlElement
         return if (var10000 == null)
            ValidationResult.Companion.error$default(
               ValidationResult.Companion,
               null,
               ValidationResult.Errors.INSTANCE.DESERIALIZATION,
               "Toml $string doesn't contain needed 'entry' key",
               null,
               8,
               null
            )
            else
            entry.deserializeEntry(var10000, scope, flags)
         }
   }

   internal fun applyFileUpdate(liveConfig: Config, writeConfig: Config, errorHeader: String): ValidationResult<Boolean> {
      val errorBuilder: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable(errorHeader)
      var var10000: java.lang.String = liveConfig.getId().toLanguageKey()
      if (var10000 == null) {
         var10000 = ""
      }

      val id: java.lang.String = var10000

      try {
         this.biWalk$fzzy_config(
            liveConfig,
            writeConfig,
            id,
            (byte)0,
            { liveC: Any, var3: Any, var4: java.lang.String, var5: java.lang.String, var6: Any, writeV: Any, liveProp: KMutableProperty, var9: KMutableProperty, var10: java.util.List, var11: java.util.List ->
               try {
                  liveProp.getSetter().call(arrayOf(liveC, writeV))
               } catch (var14: Exception) {
                  `$errorBuilder`.addError(ValidationResult.Errors.INSTANCE.DESERIALIZATION, "Exception applying file update to config $`$id`", var14)
               }
            }
         )
      } catch (var7: Exception) {
         errorBuilder.addError(ValidationResult.Errors.INSTANCE.DESERIALIZATION, "Exception trying to apply file update to config $var10000", var7)
      }

      return ValidationResult.Companion.ofMutable(true, errorBuilder)
   }

   private fun Mutable.addRestart(recordRestarts: Boolean, action: Action, message: String) {
      if (recordRestarts) {
         `$this$addRestart`.addError(ValidationResult.Errors.INSTANCE.RESTART, { b: ValidationResult.ErrorEntry.Builder ->
            b.content(`$action`).message(`$message`)
         })
      } else {
         `$this$addRestart`.addError(ValidationResult.Errors.INSTANCE.RESTART, { b: ValidationResult.ErrorEntry.Builder ->
            b.content(`$action`)
         })
      }
   }

   private fun flattenToml(prefix: String, table: TomlTable): TomlTable {
      val toml: TomlTableBuilder = TomlTableBuilder(0, 1, null)

      for (var5 in (table as java.util.Map).entrySet()) {
         val key: java.lang.String = var5.getKey() as java.lang.String
         val element: TomlElement = var5.getValue() as TomlElement
         if (element is TomlTable) {
            for (var10 in (this.flattenToml(prefix, element as TomlTable) as java.util.Map).entrySet()) {
               TomlTableBuilder.element$default(toml, "$key.${var10.getKey() as java.lang.String}", var10.getValue() as TomlElement, null, 4, null)
            }
         }

         TomlTableBuilder.element$default(toml, "$prefix.$key", element, null, 4, null)
      }

      return toml.build()
   }

   internal fun <T : Any> generatePermissionsReport(player: ServerPlayer, config: T, flags: Byte = ...): MutableMap<String, Boolean> {
      var map: java.util.Map
      var var6: java.lang.String
      run label25@{
         map = HashMap()
         val var10002: Config = config as? Config
         if ((config as? Config) != null) {
            val var5: Identifier = var10002.getId()
            if (var5 != null) {
               var6 = var5.toLanguageKey()
               if (var6 != null) {
                  return@label25
               }
            }
         }

         var6 = ""
      }

      this.walk$fzzy_config(
         config,
         var6,
         flags,
         { var2: Any, var3: java.lang.String, key: java.lang.String, var5: Any, var6: KMutableProperty, annotations: java.util.List, var8: java.util.List, var9: ConfigApiImpl.WalkCallback ->
            val it: java.util.Iterator = annotations.iterator()

            var var10000: Any
            while (true) {
               if (it.hasNext()) {
                  val var13: Any = it.next()
                  if ((var13 as Annotation) !is WithCustomPerms) {
                     continue
                  }

                  var10000 = var13
                  break
               }

               var10000 = null
               break
            }

            var10000 = var10000 as Annotation
            if (var10000 as Annotation != null) {
               for (group in (var10000 as WithCustomPerms).perms) {
                  if (PlatformUtils.INSTANCE.hasPermission(`$player` as Player, group)) {
                     `$map`.put(key, true)
                     break
                  }
               }

               if ((var10000 as WithCustomPerms).fallback >= 0 && INSTANCE.getPlayerPermissionLevel(`$player`) >= (var10000 as WithCustomPerms).fallback) {
                  `$map`.put(key, true)
               }

               `$map`.putIfAbsent(key, false)
            }
         }
      )
      return map
   }

   internal fun validatePermissions(player: ServerPlayer, id: String, config: Config, configString: String, clientPermissions: Int): ValidationResult<
         List<String>
      > {
      var list: TomlTable
      try {
         list = Toml.Default.parseToTomlTable(configString)
      } catch (var11: java.lang.Throwable) {
         return ValidationResult.Companion.error$default(
            ValidationResult.Companion,
            CollectionsKt.emptyList(),
            ValidationResult.Errors.INSTANCE.ACCESS_VIOLATION,
            "Update for $id is corrupted or improperly formatted for parsing",
            null,
            8,
            null
         )
      }

      val toml: TomlTable = list
      val var12: java.util.List = ArrayList()
      val playerPermLevel: Int = this.getPlayerPermissionLevel(player)
      if (playerPermLevel != clientPermissions) {
         return ValidationResult.Companion.error$default(
            ValidationResult.Companion,
            CollectionsKt.emptyList(),
            ValidationResult.Errors.INSTANCE.ACCESS_VIOLATION,
            "Client permission level does not match server permission level!",
            null,
            8,
            null
         )
      } else {
         try {
            this.walk$fzzy_config(
               config,
               id,
               (byte)0,
               { var5: Any, var6: java.lang.String, str: java.lang.String, var8: Any, var9: KMutableProperty, annotations: java.util.List, var11: java.util.List, var12: ConfigApiImpl.WalkCallback ->
                  if (`$toml`.containsKey(str) && !INSTANCE.hasNeededPermLevel(`$player`, `$playerPermLevel`, `$config`, annotations)) {
                     `$list`.add(str)
                  }
               }
            )
         } catch (var10: java.lang.Throwable) {
            FC.INSTANCE.LOGGER.error("Critical exception encountered while validating update permissions. Defaulting to rejection of the update", var10)
            return ValidationResult.Companion
               .error(
                  CollectionsKt.emptyList(),
                  ValidationResult.Errors.INSTANCE.ACCESS_VIOLATION,
                  "Exception while validating permissions; defaulting to update rejection to be safe",
                  var10
               )
            }

         return ValidationResult.Companion
            .predicated(var12, var12.isEmpty(), ValidationResult.Errors.INSTANCE.ACCESS_VIOLATION, { b: ValidationResult.ErrorEntry.Builder ->
               b.content("Config updated without proper permissions!")
            })
         }
   }

   internal fun isConfigAdmin(player: ServerPlayer, config: Config): Boolean {
      val perm: java.util.Iterator = (config.getClass()::class).getAnnotations().iterator()

      var var10000: WithCustomPerms
      while (true) {
         if (perm.hasNext()) {
            val `element$iv`: Any = perm.next()
            if ((`element$iv` as Annotation) !is AdminAccess) {
               continue
            }

            var10000 = (WithCustomPerms)`element$iv`
            break
         }

         var10000 = null
         break
      }

      var10000 = if (var10000 as Annotation != null) var10000 as WithCustomPerms else null
      if ((if (var10000 as Annotation != null) var10000 as WithCustomPerms else null) == null) {
         return player.permissions().hasPermission(Permissions.COMMANDS_ADMIN)
      } else {
         for (var15 in var10000.perms) {
            if (PlatformUtils.INSTANCE.hasPermission(player as Player, var15)) {
               return true
            }
         }

         return if (var10000.fallback >= 0)
            this.getPlayerPermissionLevel(player) >= var10000.fallback
            else
            player.permissions().hasPermission(Permissions.COMMANDS_ADMIN)
         }
   }

   private fun getPlayerPermissionLevel(player: ServerPlayer): Int {
      val var10000: MinecraftServer = player.level().getServer()
      return var10000.getProfilePermissions(player.nameAndId()).level().id()
   }

   private fun makeDir(dir: File): Pair<File, Boolean> {
      if (!dir.exists() && !dir.mkdirs()) {
         FC.INSTANCE.LOGGER.error("Could not create directory $dir")
         return Pair(dir, false)
      } else {
         return Pair(dir, true)
      }
   }

   internal fun makeDir(folder: String, subfolder: String): Pair<File, Boolean> {
      val dir: File = if (!(subfolder == ""))
         File(File(PlatformUtils.INSTANCE.configDir(), folder), subfolder)
         else
         (if (!(folder == "")) File(PlatformUtils.INSTANCE.configDir(), folder) else PlatformUtils.INSTANCE.configDir())
         if (!dir.exists() && !dir.mkdirs()) {
         FC.INSTANCE.LOGGER.error("Could not create directory ./$folder/$subfolder")
         return Pair(dir, false)
      } else {
         return Pair(dir, true)
      }
   }

   private fun writeFile(readConfig: Any, files: me.fzzyhmstrs.fzzy_config.impl.ConfigApiImpl.FileResult, name: String, error: String) {
      CompletableFuture.runAsync(
         { 
            val newFormatConfig: ValidationResult = serializeConfig$fzzy_config$default(
               INSTANCE, `$readConfig`, ValidationResult.Companion.createMutable(`$error`), (byte)0, `$files`.fOutType, 4, null
            )
            if (newFormatConfig.isError()) {
               ValidationResult.log$default(newFormatConfig, null, 1, null)
            }

            INSTANCE.writeFile(`$files`.fOut, newFormatConfig.get() as java.lang.String, `$name`, "moving config to new file format", `$files`.fIn)
         },
         ThreadingUtils.INSTANCE.EXECUTOR
      )
   }

   @Synchronized
   private fun writeFile(file: File, contents: String, name: String, phase: String, oldFile: File? = null) {
      if (file.exists()) {
         ThreadingUtils.INSTANCE.update(file)
         FilesKt.writeText$default(file, contents, null, 2, null)
         if (!(oldFile == file)) {
            if (oldFile != null) {
               oldFile.delete()
            }
         }
      } else if (file.createNewFile()) {
         ThreadingUtils.INSTANCE.update(file)
         FilesKt.writeText$default(file, contents, null, 2, null)
         if (!(oldFile == file)) {
            if (oldFile != null) {
               oldFile.delete()
            }
         }
      } else {
         FC.INSTANCE.LOGGER.error("Couldn't write config $name to file $file while: $phase")
      }
   }

   private fun findFiles(dir: File, name: String, outputType: FileType): me.fzzyhmstrs.fzzy_config.impl.ConfigApiImpl.FileResult {
      var fIn: File = File(dir, FcText.INSTANCE.concat(name, outputType.suffix()))
      var fInType: FileType = outputType
      val var18: File
      if (fIn.exists()) {
         var18 = fIn
      } else {
         val it: java.lang.Iterable = FileType.getEntries() as java.lang.Iterable
         val var12: java.util.Collection = ArrayList()

         for (var15 in it) {
            if (var15 as FileType != outputType) {
               var12.add(var15)
            }
         }

         var var29: Pair
         run label76@{
            for (var20 in var12 as java.util.List) {
               val var23: File = File(dir, FcText.INSTANCE.concat(name, var20.suffix()))
               val fx: File = if (var23.exists()) var23 else null
               var29 = if (fx != null) Pair(fx, var20) else null
               if (var29 != null) {
                  var29 = var29
                  return@label76
               }
            }

            var29 = null
         }

         run label79@{
            if (var29 != null) {
               var30 = var29.getFirst() as File
               if (var30 != null) {
                  return@label79
               }
            }

            var30 = fIn
         }

         run label82@{
            fIn = var30
            if (var29 != null) {
               var31 = var29.getSecond() as FileType
               if (var31 != null) {
                  return@label82
               }
            }

            var31 = outputType
         }

         fInType = var31
         var18 = File(dir, FcText.INSTANCE.concat(name, outputType.suffix()))
      }

      return ConfigApiImpl.FileResult(fIn, fInType, var18, outputType)
   }

   @Deprecated(message = "remove by 0.8.0, just log error for un-parseable elements in the future")
   private fun encodeToTomlElement(a: Any, clazz: KType): TomlElement? {
      var strategy: TomlElement
      try {
         strategy = Toml.Default.encodeToTomlElement(SerializersKt.serializer(Toml.Default.getSerializersModule(), clazz) as SerializationStrategy, a)
      } catch (var5: java.lang.Throwable) {
         strategy = null
      }

      return strategy
   }

   @Deprecated(message = "remove by 0.8.0, just log error for un-parseable elements in the future")
   private fun decodeFromTomlElement(element: TomlElement, clazz: KType): Any? {
      var strategy: Any
      try {
         val var5: KSerializer = SerializersKt.serializer(Toml.Default.getSerializersModule(), clazz)
         val var10000: KSerializer = if (var5 is KSerializer) var5 else null
         if ((if (var5 is KSerializer) var5 else null) == null) {
            return null
         }

         strategy = Toml.Default.decodeFromTomlElement(var10000 as DeserializationStrategy, element)
      } catch (var6: java.lang.Throwable) {
         strategy = null
      }

      return strategy
   }

   private fun isIgnoreVisibility(annotations: List<kotlin.Annotation>): Boolean {
      val `$this$any$iv`: java.lang.Iterable = annotations
      var var10000: Boolean
      if (annotations is java.util.Collection && (annotations as java.util.Collection).isEmpty()) {
         var10000 = false
      } else {
         val var4: java.util.Iterator = `$this$any$iv`.iterator()

         while (true) {
            if (!var4.hasNext()) {
               var10000 = false
               break
            }

            if (var4.next() as Annotation is IgnoreVisibility) {
               var10000 = true
               break
            }
         }
      }

      return var10000
   }

   private fun isIgnoreVisibility(clazz: KClass<*>): Boolean {
      val `$this$any$iv`: java.lang.Iterable = clazz.getAnnotations()
      var var10000: Boolean
      if (`$this$any$iv` is java.util.Collection && (`$this$any$iv` as java.util.Collection).isEmpty()) {
         var10000 = false
      } else {
         val var4: java.util.Iterator = `$this$any$iv`.iterator()

         while (true) {
            if (!var4.hasNext()) {
               var10000 = false
               break
            }

            if (var4.next() as Annotation is IgnoreVisibility) {
               var10000 = true
               break
            }
         }
      }

      return var10000
   }

   private fun trySetAccessible(prop: KMutableProperty<*>): Boolean {
      if (KCallablesJvm.isAccessible(prop as KCallable)) {
         return true
      } else {
         val var10000: Field = ReflectJvmMapping.getJavaField(prop as KProperty)
         if (var10000 == null || var10000.trySetAccessible()) {
            val var3: Method = ReflectJvmMapping.getJavaGetter(prop as KProperty)
            if (var3 == null || var3.trySetAccessible()) {
               val var4: Method = ReflectJvmMapping.getJavaSetter(prop)
               if (var4 == null || var4.trySetAccessible()) {
                  return true
               }
            }
         }

         return false
      }
   }

   private fun isNonSync(property: KProperty<*>): Boolean {
      return this.isNonSync$fzzy_config(property.getAnnotations())
   }

   internal fun isNonSync(annotations: List<kotlin.Annotation>): Boolean {
      val `$this$any$iv`: java.lang.Iterable = annotations
      var var10000: Boolean
      if (annotations is java.util.Collection && (annotations as java.util.Collection).isEmpty()) {
         var10000 = false
      } else {
         val var4: java.util.Iterator = `$this$any$iv`.iterator()

         while (true) {
            if (!var4.hasNext()) {
               var10000 = false
               break
            }

            if (var4.next() as Annotation is NonSync) {
               var10000 = true
               break
            }
         }
      }

      return var10000
   }

   internal fun isRootConfig(clazz: KClass<*>): Boolean {
      val `$this$any$iv`: java.lang.Iterable = clazz.getAnnotations()
      var var10000: Boolean
      if (`$this$any$iv` is java.util.Collection && (`$this$any$iv` as java.util.Collection).isEmpty()) {
         var10000 = false
      } else {
         val var4: java.util.Iterator = `$this$any$iv`.iterator()

         while (true) {
            if (!var4.hasNext()) {
               var10000 = false
               break
            }

            if (var4.next() as Annotation is RootConfig) {
               var10000 = true
               break
            }
         }
      }

      return var10000
   }

   private fun isDeprecated(property: KProperty<*>): Boolean {
      return this.isDeprecated$fzzy_config(property.getAnnotations())
   }

   internal fun isDeprecated(annotations: List<kotlin.Annotation>): Boolean {
      val `$this$any$iv`: java.lang.Iterable = annotations
      var var10000: Boolean
      if (annotations is java.util.Collection && (annotations as java.util.Collection).isEmpty()) {
         var10000 = false
      } else {
         val var4: java.util.Iterator = `$this$any$iv`.iterator()

         while (true) {
            if (!var4.hasNext()) {
               var10000 = false
               break
            }

            if (var4.next() as Annotation is ConfigDeprecated) {
               var10000 = true
               break
            }
         }
      }

      return var10000
   }

   internal fun getAction(annotations: List<kotlin.Annotation>): Action? {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.IllegalStateException: Anonymous class does not have Class Kotlin metadata
      //   at org.vineflower.kotlin.KotlinWriter.writeClassDefinition(KotlinWriter.java:742)
      //   at org.vineflower.kotlin.KotlinWriter.writeClass(KotlinWriter.java:309)
      //   at org.vineflower.kotlin.expr.KNewExprent.toJava(KNewExprent.java:178)
      //   at org.vineflower.kotlin.expr.KFunctionExprent.toJava(KFunctionExprent.java:196)
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.FunctionExprent.wrapOperandString(FunctionExprent.java:770)
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.FunctionExprent.wrapOperandString(FunctionExprent.java:736)
      //
      // Bytecode:
      // 00: aload 1
      // 01: ldc_w "annotations"
      // 04: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullParameter (Ljava/lang/Object;Ljava/lang/String;)V
      // 07: aload 1
      // 08: checkcast java/lang/Iterable
      // 0b: astore 4
      // 0d: bipush 0
      // 0e: istore 5
      // 10: aload 4
      // 12: invokeinterface java/lang/Iterable.iterator ()Ljava/util/Iterator; 1
      // 17: astore 6
      // 19: aload 6
      // 1b: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 20: ifeq 43
      // 23: aload 6
      // 25: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 2a: astore 7
      // 2c: aload 7
      // 2e: checkcast java/lang/annotation/Annotation
      // 31: astore 8
      // 33: bipush 0
      // 34: istore 9
      // 36: aload 8
      // 38: instanceof me/fzzyhmstrs/fzzy_config/annotations/RequiresAction
      // 3b: ifeq 19
      // 3e: aload 7
      // 40: goto 44
      // 43: aconst_null
      // 44: astore 3
      // 45: aload 3
      // 46: instanceof me/fzzyhmstrs/fzzy_config/annotations/RequiresAction
      // 49: ifeq 53
      // 4c: aload 3
      // 4d: checkcast me/fzzyhmstrs/fzzy_config/annotations/RequiresAction
      // 50: goto 54
      // 53: aconst_null
      // 54: dup
      // 55: ifnonnull b6
      // 58: pop
      // 59: aload 1
      // 5a: checkcast java/lang/Iterable
      // 5d: astore 4
      // 5f: bipush 0
      // 60: istore 5
      // 62: aload 4
      // 64: invokeinterface java/lang/Iterable.iterator ()Ljava/util/Iterator; 1
      // 69: astore 6
      // 6b: aload 6
      // 6d: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 72: ifeq 95
      // 75: aload 6
      // 77: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 7c: astore 7
      // 7e: aload 7
      // 80: checkcast java/lang/annotation/Annotation
      // 83: astore 8
      // 85: bipush 0
      // 86: istore 9
      // 88: aload 8
      // 8a: instanceof me/fzzyhmstrs/fzzy_config/annotations/RequiresRestart
      // 8d: ifeq 6b
      // 90: aload 7
      // 92: goto 96
      // 95: aconst_null
      // 96: checkcast java/lang/annotation/Annotation
      // 99: astore 3
      // 9a: aload 3
      // 9b: ifnull b5
      // 9e: aload 3
      // 9f: astore 5
      // a1: bipush 0
      // a2: istore 6
      // a4: new me/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl$annotationImpl$me_fzzyhmstrs_fzzy_config_annotations_RequiresAction$0
      // a7: dup
      // a8: getstatic me/fzzyhmstrs/fzzy_config/annotations/Action.RESTART Lme/fzzyhmstrs/fzzy_config/annotations/Action;
      // ab: invokespecial me/fzzyhmstrs/fzzy_config/impl/ConfigApiImpl$annotationImpl$me_fzzyhmstrs_fzzy_config_annotations_RequiresAction$0.<init> (Lme/fzzyhmstrs/fzzy_config/annotations/Action;)V
      // ae: checkcast me/fzzyhmstrs/fzzy_config/annotations/RequiresAction
      // b1: nop
      // b2: goto b6
      // b5: aconst_null
      // b6: astore 2
      // b7: aload 2
      // b8: ifnull c4
      // bb: aload 2
      // bc: invokeinterface me/fzzyhmstrs/fzzy_config/annotations/RequiresAction.action ()Lme/fzzyhmstrs/fzzy_config/annotations/Action; 1
      // c1: goto c5
      // c4: aconst_null
      // c5: areturn
   }

   private fun requiredAction(checkActions: Boolean, setting: KCallable<*>, classAction: Action?): Action? {
      if (!checkActions) {
         return null
      } else {
         val settingAction: Action = this.getAction$fzzy_config(setting.getAnnotations())
         if (settingAction == null && classAction == null) {
            return null
         } else if (settingAction == null) {
            return classAction
         } else if (classAction == null) {
            return settingAction
         } else {
            return if (settingAction.isPriority$fzzy_config(classAction)) settingAction else classAction
         }
      }
   }

   internal fun requiredAction(settingAnnotations: List<kotlin.Annotation>, classAction: Action?): Action? {
      val settingAction: Action = this.getAction$fzzy_config(settingAnnotations)
      if (settingAction == null && classAction == null) {
         return null
      } else if (settingAction == null) {
         return classAction
      } else if (classAction == null) {
         return settingAction
      } else {
         return if (settingAction.isPriority$fzzy_config(classAction)) settingAction else classAction
      }
   }

   internal fun getActions(thing: Any, flags: Byte): Set<Action> {
      val classAction: Action = this.getAction$fzzy_config((thing.getClass()::class).getAnnotations())
      val propActions: SortedSet = SetsKt.sortedSetOf(arrayOfNulls(0))
      this.walk$fzzy_config(
         thing,
         "",
         flags,
         { var2: Any, var3: java.lang.String, var4: java.lang.String, v: Any, var6: KMutableProperty, annotations: java.util.List, var8: java.util.List, var9: ConfigApiImpl.WalkCallback ->
            val action: Action = INSTANCE.requiredAction$fzzy_config(annotations, `$classAction`)
            if (action != null) {
               `$propActions`.add(action)
            }

            if (v is EntryParent) {
               `$propActions`.addAll((v as EntryParent).actions())
            }
         }
      )
      return propActions
   }

   internal fun requiredAction(settingAnnotations: List<kotlin.Annotation>, classAnnotations: List<kotlin.Annotation>): Action? {
      val settingAction: Action = this.getAction$fzzy_config(settingAnnotations)
      val classAction: Action = this.getAction$fzzy_config(classAnnotations)
      if (settingAction == null && classAction == null) {
         return null
      } else if (settingAction == null) {
         return classAction
      } else if (classAction == null) {
         return settingAction
      } else {
         return if (settingAction.isPriority$fzzy_config(classAction)) settingAction else classAction
      }
   }

   internal fun tomlAnnotations(property: KAnnotatedElement): List<kotlin.Annotation> {
      var `$this$filter$iv`: java.lang.Iterable = property.getAnnotations()
      var var10000: Boolean
      if (`$this$filter$iv` is java.util.Collection && (`$this$filter$iv` as java.util.Collection).isEmpty()) {
         var10000 = true
      } else {
         val `$this$filterTo$iv$iv`: java.util.Iterator = `$this$filter$iv`.iterator()

         while (true) {
            if (!`$this$filterTo$iv$iv`.hasNext()) {
               var10000 = true
               break
            }

            val `$i$f$filterTo`: Annotation = `$this$filterTo$iv$iv`.next() as Annotation
            if (`$i$f$filterTo` is Comment || `$i$f$filterTo` is TomlComment) {
               var10000 = false
               break
            }
         }
      }

      val noComment: Boolean = var10000
      `$this$filter$iv` = property.getAnnotations()
      var var19: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$filter$iv`, 10))

      for (`element$iv$iv` in `$this$filter$iv`) {
         var19.add(INSTANCE.mapJvmAnnotations(`element$iv$iv` as Annotation, noComment))
      }

      val var18: java.lang.Iterable = var19 as java.util.List
      var19 = ArrayList()

      for (var25 in var18) {
         if (var25 as Annotation is TomlComment
            || var25 as Annotation is TomlInline
            || var25 as Annotation is TomlBlockArray
            || var25 as Annotation is TomlMultilineString
            || var25 as Annotation is TomlLiteralString
            || var25 as Annotation is TomlInteger) {
            var19.add(var25)
         }
      }

      return var19 as MutableList<Annotation>
   }

   private fun <T : Any> tomlHeaderAnnotations(field: KClass<T>): List<TomlHeaderComment> {
      val `$this$mapNotNullTo$iv$iv`: java.lang.Iterable = field.getAnnotations()
      val `destination$iv$iv`: java.util.Collection = ArrayList()

      for (`element$iv$iv$iv` in `$this$mapNotNullTo$iv$iv`) {
         val it: Annotation = `element$iv$iv$iv` as Annotation
         val var10000: Any = `element$iv$iv$iv` as Annotation as? TomlHeaderComment
         if ((it as? TomlHeaderComment) != null) {
            `destination$iv$iv`.add(var10000)
         }
      }

      return `destination$iv$iv` as MutableList<TomlHeaderComment>
   }

   private fun getVersion(clazz: KClass<*>): Int {
      var var10000: Any = JvmClassMappingKt.getJavaClass(clazz).getAnnotations()
      val `$this$firstOrNull$iv`: Array<Any> = var10000 as Array<Any>
      var var6: Int = 0
      val var7: Int = `$this$firstOrNull$iv`.length

      while (true) {
         if (var6 >= var7) {
            var10000 = null
            break
         }

         val `element$iv`: Any = `$this$firstOrNull$iv`[var6]
         if (`$this$firstOrNull$iv`[var6] as Annotation is Version) {
            var10000 = `element$iv`
            break
         }

         var6++
      }

      return if ((var10000 as? Version) != null) (var10000 as? Version).version else 0
   }

   private fun getCompat(clazz: KClass<*>): Pair<File?, FileType> {
      val var8: java.util.Iterator = (clazz as KAnnotatedElement).getAnnotations().iterator()

      var var10000: ConvertFrom
      while (true) {
         if (var8.hasNext()) {
            val `element$iv$iv`: Any = var8.next()
            if ((`element$iv$iv` as Annotation) !is ConvertFrom) {
               continue
            }

            var10000 = (ConvertFrom)`element$iv$iv`
            break
         }

         var10000 = null
         break
      }

      var10000 = var10000 as ConvertFrom
      if (var10000 as ConvertFrom == null) {
         return Pair(null, FileType.TOML)
      } else {
         val dir: Pair = this.makeDir$fzzy_config(var10000.folder, var10000.subfolder)
         label39@
         if (!dir.getSecond() as java.lang.Boolean) {
            return Pair(null, FileType.TOML)
         } else {
            val var14: FileType = this.fileType(var10000.fileName)
            return if (var14 == null) Pair(null, FileType.TOML) else Pair(File(dir.getFirst() as File, var10000.fileName), var14)
         }
      }
   }

   private fun fileType(fileName: String): FileType? {
      val var4: java.util.Iterator = (FileType.getEntries() as java.lang.Iterable).iterator()

      var var10000: Any
      while (true) {
         if (var4.hasNext()) {
            val `element$iv`: Any = var4.next()
            if (!StringsKt.endsWith$default(fileName, (`element$iv` as FileType).suffix(), false, 2, null)) {
               continue
            }

            var10000 = `element$iv`
            break
         }

         var10000 = null
         break
      }

      return var10000 as FileType
   }

   private fun validateNumber(thing: Any?, property: KProperty<*>): Any? {
      if (thing !is java.lang.Number) {
         return thing
      } else {
         val var3: java.lang.Number = thing as java.lang.Number
         if (thing as java.lang.Number is Int) {
            run label181@{
               val var42: java.util.Iterator = (property as KAnnotatedElement).getAnnotations().iterator()

               var var67: Any
               while (true) {
                  if (var42.hasNext()) {
                     val var47: Any = var42.next()
                     if ((var47 as Annotation) !is ValidatedInt.Restrict) {
                        continue
                     }

                     var67 = var47
                     break
                  }

                  var67 = null
                  break
               }

               return if (((var67 as ValidatedInt.Restrict) as Annotation) as ValidatedInt.Restrict == null)
                  thing
                  else
                  Mth.clamp(
                     (thing as java.lang.Number).intValue(),
                     (((var67 as ValidatedInt.Restrict) as Annotation) as ValidatedInt.Restrict).min,
                     (((var67 as ValidatedInt.Restrict) as Annotation) as ValidatedInt.Restrict).max
                  )
               }
         } else if (var3 is java.lang.Byte) {
            run label187@{
               val var41: java.util.Iterator = (property as KAnnotatedElement).getAnnotations().iterator()

               var var65: Any
               while (true) {
                  if (var41.hasNext()) {
                     val var46: Any = var41.next()
                     if ((var46 as Annotation) !is ValidatedByte.Restrict) {
                        continue
                     }

                     var65 = var46
                     break
                  }

                  var65 = null
                  break
               }

               return if (((var65 as ValidatedByte.Restrict) as Annotation) as ValidatedByte.Restrict == null)
                  thing
                  else
                  if ((thing as java.lang.Number).byteValue() < (((var65 as ValidatedByte.Restrict) as Annotation) as ValidatedByte.Restrict).min)
                     (((var65 as ValidatedByte.Restrict) as Annotation) as ValidatedByte.Restrict).min
                     else
                     (
                        if ((thing as java.lang.Number).byteValue() > (((var65 as ValidatedByte.Restrict) as Annotation) as ValidatedByte.Restrict).max)
                           (((var65 as ValidatedByte.Restrict) as Annotation) as ValidatedByte.Restrict).max
                           else
                           (thing as java.lang.Number).byteValue()
                     )
                  }
         } else if (var3 is java.lang.Short) {
            run label193@{
               val var40: java.util.Iterator = (property as KAnnotatedElement).getAnnotations().iterator()

               var var63: Any
               while (true) {
                  if (var40.hasNext()) {
                     val var45: Any = var40.next()
                     if ((var45 as Annotation) !is ValidatedShort.Restrict) {
                        continue
                     }

                     var63 = var45
                     break
                  }

                  var63 = null
                  break
               }

               return if (((var63 as ValidatedShort.Restrict) as Annotation) as ValidatedShort.Restrict == null)
                  thing
                  else
                  if ((thing as java.lang.Number).shortValue() < (((var63 as ValidatedShort.Restrict) as Annotation) as ValidatedShort.Restrict).min)
                     (((var63 as ValidatedShort.Restrict) as Annotation) as ValidatedShort.Restrict).min
                     else
                     (
                        if ((thing as java.lang.Number).shortValue() > (((var63 as ValidatedShort.Restrict) as Annotation) as ValidatedShort.Restrict).max)
                           (((var63 as ValidatedShort.Restrict) as Annotation) as ValidatedShort.Restrict).max
                           else
                           (thing as java.lang.Number).shortValue()
                     )
                  }
         } else if (var3 is java.lang.Long) {
            run label199@{
               val var39: java.util.Iterator = (property as KAnnotatedElement).getAnnotations().iterator()

               var var61: Any
               while (true) {
                  if (var39.hasNext()) {
                     val var44: Any = var39.next()
                     if ((var44 as Annotation) !is ValidatedLong.Restrict) {
                        continue
                     }

                     var61 = var44
                     break
                  }

                  var61 = null
                  break
               }

               return if (((var61 as ValidatedLong.Restrict) as Annotation) as ValidatedLong.Restrict == null)
                  thing
                  else
                  Mth.clamp(
                     (thing as java.lang.Number).longValue(),
                     (((var61 as ValidatedLong.Restrict) as Annotation) as ValidatedLong.Restrict).min,
                     (((var61 as ValidatedLong.Restrict) as Annotation) as ValidatedLong.Restrict).max
                  )
               }
         } else if (var3 is java.lang.Double) {
            run label205@{
               val var38: java.util.Iterator = (property as KAnnotatedElement).getAnnotations().iterator()

               var var59: Any
               while (true) {
                  if (var38.hasNext()) {
                     val var43: Any = var38.next()
                     if ((var43 as Annotation) !is ValidatedDouble.Restrict) {
                        continue
                     }

                     var59 = var43
                     break
                  }

                  var59 = null
                  break
               }

               return if (((var59 as ValidatedDouble.Restrict) as Annotation) as ValidatedDouble.Restrict == null)
                  thing
                  else
                  Mth.clamp(
                     (thing as java.lang.Number).doubleValue(),
                     (((var59 as ValidatedDouble.Restrict) as Annotation) as ValidatedDouble.Restrict).min,
                     (((var59 as ValidatedDouble.Restrict) as Annotation) as ValidatedDouble.Restrict).max
                  )
               }
         } else if (var3 !is java.lang.Float) {
            return thing
         } else {
            run label211@{
               val var9: java.util.Iterator = (property as KAnnotatedElement).getAnnotations().iterator()

               var var10000: Any
               while (true) {
                  if (var9.hasNext()) {
                     val `element$iv$iv`: Any = var9.next()
                     if ((`element$iv$iv` as Annotation) !is ValidatedFloat.Restrict) {
                        continue
                     }

                     var10000 = `element$iv$iv`
                     break
                  }

                  var10000 = null
                  break
               }

               return if (((var10000 as ValidatedFloat.Restrict) as Annotation) as ValidatedFloat.Restrict == null)
                  thing
                  else
                  Mth.clamp(
                     (thing as java.lang.Number).floatValue(),
                     (((var10000 as ValidatedFloat.Restrict) as Annotation) as ValidatedFloat.Restrict).min,
                     (((var10000 as ValidatedFloat.Restrict) as Annotation) as ValidatedFloat.Restrict).max
                  )
               }
         }
      }
   }

   private fun hasNeededPermLevel(player: ServerPlayer, playerPermLevel: Int, config: Config, annotations: List<kotlin.Annotation>): Boolean {
      if (this.isNonSync$fzzy_config(annotations)) {
         return true
      } else {
         val configAnnotations: java.util.List = (config.getClass()::class).getAnnotations()

         for (annotation in configAnnotations) {
            if (annotation is ClientModifiable) {
               return true
            }
         }

         for (var15 in annotations) {
            if (var15 is ClientModifiable) {
               return true
            }
         }

         for (var16 in annotations) {
            if (var16 is WithCustomPerms) {
               for (perm in (var16 as WithCustomPerms).perms) {
                  if (PlatformUtils.INSTANCE.hasPermission(player as Player, perm)) {
                     return true
                  }
               }

               if ((var16 as WithCustomPerms).fallback >= 0) {
                  return playerPermLevel >= (var16 as WithCustomPerms).fallback
               }
            }

            if (var16 is WithPerms) {
               return playerPermLevel >= (var16 as WithPerms).opLevel
            }
         }

         for (var17 in configAnnotations) {
            if (var17 is WithCustomPerms) {
               for (var21 in (var17 as WithCustomPerms).perms) {
                  if (PlatformUtils.INSTANCE.hasPermission(player as Player, var21)) {
                     return true
                  }
               }

               if ((var17 as WithCustomPerms).fallback >= 0) {
                  return playerPermLevel >= (var17 as WithCustomPerms).fallback
               }
            }

            if (var17 is WithPerms) {
               return playerPermLevel >= (var17 as WithPerms).opLevel
            }
         }

         return playerPermLevel >= config.defaultPermLevel()
      }
   }

   private fun ignoreNonSync(flags: Byte): Boolean {
      return (byte)(flags and 1) == 1
   }

   private fun checkActions(flags: Byte): Boolean {
      return (byte)(flags and 2) == 2
   }

   private fun ignoreVisibility(flags: Byte): Boolean {
      return (byte)(flags and 4) == 4
   }

   private fun recordRestarts(flags: Byte): Boolean {
      return (byte)(flags and 8) == 8
   }

   private fun flatWalk(flags: Byte): Boolean {
      return (byte)(flags and 16) == 16
   }

   private fun criticalOnly(flags: Byte): Boolean {
      return (byte)(flags and 32) == 32
   }

   private fun updateToml(flags: Byte): Boolean {
      return (byte)(flags and 64) == 64
   }

   internal fun printChangeHistory(history: List<String>, id: String, player: Player? = ...) {
      FC.INSTANCE.LOGGER.info("$$$$$$$$$$$$$$$$$$$$$$$$$$")
      FC.INSTANCE.LOGGER.info("Completed updates for configs: [$id]")
      if (player != null) {
         FC.INSTANCE.LOGGER.info("Updates made by: ${player.getName().getString()}")
      }

      FC.INSTANCE.LOGGER.info("-------------------------")

      for (str in history) {
         FC.INSTANCE.LOGGER.info("  $str")
      }

      FC.INSTANCE.LOGGER.info("$$$$$$$$$$$$$$$$$$$$$$$$$$")
   }

   internal fun <W : Any> walk(walkable: W, prefix: String, flags: Byte, walkAction: me.fzzyhmstrs.fzzy_config.impl.ConfigApiImpl.WalkAction) {
      try {
         val e: Boolean = this.isIgnoreVisibility(walkable.getClass()::class) || this.ignoreVisibility(flags)
         val var10000: Array<Field> = walkable.getClass().getDeclaredFields()
         var globalAnnotations: java.lang.Iterable = ArraysKt.withIndex(var10000)
         val property: java.util.Map = LinkedHashMap(
            RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(globalAnnotations, 10)), 16)
         )

         for (newFlags in globalAnnotations) {
            val var37: Pair = TuplesKt.to(((newFlags as IndexedValue).getValue() as Field).getName(), (newFlags as IndexedValue).getIndex())
            property.put(var37.getFirst(), var37.getSecond())
         }

         globalAnnotations = (walkable.getClass()::class).getAnnotations()
         val var22: ConfigApiImpl.WalkCallback = ConfigApiImpl.WalkCallback(walkable)
         val var30: java.lang.Iterable = KClasses.getMemberProperties(JvmClassMappingKt.getKotlinClass(walkable.getClass()))
         val `destination$iv$ivx`: java.util.Collection = ArrayList()

         for (var38 in var30) {
            run label143@{
               val var39: KProperty1 = var38 as KProperty1
               if (var38 as KProperty1 is KMutableProperty) {
                  var var41: Boolean
                  if (e) {
                     var41 = INSTANCE.trySetAccessible(var39 as KMutableProperty<*>)
                  } else {
                     run label138@{
                        if ((var39 as KMutableProperty).getVisibility() === KVisibility.PUBLIC
                           && (INSTANCE.ignoreNonSync(flags) || !INSTANCE.isNonSync(var39 as KProperty<*>))) {
                           val var40: Field = ReflectJvmMapping.getJavaField(var39 as KProperty)
                           if (!Modifier.isTransient(if (var40 != null) var40.getModifiers() else 128)) {
                              var41 = true
                              return@label138
                           }
                        }

                        var41 = false
                     }
                  }

                  if (var41) {
                     var42 = true
                     return@label143
                  }
               }

               var42 = false
            }

            if (var42) {
               `destination$iv$ivx`.add(var38)
            }
         }

         for (var29 in CollectionsKt.sortedWith(`destination$iv$ivx` as java.util.List, ConfigApiImpl$walk$$inlined$sortedBy$1(property))) {
            try {
               val var31: java.lang.String = FcText.INSTANCE.concat(prefix, ".", var29.getName())
               val var33: Any = var29.get(walkable)
               walkAction.act(walkable, prefix, var31, var33, var29 as KMutableProperty<*>, var29.getAnnotations(), globalAnnotations, var22)
               if (var22.isCancelled()) {
                  break
               }

               if (!var22.isContinued() && var33 is Walkable && !this.flatWalk(flags)) {
                  this.walk$fzzy_config(var33, var31, if (!e && !this.isIgnoreVisibility(var33.getClass()::class)) flags else (byte)(flags or 4), walkAction)
               }
            } catch (var19: java.lang.Throwable) {
               FC.INSTANCE.LOGGER.error("Critical exception caught while walking $prefix for property $var29.name")
               FC.INSTANCE.LOGGER.error(" > Bi-Walk Flags: $flags, Ignoring Visibility: $e")
               FC.INSTANCE.LOGGER.error(" > Exception:", var19)
            }
         }
      } catch (var20: java.lang.Throwable) {
         FC.INSTANCE.LOGGER.error("Critical exception encountered while Walking through ${(walkable.getClass()::class).getSimpleName()}", var20)
      }
   }

   internal fun <W : Any> biWalk(walkable: W, walkable2: W, prefix: String, flags: Byte, walkAction: me.fzzyhmstrs.fzzy_config.impl.ConfigApiImpl.BiWalkAction) {
      try {
         val e: Boolean = this.isIgnoreVisibility(walkable.getClass()::class) || this.ignoreVisibility(flags)
         val var10000: Array<Field> = walkable.getClass().getDeclaredFields()
         var globalAnnotations: java.lang.Iterable = ArraysKt.withIndex(var10000)
         val property: java.util.Map = LinkedHashMap(
            RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(globalAnnotations, 10)), 16)
         )

         for (property2 in globalAnnotations) {
            val var48: Pair = TuplesKt.to(((property2 as IndexedValue).getValue() as Field).getName(), (property2 as IndexedValue).getIndex())
            property.put(var48.getFirst(), var48.getSecond())
         }

         globalAnnotations = (walkable.getClass()::class).getAnnotations()
         val var33: java.lang.Iterable = KClasses.getMemberProperties(JvmClassMappingKt.getKotlinClass(walkable.getClass()))
         val `destination$iv$ivx`: java.util.Collection = ArrayList()

         for (var45 in var33) {
            run label147@{
               val var49: KProperty1 = var45 as KProperty1
               if (var45 as KProperty1 is KMutableProperty) {
                  var var55: Boolean
                  if (e) {
                     var55 = INSTANCE.trySetAccessible(var49 as KMutableProperty<*>)
                  } else {
                     run label142@{
                        if ((var49 as KMutableProperty).getVisibility() === KVisibility.PUBLIC
                           && (INSTANCE.ignoreNonSync(flags) || !INSTANCE.isNonSync(var49 as KProperty<*>))) {
                           val var54: Field = ReflectJvmMapping.getJavaField(var49 as KProperty)
                           if (!Modifier.isTransient(if (var54 != null) var54.getModifiers() else 128)) {
                              var55 = true
                              return@label142
                           }
                        }

                        var55 = false
                     }
                  }

                  if (var55) {
                     var56 = true
                     return@label147
                  }
               }

               var56 = false
            }

            if (var56) {
               `destination$iv$ivx`.add(var45)
            }
         }

         val var25: java.util.List = CollectionsKt.sortedWith(`destination$iv$ivx` as java.util.List, ConfigApiImpl$biWalk$$inlined$sortedBy$1(property))
         val var31: java.lang.Iterable = KClasses.getMemberProperties(JvmClassMappingKt.getKotlinClass(walkable2.getClass()))
         val `destination$iv$ivxx`: java.util.Map = LinkedHashMap(
            RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(var31, 10)), 16)
         )

         for (var53 in var31) {
            `destination$iv$ivxx`.put((var53 as KProperty1).getName(), var53)
         }

         val var28: java.util.Map = `destination$iv$ivxx`

         for (var35 in var25) {
            try {
               val var38: java.lang.String = FcText.INSTANCE.concat(prefix, ".", var35.getName())
               val var41: Any = var35.get(walkable)
               val var57: KProperty1 = var28.get(var35.getName()) as KProperty1
               if (var57 == null) {
                  throw IllegalStateException(
                     "BiWalk provided mismatching inputs. Couldn't find property [$var38] in second walkable from properties ${var28.keySet()}"
                  )
               }

               val var47: Any = var57.get(walkable2)
               walkAction.act(
                  walkable,
                  walkable2,
                  prefix,
                  var38,
                  var41,
                  var47,
                  var35 as KMutableProperty<*>,
                  var57 as KMutableProperty<*>,
                  var35.getAnnotations(),
                  globalAnnotations
               )
               if (var41 is Walkable && !this.flatWalk(flags)) {
                  val var51: Byte = if (!e && !this.isIgnoreVisibility(var41.getClass()::class)) flags else (byte)(flags or 4)
                  this.biWalk$fzzy_config(var41, var47 as Walkable, var38, var51, walkAction)
               }
            } catch (var22: java.lang.Throwable) {
               FC.INSTANCE.LOGGER.error("Critical exception caught while bi-walking $prefix for property $var35.name")
               FC.INSTANCE.LOGGER.error(" > Walk Flags: $flags, Ignoring Visibility: $e")
               FC.INSTANCE.LOGGER.error(" > Exception:", var22)
            }
         }
      } catch (var23: java.lang.Throwable) {
         FC.INSTANCE.LOGGER.error("Critical exception encountered while bi-walking through ${(walkable.getClass()::class).getSimpleName()}", var23)
      }
   }

   internal fun <W : Any> drill(walkable: W, target: String, delimiter: Char, flags: Byte, walkAction: me.fzzyhmstrs.fzzy_config.impl.ConfigApiImpl.WalkAction) {
      try {
         val e: Boolean = this.isIgnoreVisibility(walkable.getClass()::class) || this.ignoreVisibility(flags)
         val propTry: java.lang.Iterable = KClasses.getMemberProperties(JvmClassMappingKt.getKotlinClass(walkable.getClass()))
         val ex: java.util.Collection = ArrayList()

         for (property in propTry) {
            val exx: KProperty1 = property as KProperty1
            val var10000: Field = ReflectJvmMapping.getJavaField((property as KProperty1) as KProperty)
            if (!Modifier.isTransient(if (var10000 != null) var10000.getModifiers() else 128)
               && exx is KMutableProperty
               && (INSTANCE.ignoreNonSync(flags) || !INSTANCE.isNonSync(exx as KProperty<*>))
               && (if (e) INSTANCE.trySetAccessible(exx as KMutableProperty<*>) else (exx as KMutableProperty).getVisibility() === KVisibility.PUBLIC)) {
               ex.add(property)
            }
         }

         var var22: java.util.List = ex as java.util.List
         val `destination$iv$ivx`: java.util.Map = LinkedHashMap(
            RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(ex as java.util.List, 10)), 16)
         )

         for (var37 in var22) {
            `destination$iv$ivx`.put((var37 as KProperty1).getName(), var37)
         }

         var22 = (walkable.getClass()::class).getAnnotations()
         val var25: ConfigApiImpl.WalkCallback = ConfigApiImpl.WalkCallback(walkable)
         val var27: KProperty1 = `destination$iv$ivx`.get(target) as KProperty1
         if (var27 != null) {
            try {
               walkAction.act(walkable, "", "", var27.get(walkable), var27 as KMutableProperty<*>, (var27 as KAnnotatedElement).getAnnotations(), var22, var25)
            } catch (var19: java.lang.Throwable) {
               FC.INSTANCE.LOGGER.error("Critical exception caught while acting on a drill for $target")
               FC.INSTANCE.LOGGER.error(" > Drill Final Flags: $flags, Ignoring Visibility: $e")
               FC.INSTANCE.LOGGER.error(" > Exception:", var19)
            }

            return
         }

         if (this.flatWalk(flags)) {
            return
         }

         for (var32 in `destination$iv$ivx`.entrySet()) {
            val var34: java.lang.String = var32.getKey() as java.lang.String
            val var36: KProperty1 = var32.getValue() as KProperty1
            if (StringsKt.startsWith$default(target, var34, false, 2, null)) {
               try {
                  val var38: Any = var36.get(walkable)
                  if (var38 !is Walkable) {
                     break
                  }

                  this.drill$fzzy_config(
                     var38,
                     StringsKt.substringAfter$default(target, delimiter, null, 2, null),
                     delimiter,
                     if (!e && !this.isIgnoreVisibility(var38.getClass()::class)) flags else (byte)(flags or 4),
                     walkAction
                  )
               } catch (var20: java.lang.Throwable) {
                  FC.INSTANCE.LOGGER.error("Critical exception caught while drilling to $target")
                  FC.INSTANCE.LOGGER.error(" > Drill Flags: $flags, Ignoring Visibility: $e")
                  FC.INSTANCE.LOGGER.error(" > Current Property: $var34, new target: ${StringsKt.substringAfter$default(target, delimiter, null, 2, null)}")
                  FC.INSTANCE.LOGGER.error(" > Exception:", var20)
               }
            }
         }
      } catch (var21: java.lang.Throwable) {
         FC.INSTANCE.LOGGER.error("Critical exception encountered while Drilling into ${(walkable.getClass()::class).getSimpleName()}", var21)
      }
   }

   @JvmStatic
   fun `readOrCreateAndValidate$log`(`$folder`: java.lang.String, `$name`: java.lang.String, start: Long) {
      val cfg: java.lang.String = "$`$folder`:$`$name`"
      if (!seenLogs.contains("$`$folder`:$`$name`")) {
         seenLogs.add(cfg)
         FC.INSTANCE.LOGGER.info("Loaded config {} in {}ms", cfg, System.currentTimeMillis() - start)
      }
   }

   @JvmStatic
   fun `serializeUpdate$encodeToString__proxy`(`$tmp_proxy_0`: Default, `p0$value`: Any): java.lang.String {
      val `$this$encodeToString$iv`: StringFormat = `$tmp_proxy_0` as StringFormat
      (`$tmp_proxy_0` as StringFormat).getSerializersModule()
      `$this$encodeToString$iv`.encodeToString(TomlTable.Companion.serializer() as SerializationStrategy, `p0$value`)
   }

   @JvmStatic
   fun `serializeUpdate$encodeToString__proxy$0`(`$tmp_proxy_0`: Default, `p0$value`: Any): java.lang.String {
      val `$this$encodeToString$iv`: StringFormat = `$tmp_proxy_0` as StringFormat
      (`$tmp_proxy_0` as StringFormat).getSerializersModule()
      `$this$encodeToString$iv`.encodeToString(TomlTable.Companion.serializer() as SerializationStrategy, `p0$value`)
   }

   @JvmStatic
   fun `serializeEntry$encodeToString__proxy`(`$tmp_proxy_0`: Default, `p0$value`: Any): java.lang.String {
      val `$this$encodeToString$iv`: StringFormat = `$tmp_proxy_0` as StringFormat
      (`$tmp_proxy_0` as StringFormat).getSerializersModule()
      `$this$encodeToString$iv`.encodeToString(UnitSerializer.INSTANCE as SerializationStrategy, `p0$value`)
   }

   internal fun interface BiWalkAction {
      public abstract fun act(
         walkable: Any,
         walkable2: Any,
         oldPrefix: String,
         newPrefix: String,
         element: Any?,
         element2: Any?,
         elementProp: KMutableProperty<*>,
         elementProp2: KMutableProperty<*>,
         annotations: List<kotlin.Annotation>,
         globalAnnotations: List<kotlin.Annotation>
      ) {
      }
   }

   private class FileResult(fIn: File, fInType: FileType, fOut: File, fOutType: FileType) {
      public final val fIn: File
      public final val fInType: FileType
      public final val fOut: File
      public final val fOutType: FileType

      init {
         this.fIn = fIn
         this.fInType = fInType
         this.fOut = fOut
         this.fOutType = fOutType
      }
   }

   public class FileUpdateResult(writeConfig: Config, toml: TomlTable) {
      public final val writeConfig: Config
      public final val toml: TomlTable

      init {
         this.writeConfig = writeConfig
         this.toml = toml
      }
   }

   private class IncompatibleSaveTypeException(message: String) : RuntimeException(message)

   internal fun interface PermissionChecker {
      public abstract fun check(thing: Any?, config: Any, configId: String, id: String, annotations: List<kotlin.Annotation>, clientOnly: Boolean): PermResult {
      }
   }

   internal fun interface WalkAction {
      public abstract fun act(
         walkable: Any,
         oldPrefix: String,
         newPrefix: String,
         element: Any?,
         elementProp: KMutableProperty<*>,
         annotations: List<kotlin.Annotation>,
         globalAnnotations: List<kotlin.Annotation>,
         walkCallback: me.fzzyhmstrs.fzzy_config.impl.ConfigApiImpl.WalkCallback
      ) {
      }
   }

   internal class WalkCallback(walkable: Any) {
      public final val walkable: Any
      private final var cancelled: Boolean
      private final var continued: Boolean

      init {
         this.walkable = walkable
      }

      public fun isCancelled(): Boolean {
         return this.cancelled
      }

      public fun cancel() {
         this.cancelled = true
      }

      public fun isContinued(): Boolean {
         val bl: Boolean = this.continued
         this.continued = false
         return bl
      }

      public fun cont() {
         this.continued = true
      }
   }
}
