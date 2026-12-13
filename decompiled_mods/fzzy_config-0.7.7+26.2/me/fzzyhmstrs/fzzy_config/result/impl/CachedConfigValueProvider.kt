package me.fzzyhmstrs.fzzy_config.result.impl

import java.lang.ref.SoftReference
import java.util.HashMap
import java.util.function.Function
import java.util.function.Supplier
import me.fzzyhmstrs.fzzy_config.result.ResultProvider

internal class CachedConfigValueProvider<T>(delegate: Function<String, Supplier<Any>>) : ResultProvider<T> {
   private final val delegate: Function<String, Supplier<Any>>
   private final var cachedResults: MutableMap<String, Supplier<Any>>

   init {
      this.delegate = delegate
      ResultApiImpl.INSTANCE.resultProviders.add(SoftReference<>(this))
      this.cachedResults = HashMap<>()
   }

   internal fun invalidateResults() {
      this.cachedResults = HashMap<>()
   }

   public override fun getResult(scope: String): Any {
      val var10000: Any = this.cachedResults.computeIfAbsent(scope, { p0: Any ->
         `$tmp0`(p0) as Supplier
      }).get()
      return (T)var10000
   }
}
