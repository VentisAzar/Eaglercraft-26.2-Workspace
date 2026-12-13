package me.fzzyhmstrs.fzzy_config.util.function

import java.util.function.BiFunction
import java.util.function.Supplier

public sealed interface CompositingSupplier<T> : Supplier<T> {
   @JvmStatic
   CompositingSupplier.Companion Companion = CompositingSupplier.Companion.$$INSTANCE;

   public companion object {
      public fun <T> of(one: T, two: T, compositingFunction: BiFunction<T, T, T>): Supplier<T> {
         return CompositingSupplier.DualConstSupplier<>((T)one, (T)two, compositingFunction)
      }

      public fun <T> of(oneSupplier: Supplier<T>, twoSupplier: Supplier<T>, compositingFunction: BiFunction<T, T, T>): Supplier<T> {
         return if (oneSupplier is ConstSupplier)
            (
               if (twoSupplier is ConstSupplier)
                  CompositingSupplier.DualConstSupplier<>((T)(oneSupplier as ConstSupplier).get(), (T)(twoSupplier as ConstSupplier).get(), compositingFunction)
                  else
                  CompositingSupplier.Supplied2Supplier<>((T)(oneSupplier as ConstSupplier).get(), twoSupplier, compositingFunction)
            )
            else
            (
               if (twoSupplier is ConstSupplier)
                  CompositingSupplier.Supplied1Supplier<>(oneSupplier, (T)(twoSupplier as ConstSupplier).get(), compositingFunction)
                  else
                  CompositingSupplier.DualSuppliedSupplier<>(oneSupplier, twoSupplier, compositingFunction)
            )
         }

      public fun <T> of(oneSupplier: Supplier<T>, two: T, compositingFunction: BiFunction<T, T, T>): Supplier<T> {
         return if (oneSupplier is ConstSupplier)
            CompositingSupplier.DualConstSupplier<>((T)(oneSupplier as ConstSupplier).get(), (T)two, compositingFunction)
            else
            CompositingSupplier.Supplied1Supplier<>(oneSupplier, (T)two, compositingFunction)
         }

      public fun <T> of(one: T, twoSupplier: Supplier<T>, compositingFunction: BiFunction<T, T, T>): Supplier<T> {
         return if (twoSupplier is ConstSupplier)
            CompositingSupplier.DualConstSupplier<>((T)one, (T)(twoSupplier as ConstSupplier).get(), compositingFunction)
            else
            CompositingSupplier.Supplied2Supplier<>((T)one, twoSupplier, compositingFunction)
         }
   }

   private class DualConstSupplier<T>(oneConst: Any, twoConst: Any, compositingFunction: BiFunction<Any, Any, Any>) : ConstSupplier(
            (T)compositingFunction.apply(oneConst, twoConst)
         ),
      CompositingSupplier<T>

   private class DualSuppliedSupplier<T>(oneSupplier: Supplier<Any>, twoSupplier: Supplier<Any>, compositingFunction: BiFunction<Any, Any, Any>) :
      CompositingSupplier<T> {
      private final val oneSupplier: Supplier<Any>
      private final val twoSupplier: Supplier<Any>
      private final val compositingFunction: BiFunction<Any, Any, Any>

      init {
         this.oneSupplier = oneSupplier
         this.twoSupplier = twoSupplier
         this.compositingFunction = compositingFunction
      }

      public override fun get(): Any {
         return this.compositingFunction.apply(this.oneSupplier.get(), this.twoSupplier.get())
      }
   }

   private class Supplied1Supplier<T>(oneSupplier: Supplier<Any>, two: Any, compositingFunction: BiFunction<Any, Any, Any>) : CompositingSupplier<T> {
      private final val oneSupplier: Supplier<Any>
      private final val two: Any
      private final val compositingFunction: BiFunction<Any, Any, Any>

      init {
         this.oneSupplier = oneSupplier
         this.two = (T)two
         this.compositingFunction = compositingFunction
      }

      public override fun get(): Any {
         return this.compositingFunction.apply(this.oneSupplier.get(), this.two)
      }
   }

   private class Supplied2Supplier<T>(one: Any, twoSupplier: Supplier<Any>, compositingFunction: BiFunction<Any, Any, Any>) : CompositingSupplier<T> {
      private final val one: Any
      private final val twoSupplier: Supplier<Any>
      private final val compositingFunction: BiFunction<Any, Any, Any>

      init {
         this.one = (T)one
         this.twoSupplier = twoSupplier
         this.compositingFunction = compositingFunction
      }

      public override fun get(): Any {
         return this.compositingFunction.apply(this.one, this.twoSupplier.get())
      }
   }
}
