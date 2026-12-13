package me.fzzyhmstrs.fzzy_config.config

public interface ConfigEntry<C extends Config> {
   public val config: Any

   public val configCreator: () -> Any

   public val client: Boolean

   public abstract fun skipSync(): Boolean {
   }
}
