package me.fzzyhmstrs.fzzy_config.api

import java.io.File
import java.io.Reader
import java.util.function.BiConsumer
import java.util.function.Supplier
import kotlin.jvm.functions.Function0
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.reflect.KClass
import me.fzzyhmstrs.fzzy_config.annotations.Action
import me.fzzyhmstrs.fzzy_config.config.Config
import me.fzzyhmstrs.fzzy_config.config.ConfigContext
import me.fzzyhmstrs.fzzy_config.event.api.EventApi
import me.fzzyhmstrs.fzzy_config.event.impl.EventApiImpl
import me.fzzyhmstrs.fzzy_config.impl.ConfigApiImpl
import me.fzzyhmstrs.fzzy_config.impl.TranslationImpl
import me.fzzyhmstrs.fzzy_config.networking.api.NetworkApi
import me.fzzyhmstrs.fzzy_config.networking.impl.NetworkApiImpl
import me.fzzyhmstrs.fzzy_config.result.api.ResultApi
import me.fzzyhmstrs.fzzy_config.result.impl.ResultApiImpl
import me.fzzyhmstrs.fzzy_config.screen.ConfigScreenProvider
import me.fzzyhmstrs.fzzy_config.util.PlatformApi
import me.fzzyhmstrs.fzzy_config.util.ValidationResult
import me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Mutable
import me.fzzyhmstrs.fzzy_config.util.platform.impl.PlatformApiImpl
import net.minecraft.resources.Identifier
import net.peanuuutz.tomlkt.TomlElement

@SourceDebugExtension(["SMAP\nConfigApi.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ConfigApi.kt\nme/fzzyhmstrs/fzzy_config/api/ConfigApi\n+ 2 fzzy_config.kt\nme/fzzyhmstrs/fzzy_config/Fzzy_configKt\n*L\n1#1,774:1\n27#2:775\n27#2:776\n*S KotlinDebug\n*F\n+ 1 ConfigApi.kt\nme/fzzyhmstrs/fzzy_config/api/ConfigApi\n*L\n371#1:775\n405#1:776\n*E\n"])
public object ConfigApi {
   @Deprecated(message = "Consider registerAndLoadConfig() instead, to perform automatic loading, registering, and validating in one step.")
   @JvmOverloads
   @JvmStatic
   public fun <T : Config> registerConfig(config: T, configClass: () -> T, registerType: RegisterType = ...): T {
      return (T)ConfigApiImpl.registerConfig$fzzy_config$default(ConfigApiImpl.INSTANCE, config, configClass, registerType, false, 8, null)
   }

   @Deprecated(message = "Consider registerAndLoadConfig() instead, to perform automatic loading, registering, and validating in one step.")
   @JvmOverloads
   @JvmStatic
   public fun <T : Config> registerConfig(config: T, configClass: Supplier<T>, registerType: RegisterType = ...): T {
      return (T)ConfigApiImpl.registerConfig$fzzy_config$default(ConfigApiImpl.INSTANCE, config, { 
         val var10000: Any = `$configClass`.get()
         var10000 as Config
      }, registerType, false, 8, null)
   }

   @JvmOverloads
   @JvmStatic
   public fun <T : Config> registerAndLoadConfig(configClass: () -> T, registerType: RegisterType = ...): T {
      return (T)ConfigApiImpl.registerAndLoadConfig$fzzy_config$default(ConfigApiImpl.INSTANCE, configClass, registerType, false, 4, null)
   }

   @JvmOverloads
   @JvmStatic
   public fun <T : Config> registerAndLoadConfig(configClass: Supplier<T>, registerType: RegisterType = ...): T {
      val var2: Config = ConfigApiImpl.registerAndLoadConfig$fzzy_config$default(ConfigApiImpl.INSTANCE, { 
         `$configClass`.get() as Config
      }, registerType, false, 4, null)
      return (T)var2
   }

