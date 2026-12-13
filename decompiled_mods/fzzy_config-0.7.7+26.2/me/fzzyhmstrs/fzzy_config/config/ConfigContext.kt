package me.fzzyhmstrs.fzzy_config.config

import java.util.LinkedHashMap

/** @deprecated */
@Deprecated(message = "Removal by 0.8.0")
public class ConfigContext<T>(config: Any) {
   public final val config: Any
   private final val contextFlags: MutableMap<me.fzzyhmstrs.fzzy_config.config.ConfigContext.Key<*>, Any>

   init {
      this.config = (T)config
      this.contextFlags = LinkedHashMap<>()
   }

   public fun <C : Any> withContext(key: me.fzzyhmstrs.fzzy_config.config.ConfigContext.Key<C>, value: C): ConfigContext<Any> {
      this.contextFlags.put(key, value)
      return this
   }

   public fun getInt(key: me.fzzyhmstrs.fzzy_config.config.ConfigContext.Key<Int>): Int {
      val var2: Any = this.contextFlags.get(key)
      return if ((var2 as? Int) != null) var2 as? Int else 0
   }

   public fun <C : Any> get(key: me.fzzyhmstrs.fzzy_config.config.ConfigContext.Key<C>): C? {
      var var10000: Any = this.contextFlags.get(key)
      if (var10000 == null) {
         var10000 = null
      }

      return (C)var10000
   }

   public fun <C : Any> getOrDefault(key: me.fzzyhmstrs.fzzy_config.config.ConfigContext.Key<C>, fallback: C): C {
      var var10000: Any = this.contextFlags.get(key)
      if (var10000 == null) {
         var10000 = null
      }

      if (var10000 == null) {
         var10000 = fallback
      }

      return (C)var10000
   }

   public interface Key<C>
}
