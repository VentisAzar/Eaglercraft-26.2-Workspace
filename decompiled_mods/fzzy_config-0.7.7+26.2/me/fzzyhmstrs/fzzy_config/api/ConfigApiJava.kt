package me.fzzyhmstrs.fzzy_config.api

import java.util.function.BiConsumer
import java.util.function.Supplier
import me.fzzyhmstrs.fzzy_config.config.Config
import me.fzzyhmstrs.fzzy_config.event.api.EventApi
import me.fzzyhmstrs.fzzy_config.event.impl.EventApiImpl
import me.fzzyhmstrs.fzzy_config.impl.ConfigApiImpl
import me.fzzyhmstrs.fzzy_config.impl.TranslationImpl
import me.fzzyhmstrs.fzzy_config.networking.api.NetworkApi
import me.fzzyhmstrs.fzzy_config.networking.impl.NetworkApiImpl
import me.fzzyhmstrs.fzzy_config.result.api.ResultApiJava
import me.fzzyhmstrs.fzzy_config.result.impl.ResultApiJavaImpl
import me.fzzyhmstrs.fzzy_config.screen.ConfigScreenProvider
import me.fzzyhmstrs.fzzy_config.util.PlatformApi
import me.fzzyhmstrs.fzzy_config.util.platform.impl.PlatformApiImpl
import net.minecraft.resources.Identifier

public object ConfigApiJava {
   @Deprecated(message = "Consider registerAndLoadConfig() instead, to perform automatic loading, registering, and validating in one step.")
   @JvmOverloads
   @JvmStatic
   public fun <T : Config> registerConfig(config: T, configClass: Supplier<T>, registerType: RegisterType = ...): T {
      return (T)ConfigApi.registerConfig(config, configClass, registerType)
   }

   @JvmOverloads
   @JvmStatic
   public fun <T : Config> registerAndLoadConfig(configClass: Supplier<T>, registerType: RegisterType = ...): T {
      return (T)ConfigApi.registerAndLoadConfig(configClass, registerType)
   }

   @JvmStatic
   public fun <T : Config> registerAndLoadNoGuiConfig(configClass: Supplier<T>, registerType: RegisterType = ...): T {
      return (T)ConfigApi.registerAndLoadNoGuiConfig(configClass, registerType)
   }

   @Deprecated(message = "Consider registerAndLoadConfig() instead, or readOrCreateAndValidate(configClass) for consistent application of names")
   @JvmOverloads
   @JvmStatic
   public fun <T : Config> readOrCreateAndValidate(name: String, folder: String = ..., subfolder: String = ..., configClass: Supplier<T>): T {
      return (T)ConfigApi.readOrCreateAndValidate(name, folder, subfolder, configClass)
   }

   @JvmStatic
   public fun <T : Config> readOrCreateAndValidate(configClass: Supplier<T>): T {
      return (T)ConfigApi.readOrCreateAndValidate(configClass)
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
   public fun <T : Any> buildTranslations(jClass: Class<T>, id: Identifier, lang: String, logWarnings: Boolean, builder: BiConsumer<String, String>) {
      TranslationImpl.INSTANCE.buildTranslations$fzzy_config(jClass, id, lang, builder, logWarnings)
   }

   @JvmStatic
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
   public fun result(): ResultApiJava {
      return ResultApiJavaImpl.INSTANCE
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
   fun <T extends Config> registerAndLoadConfig(configClass: Supplier<T>): T {
      registerAndLoadConfig$default(configClass, null, 2, null)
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
}
