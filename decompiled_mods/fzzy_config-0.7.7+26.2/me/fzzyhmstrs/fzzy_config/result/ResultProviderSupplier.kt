package me.fzzyhmstrs.fzzy_config.result

import java.util.function.Supplier
import kotlin.reflect.KMutableProperty
import me.fzzyhmstrs.fzzy_config.config.Config

@FunctionalInterface
public fun interface ResultProviderSupplier<T> {
   public abstract fun supplier(scope: String, config: Config, thing: Any, property: KMutableProperty<*>): Supplier<Any> {
   }
}