   @JvmStatic
   public fun <T : Config> registerAndLoadNoGuiConfig(configClass: Supplier<T>, registerType: RegisterType = ...): T {
      val var10000: Config = ConfigApiImpl.INSTANCE.registerAndLoadConfig$fzzy_config({ 
         `$configClass`.get() as Config
      }, registerType, true)
      return (T)var10000
   }

   @Deprecated(message = "Consider registerAndLoadConfig() instead, or readOrCreateAndValidate(configClass) for consistent application of names")
   @JvmOverloads
   @JvmStatic
   public fun <T : Config> readOrCreateAndValidate(name: String, folder: String = ..., subfolder: String = ..., configClass: () -> T): T {
      return (T)ConfigApiImpl.INSTANCE.readOrCreateAndValidate$fzzy_config(configClass, configClass() as Config, name, folder, subfolder)
   }

   @Deprecated(message = "Consider registerAndLoadConfig() instead, or readOrCreateAndValidate(configClass) for consistent application of names")
   @JvmOverloads
   @JvmStatic
   public fun <T : Config> readOrCreateAndValidate(name: String, folder: String = ..., subfolder: String = ..., configClass: Supplier<T>): T {
      val var10000: ConfigApiImpl = ConfigApiImpl.INSTANCE
      val var10001: Function0 = { 
         `$configClass`.get() as Config
      }
      val var10002: Any = configClass.get()
      val var4: Config = var10000.readOrCreateAndValidate$fzzy_config(var10001, var10002 as Config, name, folder, subfolder)
      return (T)var4
   }

   @JvmStatic
   public fun <T : Config> readOrCreateAndValidate(configClass: () -> T): T {
      return (T)ConfigApiImpl.readOrCreateAndValidate$fzzy_config$default(ConfigApiImpl.INSTANCE, configClass, null, null, null, null, 30, null)
   }

   @JvmStatic
   public fun <T : Config> readOrCreateAndValidate(configClass: Supplier<T>): T {
      val var1: Config = ConfigApiImpl.readOrCreateAndValidate$fzzy_config$default(ConfigApiImpl.INSTANCE, { 
         `$configClass`.get() as Config
      }, null, null, null, null, 30, null)
      return (T)var1
   }

   @Deprecated(message = "Consider save(configClass) for consistent application of names")
   @JvmOverloads
   @JvmStatic
   public fun <T : Config> saveManual(name: String, folder: String = "", subfolder: String = "", configClass: T) {
      ConfigApiImpl.INSTANCE.save$fzzy_config(name, ConfigApiImpl.INSTANCE.makeDir$fzzy_config(folder, subfolder).getFirst() as File, configClass)
   }

   @JvmStatic
   public fun <T : Config> save(configClass: T) {
      ConfigApiImpl.INSTANCE.save$fzzy_config(configClass)
   }

   public fun openScreen(scope: String) {
      ConfigApiImpl.INSTANCE.openScreen$fzzy_config(scope)
   }

   @JvmStatic
   public fun isScreenOpen(scope: String): Boolean {
      return ConfigApiImpl.INSTANCE.isScreenOpen$fzzy_config(scope)
   }

   @JvmStatic
   public fun registerScreenProvider(namespace: String, provider: ConfigScreenProvider) {
      ConfigApiImpl.INSTANCE.registerScreenProvider$fzzy_config(namespace, provider)
   }

   @Deprecated(message = "Use overload that takes a ValidationResult.ErrorEntry.Mutable. Scheduled for removal 0.8.0")
   @JvmOverloads
   @JvmStatic
   public fun <T : Any> serializeToToml(config: T, errorBuilder: MutableList<String>, flags: Byte = 1): TomlElement {
      return ConfigApiImpl.INSTANCE.serializeToToml$fzzy_config(config, errorBuilder, flags).get() as TomlElement
   }

