package me.fzzyhmstrs.fzzy_config.util.platform.impl

import com.mojang.serialization.Codec
import com.mojang.serialization.DataResult
import com.mojang.serialization.Lifecycle
import me.fzzyhmstrs.fzzy_config.util.platform.RegistryBuilder
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab
import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder
import net.minecraft.core.DefaultedMappedRegistry
import net.minecraft.core.Holder
import net.minecraft.core.MappedRegistry
import net.minecraft.core.Registry
import net.minecraft.core.WritableRegistry
import net.minecraft.core.Holder.Reference
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.tags.TagKey
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.item.CreativeModeTab.Builder

public class RegistryBuilderImpl(namespace: String) : RegistryBuilder {
   private final val namespace: String

   init {
      this.namespace = namespace
   }

   public override fun <T : Any> build(key: ResourceKey<Registry<T>>): Registry<T> {
      val var10000: WritableRegistry = FabricRegistryBuilder.create(key).buildAndRegister()
      return var10000 as Registry<T>
   }

   public override fun <T : Any> buildDefaulted(key: ResourceKey<Registry<T>>, defaultId: Identifier): Registry<T> {
      val var10000: WritableRegistry = FabricRegistryBuilder.createDefaulted(key, defaultId).buildAndRegister()
      return var10000 as Registry<T>
   }

   public override fun <T : Any> buildIntrusive(key: ResourceKey<Registry<T>>): Registry<T> {
      val var10000: WritableRegistry = FabricRegistryBuilder.from(MappedRegistry(key, Lifecycle.stable(), true) as WritableRegistry).buildAndRegister()
      return var10000 as Registry<T>
   }

   public override fun <T : Any> buildDefaultedIntrusive(key: ResourceKey<Registry<T>>, defaultId: Identifier): Registry<T> {
      val var10000: WritableRegistry = FabricRegistryBuilder.from(
            DefaultedMappedRegistry(defaultId.toString(), key, Lifecycle.stable(), true) as WritableRegistry
         )
         .buildAndRegister()
         return var10000 as Registry<T>
   }

   public override fun itemGroup(): Builder {
      val var10000: Builder = FabricCreativeModeTab.builder()
      return var10000
   }

   public override fun getTagName(tagKey: TagKey<*>): Component {
      val var10000: Component = tagKey.getName()
      return var10000
   }

   public override fun <T : Any> namespaceCodec(registry: Registry<T>): Codec<T> {
      var var3: Codec = Codec.STRING.xmap({ p0: Any ->
         `$tmp0`(p0) as Identifier
      }, { p0: Any ->
         `$tmp0`(p0) as java.lang.String
      })
      var3 = var3.flatXmap({ p0: Any ->
         `$tmp0`(p0) as DataResult
      }, { p0: Any ->
         `$tmp0`(p0) as DataResult
      })
      return var3
   }

   public override fun <T : Any> regSupplierCodec(registry: Registry<T>): Codec<Holder<T>> {
      val var10000: Codec = registry.holderByNameCodec()
      return var10000
   }

   public override fun <T : Any> referenceEntryCodec(registry: Registry<T>): Codec<Reference<T>> {
      val var3: Codec = Identifier.CODEC.comapFlatMap({ p0: Any ->
         `$tmp0`(p0) as DataResult
      }, { p0: Any ->
         `$tmp0`(p0) as Identifier
      })
      val var10000: Codec = ExtraCodecs.overrideLifecycle(var3, { entry: Reference ->
         val var10000: Any = `$registry`.registrationInfo(entry.key()).map({ p0: Any ->
            `$tmp0`(p0) as Lifecycle
         }).orElse(Lifecycle.experimental())
         var10000 as Lifecycle
      })
      return var10000
   }

   public override fun <T : Any> getEntryId(registry: Registry<T>, entry: Holder<T>): Identifier? {
      return if (entry is Reference) (entry as Reference).key().identifier() else registry.getKey(entry.value())
   }

   @JvmStatic
   fun <T> `namespaceCodec$validateReference`(`$registry`: Registry<T>, entry: Holder<T>): DataResult<Reference<T>> {
      val var10000: DataResult
      if (entry is Reference) {
         val var3: DataResult = DataResult.success(entry)
         var10000 = var3
      } else {
         val var4: DataResult = DataResult.error({ 
            "Unregistered holder in ${`$registry`.key()}: $`$entry`"
         })
         var10000 = var4
      }

      var10000
   }
}
