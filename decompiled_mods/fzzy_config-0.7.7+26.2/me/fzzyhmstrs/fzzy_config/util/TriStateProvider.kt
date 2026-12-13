package me.fzzyhmstrs.fzzy_config.util

import java.util.function.BooleanSupplier
import java.util.function.Supplier

public interface TriStateProvider : BooleanSupplier {
   public abstract override fun getAsBoolean(): Boolean {
   }

   public abstract fun getBoxed(): Boolean? {
   }

   public abstract fun orElse(value: Boolean): Boolean {
   }

   public abstract fun orElseGet(supplier: BooleanSupplier): Boolean {
   }

   public abstract fun orElseGet(supplier: Supplier<Boolean>): Boolean {
   }

   public abstract fun validate(input: Boolean): Boolean {
   }
}