   @Deprecated(message = "Use overload that takes a ValidationResult.ErrorEntry.Mutable. Scheduled for removal 0.8.0")
   @JvmOverloads
   @JvmStatic
   public fun <T : Any> serializeToToml(config: T, errorBuilder: Mutable, flags: Byte = 1): ValidationResult<TomlElement> {
      val `$this$cast$iv`: Any = ConfigApiImpl.INSTANCE.serializeToToml$fzzy_config(config, errorBuilder, flags)
      if (`$this$cast$iv` == null) {
         throw NullPointerException("null cannot be cast to non-null type me.fzzyhmstrs.fzzy_config.util.ValidationResult<net.peanuuutz.tomlkt.TomlElement>")
      } else {
         return (ValidationResult<TomlElement>)`$this$cast$iv`
      }
   }

   @JvmOverloads
   @JvmStatic
   public fun <T : Any> serializeToToml(config: T, errorHeader: String = "", flags: Byte = 1): ValidationResult<TomlElement> {
      val `$this$cast$iv`: Any = ConfigApiImpl.INSTANCE.serializeToToml$fzzy_config(config, errorHeader, flags)
      if (`$this$cast$iv` == null) {
         throw NullPointerException("null cannot be cast to non-null type me.fzzyhmstrs.fzzy_config.util.ValidationResult<net.peanuuutz.tomlkt.TomlElement>")
      } else {
         return (ValidationResult<TomlElement>)`$this$cast$iv`
      }
   }

   @Deprecated(message = "Use overload that takes a ValidationResult.ErrorEntry.Mutable. Scheduled for removal 0.8.0")
   @JvmOverloads
   @JvmStatic
   public fun <T : Any> serializeConfig(config: T, errorBuilder: MutableList<String>, flags: Byte = 1): String {
      return ConfigApiImpl.serializeConfig$fzzy_config$default(ConfigApiImpl.INSTANCE, config, errorBuilder, flags, null, 8, null).get() as java.lang.String
   }

   @JvmOverloads
   @JvmStatic
   public fun <T : Any> serializeConfig(config: T, errorBuilder: Mutable, flags: Byte = 1): ValidationResult<String> {
      return ConfigApiImpl.serializeConfig$fzzy_config$default(ConfigApiImpl.INSTANCE, config, errorBuilder, flags, null, 8, null)
   }

   @JvmOverloads
   @JvmStatic
   public fun <T : Any> serializeConfig(config: T, errorHeader: String = "", flags: Byte = 1): ValidationResult<String> {
      return ConfigApiImpl.serializeConfig$fzzy_config$default(ConfigApiImpl.INSTANCE, config, errorHeader, flags, null, 8, null)
   }

   @Deprecated(message = "Use overload that takes a ValidationResult.ErrorEntry.Mutable. Scheduled for removal 0.8.0")
   @JvmOverloads
   @JvmStatic
   public fun <T : Any> deserializeFromToml(config: T, toml: TomlElement, errorBuilder: MutableList<String>, flags: Byte = 1): ValidationResult<
         ConfigContext<T>
      > {
      return ValidationResult.Companion
         .map(
            ConfigApiImpl.INSTANCE.deserializeFromToml$fzzy_config(config, toml, errorBuilder, flags), me/fzzyhmstrs/fzzy_config/api/ConfigApi##Lambda_5_333()
         )
      }

   @JvmOverloads
   @JvmStatic
   public fun <T : Any> deserializeFromToml(config: T, toml: TomlElement, errorBuilder: Mutable, flags: Byte = 1): ValidationResult<T> {
      return (ValidationResult<T>)ConfigApiImpl.INSTANCE.deserializeFromToml$fzzy_config(config, toml, errorBuilder, flags)
   }

   @JvmOverloads
   @JvmStatic
   public fun <T : Any> deserializeFromToml(config: T, toml: TomlElement, errorHeader: String = "", flags: Byte = 1): ValidationResult<T> {
      return (ValidationResult<T>)ConfigApiImpl.INSTANCE.deserializeFromToml$fzzy_config(config, toml, errorHeader, flags)
   }

