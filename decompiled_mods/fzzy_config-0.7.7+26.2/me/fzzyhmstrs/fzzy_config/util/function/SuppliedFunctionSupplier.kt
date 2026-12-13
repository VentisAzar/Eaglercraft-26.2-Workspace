package me.fzzyhmstrs.fzzy_config.util.function

import java.util.function.Function
import java.util.function.Supplier

public class SuppliedFunctionSupplier<T, R>(t: Supplier<Any>, func: Function<Any, Any>) : FunctionSupplier<T, R> {
   private final val t: Supplier<Any>
   private final val func: Function<Any, Any>

   init {
      this.t = t
      this.func = func
   }

   public override fun get(): Any {
      return this.func.apply(this.t.get())
   }

   public override fun apply(t: Any): Any {
      return this.func.apply((T)t)
   }
}
