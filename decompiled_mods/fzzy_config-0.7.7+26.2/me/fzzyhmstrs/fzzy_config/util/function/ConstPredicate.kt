package me.fzzyhmstrs.fzzy_config.util.function

import java.util.function.Predicate

public class ConstPredicate<T>(bl: Boolean) : Predicate<T>, FunctionSupplier<T, java.lang.Boolean> {
   private final val bl: Boolean

   init {
      this.bl = bl
   }

   public override fun test(t: Any): Boolean {
      return this.bl
   }

   public open fun apply(t: Any): Boolean {
      return this.bl
   }

   public open fun get(): Boolean {
      return this.bl
   }
}