   @Deprecated(message = "Use overload that takes a ValidationResult.ErrorEntry.Mutable. Scheduled for removal 0.8.0")
   @JvmOverloads
   @JvmStatic
   public fun <T : Any> deserializeConfig(config: T, string: String, errorBuilder: MutableList<String>, flags: Byte = 1): ValidationResult<ConfigContext<T>> {
      return ValidationResult.Companion
         .map(
            ConfigApiImpl.deserializeConfig$fzzy_config$default(ConfigApiImpl.INSTANCE, config, string, errorBuilder, flags, null, 16, null),
            me/fzzyhmstrs/fzzy_config/api/ConfigApi##Lambda_5_333()
         )
      }

   @JvmOverloads
   @JvmStatic
   public fun <T : Any> deserializeConfig(config: T, string: String, errorBuilder: Mutable, flags: Byte = 1): ValidationResult<T> {
      return ConfigApiImpl.deserializeConfig$fzzy_config$default(ConfigApiImpl.INSTANCE, config, string, errorBuilder, flags, null, 16, null)
   }

   @JvmOverloads
   @JvmStatic
   public fun <T : Any> deserializeConfig(config: T, string: String, errorHeader: String = "", flags: Byte = 1): ValidationResult<T> {
      return ConfigApiImpl.deserializeConfig$fzzy_config$default(ConfigApiImpl.INSTANCE, config, string, errorHeader, flags, null, 16, null)
   }

   @JvmStatic
   public fun makeDir(folder: String, subfolder: String): Pair<File, Boolean> {
      return ConfigApiImpl.INSTANCE.makeDir$fzzy_config(folder, subfolder)
   }

   @Deprecated(message = "Only polls synced configs. Use newer overload with RegisterType param")
   @JvmStatic
   public fun isConfigLoaded(scope: String): Boolean {
      return ConfigApiImpl.INSTANCE.isSyncedConfigLoaded$fzzy_config(scope)
   }

   @JvmStatic
   public fun isConfigLoaded(scope: String, type: RegisterType): Boolean {
      return ConfigApiImpl.INSTANCE.isConfigLoaded$fzzy_config(scope, type)
   }

   @JvmStatic
   public fun parseReader(reader: Reader): TomlElement {
      return ConfigApiImpl.INSTANCE.parseReader$fzzy_config(reader)
   }

   @JvmStatic
   public fun actions(thing: Any): Set<Action> {
      return ConfigApiImpl.INSTANCE.getActions$fzzy_config(thing, (byte)1)
   }

   @JvmStatic
   public fun <T : Any> buildTranslations(kClass: KClass<T>, id: Identifier, lang: String, logWarnings: Boolean, builder: BiConsumer<String, String>) {
      TranslationImpl.INSTANCE.buildTranslations$fzzy_config(kClass, id, lang, builder, logWarnings)
   }

   public fun network(): NetworkApi {
      return NetworkApiImpl.INSTANCE
   }

   @JvmStatic
   public fun platform(): PlatformApi {
      return PlatformApiImpl.INSTANCE
   }

   @JvmStatic
   public fun event(): EventApi {
      return EventApiImpl.INSTANCE
   }

   @JvmStatic
   public fun result(): ResultApi {
      return ResultApiImpl.INSTANCE
   }

   /** @deprecated */
   @Deprecated(message = "Consider registerAndLoadConfig() instead, to perform automatic loading, registering, and validating in one step.")
   @JvmOverloads
   @JvmStatic
   fun <T extends Config> registerConfig(config: T, configClass: () -> T): T {
      registerConfig$default(config, configClass, null, 4, null)
   }

   /** @deprecated */
   @Deprecated(message = "Consider registerAndLoadConfig() instead, to perform automatic loading, registering, and validating in one step.")
   @JvmOverloads
   @JvmStatic
   fun <T extends Config> registerConfig(config: T, configClass: Supplier<T>): T {
      registerConfig$default(config, configClass, null, 4, null)
   }

