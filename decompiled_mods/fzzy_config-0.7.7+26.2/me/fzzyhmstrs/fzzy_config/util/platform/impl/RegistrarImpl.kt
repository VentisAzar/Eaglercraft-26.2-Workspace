package me.fzzyhmstrs.fzzy_config.util.platform.impl

import java.util.function.Supplier
import me.fzzyhmstrs.fzzy_config.Fzzy_configKt
import me.fzzyhmstrs.fzzy_config.util.platform.Registrar
import me.fzzyhmstrs.fzzy_config.util.platform.RegistrySupplier
import net.minecraft.core.Registry
import net.minecraft.core.Holder.Reference
import net.minecraft.resources.Identifier
import net.minecraft.tags.TagKey

internal class RegistrarImpl<T>(namespace: String, registry: Registry<Any>) : Registrar<T> {
   private final val namespace: String
   private final val registry: Registry<Any>

   init {
      this.namespace = namespace
      this.registry = registry
   }

   public override fun init() {
   }

   public override fun <F : Any> register(name: String, entrySupplier: Supplier<F>): RegistrySupplier<F> {
      val var10002: Reference = Registry.registerForHolder(this.registry, Fzzy_configKt.nsId(this.namespace, name), entrySupplier.get())
      return RegistrySupplierImpl(var10002)
   }

   public override fun getRegistry(): Registry<Any> {
      return this.registry
   }

   public override fun createTag(path: String): TagKey<Any> {
      val var10000: TagKey = TagKey.create(this.registry.key(), Fzzy_configKt.nsId(this.namespace, path))
      return var10000
   }

   public override fun createTag(id: Identifier): TagKey<Any> {
      val var10000: TagKey = TagKey.create(this.registry.key(), id)
      return var10000
   }
}
