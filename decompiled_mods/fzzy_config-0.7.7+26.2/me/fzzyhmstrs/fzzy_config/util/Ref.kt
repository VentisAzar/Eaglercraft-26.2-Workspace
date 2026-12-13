package me.fzzyhmstrs.fzzy_config.util

public class Ref<T>(value: Any) {
   private final var value: Any

   init {
      this.value = (T)value
   }

   public fun get(): Any {
      return this.value
   }

   public fun set(value: Any) {
      this.value = (T)value
   }

   public override fun toString(): String {
      return "Ref(value=${this.value})"
   }
}