   @JvmOverloads
   @JvmStatic
   fun <T extends Config> registerAndLoadConfig(configClass: () -> T): T {
      registerAndLoadConfig$default(configClass, null, 2, null)
   }

   @JvmOverloads
   @JvmStatic
   fun <T extends Config> registerAndLoadConfig(configClass: Supplier<T>): T {
      registerAndLoadConfig$default(configClass, null, 2, null)
   }

   /** @deprecated */
   @Deprecated(message = "Consider registerAndLoadConfig() instead, or readOrCreateAndValidate(configClass) for consistent application of names")
   @JvmOverloads
   @JvmStatic
   fun <T extends Config> readOrCreateAndValidate(name: java.lang.String, folder: java.lang.String, configClass: () -> T): T {
      readOrCreateAndValidate$default(name, folder, null, configClass, 4, null)
   }

   /** @deprecated */
   @Deprecated(message = "Consider registerAndLoadConfig() instead, or readOrCreateAndValidate(configClass) for consistent application of names")
   @JvmOverloads
   @JvmStatic
   fun <T extends Config> readOrCreateAndValidate(name: java.lang.String, configClass: () -> T): T {
      readOrCreateAndValidate$default(name, null, null, configClass, 6, null)
   }

   /** @deprecated */
   @Deprecated(message = "Consider registerAndLoadConfig() instead, or readOrCreateAndValidate(configClass) for consistent application of names")
   @JvmOverloads
   @JvmStatic
   fun <T extends Config> readOrCreateAndValidate(name: java.lang.String, folder: java.lang.String, configClass: Supplier<T>): T {
      readOrCreateAndValidate$default(name, folder, null, configClass, 4, null)
   }

   /** @deprecated */
   @Deprecated(message = "Consider registerAndLoadConfig() instead, or readOrCreateAndValidate(configClass) for consistent application of names")
   @JvmOverloads
   @JvmStatic
   fun <T extends Config> readOrCreateAndValidate(name: java.lang.String, configClass: Supplier<T>): T {
      readOrCreateAndValidate$default(name, null, null, configClass, 6, null)
   }

   /** @deprecated */
   @Deprecated(message = "Consider save(configClass) for consistent application of names")
   @JvmOverloads
   @JvmStatic
   fun <T extends Config> saveManual(name: java.lang.String, folder: java.lang.String, configClass: T) {
      saveManual$default(name, folder, null, configClass, 4, null)
   }

   /** @deprecated */
   @Deprecated(message = "Consider save(configClass) for consistent application of names")
   @JvmOverloads
   @JvmStatic
   fun <T extends Config> saveManual(name: java.lang.String, configClass: T) {
      saveManual$default(name, null, null, configClass, 6, null)
   }

   /** @deprecated */
   @Deprecated(message = "Use overload that takes a ValidationResult.ErrorEntry.Mutable. Scheduled for removal 0.8.0")
   @JvmOverloads
   @JvmStatic
   fun <T> serializeToToml(config: T, errorBuilder: MutableList<java.lang.String>): TomlElement {
      serializeToToml$default(config, errorBuilder, (byte)0, 4, null)
   }

   /** @deprecated */
   @Deprecated(message = "Use overload that takes a ValidationResult.ErrorEntry.Mutable. Scheduled for removal 0.8.0")
   @JvmOverloads
   @JvmStatic
   fun <T> serializeToToml(config: T, errorBuilder: ValidationResult.ErrorEntry.Mutable): ValidationResult<TomlElement> {
      serializeToToml$default(config, errorBuilder, (byte)0, 4, null)
   }

   @JvmOverloads
   @JvmStatic
   fun <T> serializeToToml(config: T, errorHeader: java.lang.String): ValidationResult<TomlElement> {
      serializeToToml$default(config, errorHeader, (byte)0, 4, null)
   }

