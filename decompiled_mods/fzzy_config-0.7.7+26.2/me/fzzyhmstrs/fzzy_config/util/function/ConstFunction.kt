package me.fzzyhmstrs.fzzy_config.util.function

public class ConstFunction<T, R>(r: Any) : ConstSupplier((R)r), FunctionSupplier<T, R> {
   public override fun apply(t: Any): Any {
      return this.getT()
   }
}
