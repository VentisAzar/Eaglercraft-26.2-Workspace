package me.fzzyhmstrs.fzzy_config.result

import java.lang.reflect.Field
import java.util.function.Supplier
import me.fzzyhmstrs.fzzy_config.config.Config

@FunctionalInterface
public fun interface ResultProviderSupplierJava<T> {
   public abstract fun supplierJava(scope: String, config: Config, thing: Any, property: Field?): Supplier<Any> {
   }
}
