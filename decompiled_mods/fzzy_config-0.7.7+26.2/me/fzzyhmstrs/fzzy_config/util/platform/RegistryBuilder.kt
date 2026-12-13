package me.fzzyhmstrs.fzzy_config.util.platform

import com.mojang.serialization.Codec
import net.minecraft.core.Holder
import net.minecraft.core.Registry
import net.minecraft.core.Holder.Reference
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.tags.TagKey
import net.minecraft.world.item.CreativeModeTab.Builder

public interface RegistryBuilder {
   public abstract fun <T : Any> build(key: ResourceKey<Registry<T>>): Registry<T> {
   }

   public abstract fun <T : Any> buildIntrusive(key: ResourceKey<Registry<T>>): Registry<T> {
   }

   public abstract fun <T : Any> buildDefaulted(key: ResourceKey<Registry<T>>, defaultId: Identifier): Registry<T> {
   }

   public abstract fun <T : Any> buildDefaultedIntrusive(key: ResourceKey<Registry<T>>, defaultId: Identifier): Registry<T> {
   }

   public abstract fun itemGroup(): Builder {
   }

   public abstract fun getTagName(tagKey: TagKey<*>): Component {
   }

   public abstract fun <T : Any> namespaceCodec(registry: Registry<T>): Codec<T> {
   }

   public abstract fun <T : Any> regSupplierCodec(registry: Registry<T>): Codec<Holder<T>> {
   }

   public abstract fun <T : Any> referenceEntryCodec(registry: Registry<T>): Codec<Reference<T>> {
   }

   public abstract fun <T : Any> getEntryId(registry: Registry<T>, entry: Holder<T>): Identifier? {
   }
}