   @JvmOverloads
   @JvmStatic
   fun <T> serializeToToml(config: T): ValidationResult<TomlElement> {
      serializeToToml$default(config, (java.lang.String)null, (byte)0, 6, null)
   }

   /** @deprecated */
   @Deprecated(message = "Use overload that takes a ValidationResult.ErrorEntry.Mutable. Scheduled for removal 0.8.0")
   @JvmOverloads
   @JvmStatic
   fun <T> serializeConfig(config: T, errorBuilder: MutableList<java.lang.String>): java.lang.String {
      serializeConfig$default(config, errorBuilder, (byte)0, 4, null)
   }

   @JvmOverloads
   @JvmStatic
   fun <T> serializeConfig(config: T, errorBuilder: ValidationResult.ErrorEntry.Mutable): ValidationResult<java.lang.String> {
      serializeConfig$default(config, errorBuilder, (byte)0, 4, null)
   }

   @JvmOverloads
   @JvmStatic
   fun <T> serializeConfig(config: T, errorHeader: java.lang.String): ValidationResult<java.lang.String> {
      serializeConfig$default(config, errorHeader, (byte)0, 4, null)
   }

   @JvmOverloads
   @JvmStatic
   fun <T> serializeConfig(config: T): ValidationResult<java.lang.String> {
      serializeConfig$default(config, (java.lang.String)null, (byte)0, 6, null)
   }

   /** @deprecated */
   @Deprecated(message = "Use overload that takes a ValidationResult.ErrorEntry.Mutable. Scheduled for removal 0.8.0")
   @JvmOverloads
   @JvmStatic
   fun <T> deserializeFromToml(config: T, toml: TomlElement, errorBuilder: MutableList<java.lang.String>): ValidationResult<ConfigContext<T>> {
      deserializeFromToml$default(config, toml, errorBuilder, (byte)0, 8, null)
   }

   @JvmOverloads
   @JvmStatic
   fun <T> deserializeFromToml(config: T, toml: TomlElement, errorBuilder: ValidationResult.ErrorEntry.Mutable): ValidationResult<T> {
      deserializeFromToml$default(config, toml, errorBuilder, (byte)0, 8, null)
   }

   @JvmOverloads
   @JvmStatic
   fun <T> deserializeFromToml(config: T, toml: TomlElement, errorHeader: java.lang.String): ValidationResult<T> {
      deserializeFromToml$default(config, toml, errorHeader, (byte)0, 8, null)
   }

   @JvmOverloads
   @JvmStatic
   fun <T> deserializeFromToml(config: T, toml: TomlElement): ValidationResult<T> {
      deserializeFromToml$default(config, toml, (java.lang.String)null, (byte)0, 12, null)
   }

   /** @deprecated */
   @Deprecated(message = "Use overload that takes a ValidationResult.ErrorEntry.Mutable. Scheduled for removal 0.8.0")
   @JvmOverloads
   @JvmStatic
   fun <T> deserializeConfig(config: T, string: java.lang.String, errorBuilder: MutableList<java.lang.String>): ValidationResult<ConfigContext<T>> {
      deserializeConfig$default(config, string, errorBuilder, (byte)0, 8, null)
   }

   @JvmOverloads
   @JvmStatic
   fun <T> deserializeConfig(config: T, string: java.lang.String, errorBuilder: ValidationResult.ErrorEntry.Mutable): ValidationResult<T> {
      deserializeConfig$default(config, string, errorBuilder, (byte)0, 8, null)
   }

   @JvmOverloads
   @JvmStatic
   fun <T> deserializeConfig(config: T, string: java.lang.String, errorHeader: java.lang.String): ValidationResult<T> {
      deserializeConfig$default(config, string, errorHeader, (byte)0, 8, null)
   }

   @JvmOverloads
   @JvmStatic
   fun <T> deserializeConfig(config: T, string: java.lang.String): ValidationResult<T> {
      deserializeConfig$default(config, string, (java.lang.String)null, (byte)0, 12, null)
   }
}
