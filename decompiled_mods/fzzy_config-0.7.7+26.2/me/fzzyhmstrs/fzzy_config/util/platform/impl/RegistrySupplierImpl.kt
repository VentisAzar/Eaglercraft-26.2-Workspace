package me.fzzyhmstrs.fzzy_config.util.platform.impl

import java.util.Optional
import me.fzzyhmstrs.fzzy_config.util.platform.RegistrySupplier
import net.minecraft.core.Holder
import net.minecraft.core.Holder.Reference
import net.minecraft.core.component.DataComponentMap
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey

internal class RegistrySupplierImpl<T>(entry: Reference<Any>) : RegistrySupplier<T> {
   private final val entry: Reference<Any>

   init {
      this.entry = entry
   }

   public override fun getRegistryKey(): ResourceKey<Any> {
      val var10000: ResourceKey = this.entry.key()
      return var10000
   }

   public fun areComponentsBound(): Boolean {
      return this.entry.areComponentsBound()
   }

   public fun components(): DataComponentMap {
      val var10000: DataComponentMap = this.entry.components()
      return var10000
   }

   public override fun unwrapKey(): Optional<ResourceKey<Any>> {
      val var10000: Optional = this.entry.unwrapKey()
      return var10000
   }

   public override fun getId(): Identifier {
      val var10000: Identifier = this.entry.key().identifier()
      return var10000
   }

   public override fun getEntry(): Holder<Any> {
      return this.entry as Holder<T>
   }

   public override fun get(): Any {
      val var10000: Any = this.entry.value()
      return (T)var10000
   }
}
