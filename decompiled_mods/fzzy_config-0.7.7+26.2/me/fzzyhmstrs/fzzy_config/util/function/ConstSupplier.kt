package me.fzzyhmstrs.fzzy_config.util.function

import java.util.function.Supplier

public open class ConstSupplier<T>(t: Any) : Supplier<T> {
   protected final val t: Any

   init {
      this.t = (T)t
   }

   public override fun get(): Any {
      return this.t
   }
}
