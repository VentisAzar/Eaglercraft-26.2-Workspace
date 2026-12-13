package me.fzzyhmstrs.fzzy_config.result.api

import java.util.function.Supplier
import me.fzzyhmstrs.fzzy_config.result.ResultProvider
import me.fzzyhmstrs.fzzy_config.result.ResultProviderSupplierJava

public interface ResultApiJava {
   public abstract fun <T : Any> createResultProvider(fallback: Supplier<T>, clazz: Class<T>): ResultProvider<T> {
   }

   public abstract fun <T : Any> createResultProvider(fallback: Supplier<T>, drillFunction: ResultProviderSupplierJava<T>): ResultProvider<T> {
   }

   public abstract fun <T : Any> createSimpleResultProvider(fallback: T, clazz: Class<T>): ResultProvider<T> {
   }

   public abstract fun <T : Any> createSimpleResultProvider(fallback: T, drillFunction: ResultProviderSupplierJava<T>): ResultProvider<T> {
   }
}
