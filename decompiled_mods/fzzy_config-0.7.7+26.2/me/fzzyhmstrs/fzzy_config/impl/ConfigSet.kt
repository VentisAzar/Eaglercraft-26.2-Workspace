package me.fzzyhmstrs.fzzy_config.impl

import me.fzzyhmstrs.fzzy_config.config.Config

internal data class ConfigSet(active: Config, base: Config, clientOnly: Boolean, rootConfig: Boolean) {
   public final val active: Config
   public final val base: Config
   public final val clientOnly: Boolean
   public final val rootConfig: Boolean

   init {
      this.active = active
      this.base = base
      this.clientOnly = clientOnly
      this.rootConfig = rootConfig
   }

   public operator fun component1(): Config {
      return this.active
   }

   public operator fun component2(): Config {
      return this.base
   }

   public operator fun component3(): Boolean {
      return this.clientOnly
   }

   public operator fun component4(): Boolean {
      return this.rootConfig
   }

   public fun copy(active: Config = this.active, base: Config = this.base, clientOnly: Boolean = this.clientOnly, rootConfig: Boolean = this.rootConfig): ConfigSet {
      return ConfigSet(active, base, clientOnly, rootConfig)
   }

   public override fun toString(): String {
      return "ConfigSet(active=${this.active}, base=${this.base}, clientOnly=${this.clientOnly}, rootConfig=${this.rootConfig})"
   }

   public override fun hashCode(): Int {
      return ((this.active.hashCode() * 31 + this.base.hashCode()) * 31 + java.lang.Boolean.hashCode(this.clientOnly)) * 31
         + java.lang.Boolean.hashCode(this.rootConfig)
      }

   public override operator fun equals(other: Any?): Boolean {
      label40@
      if (this === other) {
         return true
      } else {
         return other is ConfigSet
            && this.active == (other as ConfigSet).active
            && this.base == (other as ConfigSet).base
            && this.clientOnly == (other as ConfigSet).clientOnly
            && this.rootConfig == (other as ConfigSet).rootConfig
         }
   }
}
