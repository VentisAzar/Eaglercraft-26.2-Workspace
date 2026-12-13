package me.fzzyhmstrs.fzzy_config.util.platform

import java.util.function.Supplier
import net.minecraft.core.Registry
import net.minecraft.resources.Identifier
import net.minecraft.tags.TagKey

public interface Registrar<T> {
   public abstract fun init() {
   }

   public abstract fun <F : Any> register(name: String, entrySupplier: Supplier<F>): RegistrySupplier<F> {
   }

   public abstract fun getRegistry(): Registry<Any> {
   }

   public abstract fun createTag(path: String): TagKey<Any> {
   }

   public abstract fun createTag(id: Identifier): TagKey<Any> {
   }
}
