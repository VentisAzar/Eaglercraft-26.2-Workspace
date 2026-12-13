package me.fzzyhmstrs.fzzy_config.result.impl

import java.lang.ref.SoftReference
import java.util.LinkedHashSet
import java.util.function.Supplier
import kotlin.jvm.internal.Ref.ObjectRef
import kotlin.reflect.KClass
import kotlin.reflect.KMutableProperty
import me.fzzyhmstrs.fzzy_config.FC
import me.fzzyhmstrs.fzzy_config.config.Config
import me.fzzyhmstrs.fzzy_config.impl.ConfigApiImpl
import me.fzzyhmstrs.fzzy_config.result.ResultArg
import me.fzzyhmstrs.fzzy_config.result.ResultProvider
import me.fzzyhmstrs.fzzy_config.result.ResultProviderSupplier
import me.fzzyhmstrs.fzzy_config.result.api.ResultApi

public object ResultApiImpl : ResultApi {
   internal final val resultProviders: MutableSet<SoftReference<CachedConfigValueProvider<*>>> = LinkedHashSet() as java.util.Set

   internal fun invalidateProviderCaches() {
      for (provider in resultProviders) {
         val var10000: CachedConfigValueProvider = provider.get() as CachedConfigValueProvider
         if (var10000 != null) {
            var10000.invalidateResults$fzzy_config()
         }
      }
   }

   public override fun <T : Any> createResultProvider(fallback: Supplier<T>, clazz: KClass<T>): ResultProvider<T> {
      return CachedConfigValueProvider({ scope: java.lang.String ->
         computeDefaultResultSupplier$fzzy_config$default(INSTANCE, scope, `$fallback`, `$clazz`, null, 8, null)
      })
   }

   public override fun <T : Any> createResultProvider(fallback: Supplier<T>, drillFunction: ResultProviderSupplier<T>): ResultProvider<T> {
      return CachedConfigValueProvider({ scope: java.lang.String ->
         INSTANCE.computeResultSupplier$fzzy_config(scope, `$fallback`, `$drillFunction`)
      })
   }

   public override fun <T : Any> createSimpleResultProvider(fallback: T, clazz: KClass<T>): ResultProvider<T> {
      return CachedConfigValueProvider({ scope: java.lang.String ->
         computeDefaultResultSupplier$fzzy_config$default(INSTANCE, scope, { 
            `$fallback`
         }, `$clazz`, null, 8, null)
      })
   }

   public override fun <T : Any> createSimpleResultProvider(fallback: T, drillFunction: ResultProviderSupplier<T>): ResultProvider<T> {
      return CachedConfigValueProvider({ scope: java.lang.String ->
         INSTANCE.computeResultSupplier$fzzy_config(scope, { 
            `$fallback`
         }, `$drillFunction`)
      })
   }

   internal fun <T : Any> computeDefaultResultSupplier(scope: String, fallback: Supplier<T>, clazz: KClass<T>, drillFunction: ResultProviderSupplier<T> = ...): Supplier<
         T
      > {
      return this.computeResultSupplier$fzzy_config(scope, fallback, drillFunction)
   }

   internal fun <T : Any> computeResultSupplier(scope: String, fallback: Supplier<T>, drillFunction: ResultProviderSupplier<T>): Supplier<T> {
      try {
         var startIndex: Int = 0

         while (startIndex < scope.length()) {
            val e: Int = StringsKt.indexOf$default(scope, ".", startIndex, false, 4, null)
            if (e == -1) {
               FC.INSTANCE.LOGGER.error("Invalid scope $scope provided. Config not found! Default value $fallback used.")
               return fallback
            }

            startIndex = e + 1
            val var10000: java.lang.String = scope.substring(0, e)
            val var11: Config = ConfigApiImpl.INSTANCE.getConfig$fzzy_config(var10000)
            if (var11 != null) {
               if (var10000 == scope) {
                  FC.INSTANCE.LOGGER.error("Invalid scope $scope provided. No setting scope provided! Default value $fallback used.")
                  FC.INSTANCE.LOGGER.error("Found: '$scope'")
                  FC.INSTANCE.LOGGER.error("Need '$scope[.subScopes].settingName'")
                  return fallback
               }

               val supplier: ObjectRef = ObjectRef()
               supplier.element = fallback
               ConfigApiImpl.INSTANCE
                  .drill$fzzy_config(
                     var11,
                     ResultArg.Companion.stripArgs(StringsKt.removePrefix(scope, "$var10000.")),
                     '.',
                     (byte)4,
                     { var5: Any, var6: java.lang.String, var7: java.lang.String, thing: Any, thingProp: KMutableProperty, var10: java.util.List, var11: java.util.List, var12: ConfigApiImpl.WalkCallback ->
                        if (thing == null) {
                           FC.INSTANCE.LOGGER.error("Error encountered while reading value for $`$scope`. Value was null! Default value $`$fallback` used.")
                        } else {
                           `$supplier`.element = `$drillFunction`.supplier(ResultArg.Companion.stripArgs(`$scope`), `$config`, thing, thingProp)
                        }
                     }
                  )
                  return supplier.element as Supplier<T>
            }
         }

         return fallback
      } catch (var10: java.lang.Throwable) {
         FC.INSTANCE.LOGGER.error("Critical exception encountered while computing config result supplier for $scope. Default value $fallback used")
         return fallback
      }
   }
}
