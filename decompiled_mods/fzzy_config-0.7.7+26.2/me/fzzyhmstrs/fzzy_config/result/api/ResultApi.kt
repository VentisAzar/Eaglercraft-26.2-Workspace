package me.fzzyhmstrs.fzzy_config.result.api

import java.util.function.Supplier
import kotlin.reflect.KClass
import me.fzzyhmstrs.fzzy_config.result.ResultProvider
import me.fzzyhmstrs.fzzy_config.result.ResultProviderSupplier

public interface ResultApi {
   public abstract fun <T : Any> createResultProvider(fallback: Supplier<T>, clazz: KClass<T>): ResultProvider<T> {
   }

   public abstract fun <T : Any> createResultProvider(fallback: Supplier<T>, drillFunction: ResultProviderSupplier<T>): ResultProvider<T> {
   }

   public abstract fun <T : Any> createSimpleResultProvider(fallback: T, clazz: KClass<T>): ResultProvider<T> {
   }

   public abstract fun <T : Any> createSimpleResultProvider(fallback: T, drillFunction: ResultProviderSupplier<T>): ResultProvider<T> {
   }
}
