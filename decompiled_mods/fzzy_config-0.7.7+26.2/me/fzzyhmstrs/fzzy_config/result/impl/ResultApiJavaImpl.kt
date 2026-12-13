package me.fzzyhmstrs.fzzy_config.result.impl

import java.util.function.Supplier
import kotlin.reflect.KMutableProperty
import kotlin.reflect.KProperty
import kotlin.reflect.jvm.ReflectJvmMapping
import me.fzzyhmstrs.fzzy_config.config.Config
import me.fzzyhmstrs.fzzy_config.result.ResultProvider
import me.fzzyhmstrs.fzzy_config.result.ResultProviderSupplierJava
import me.fzzyhmstrs.fzzy_config.result.api.ResultApiJava

public object ResultApiJavaImpl : ResultApiJava {
   public override fun <T : Any> createResultProvider(fallback: Supplier<T>, clazz: Class<T>): ResultProvider<T> {
      return CachedConfigValueProvider(
         { scope: java.lang.String ->
            ResultApiImpl.computeDefaultResultSupplier$fzzy_config$default(
               ResultApiImpl.INSTANCE, scope, `$fallback`, JvmClassMappingKt.getKotlinClass(`$clazz`), null, 8, null
            )
         }
      )
   }

   public override fun <T : Any> createResultProvider(fallback: Supplier<T>, drillFunction: ResultProviderSupplierJava<T>): ResultProvider<T> {
      return CachedConfigValueProvider({ scope: java.lang.String ->
         ResultApiImpl.INSTANCE.computeResultSupplier$fzzy_config(scope, `$fallback`, { s: java.lang.String, c: Config, t: Any, tp: KMutableProperty ->
            `$drillFunction`.supplierJava(s, c, t, ReflectJvmMapping.getJavaField(tp as KProperty))
         })
      })
   }

   public override fun <T : Any> createSimpleResultProvider(fallback: T, clazz: Class<T>): ResultProvider<T> {
      return CachedConfigValueProvider({ scope: java.lang.String ->
         ResultApiImpl.computeDefaultResultSupplier$fzzy_config$default(ResultApiImpl.INSTANCE, scope, { 
            `$fallback`
         }, JvmClassMappingKt.getKotlinClass(`$clazz`), null, 8, null)
      })
   }

   public override fun <T : Any> createSimpleResultProvider(fallback: T, drillFunction: ResultProviderSupplierJava<T>): ResultProvider<T> {
      return CachedConfigValueProvider({ scope: java.lang.String ->
         ResultApiImpl.INSTANCE.computeResultSupplier$fzzy_config(scope, { 
            `$fallback`
         }, { s: java.lang.String, c: Config, t: Any, tp: KMutableProperty ->
            `$drillFunction`.supplierJava(s, c, t, ReflectJvmMapping.getJavaField(tp as KProperty))
         })
      })
   }
}
