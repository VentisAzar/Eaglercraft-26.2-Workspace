package me.fzzyhmstrs.fzzy_config.util.platform

import com.mojang.datafixers.util.Either
import java.util.Optional
import java.util.function.Predicate
import java.util.function.Supplier
import java.util.stream.Stream
import net.minecraft.core.Holder
import net.minecraft.core.HolderOwner
import net.minecraft.core.Holder.Kind
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.tags.TagKey

public interface RegistrySupplier<T> : Supplier<T> {
   public abstract fun getRegistryKey(): ResourceKey<Any> {
   }

   public abstract fun getId(): Identifier {
   }

   public abstract fun getEntry(): Holder<Any> {
   }

   public open fun isBound(): Boolean {
      return this.getEntry().isBound()
   }

   public open fun `is`(id: Identifier): Boolean {
      return this.getEntry().is(id)
   }

   public open fun `is`(key: ResourceKey<Any>): Boolean {
      return this.getEntry().is(key)
   }

   public open fun `is`(predicate: Predicate<ResourceKey<Any>>): Boolean {
      return this.getEntry().is(predicate)
   }

   public open fun `is`(tag: TagKey<Any>): Boolean {
      return this.getEntry().is(tag)
   }

   public open fun tags(): Stream<TagKey<Any>> {
      val var10000: Stream = this.getEntry().tags()
      return var10000
   }

   public open fun unwrap(): Either<ResourceKey<Any>, Any> {
      val var10000: Either = this.getEntry().unwrap()
      return var10000
   }

   public open fun unwrapKey(): Optional<ResourceKey<Any>> {
      val var10000: Optional = this.getEntry().unwrapKey()
      return var10000
   }

   public open fun kind(): Kind {
      val var10000: Kind = this.getEntry().kind()
      return var10000
   }

   public open fun canSerializeIn(owner: HolderOwner<Any>): Boolean {
      return this.getEntry().canSerializeIn(owner)
   }

   @Deprecated(message = "Deprecated in Java")
   public open fun `is`(entry: Holder<Any>): Boolean {
      return this.getEntry().is(entry)
   }

   public open fun value(): Any {
      val var10000: Any = this.get()
      return (T)var10000
   }

   // $VF: Class flags could not be determined
   internal class DefaultImpls {
      @java.lang.Deprecated
      @JvmStatic
      fun <T> isBound(`$this`: RegistrySupplier<T>): Boolean {
         `$this`.isBound()
      }

      @java.lang.Deprecated
      @JvmStatic
      fun <T> `is`(`$this`: RegistrySupplier<T>, id: Identifier): Boolean {
         `$this`.is(id)
      }

      @java.lang.Deprecated
      @JvmStatic
      fun <T> `is`(`$this`: RegistrySupplier<T>, key: ResourceKey<T>): Boolean {
         `$this`.is(key)
      }

      @java.lang.Deprecated
      @JvmStatic
      fun <T> `is`(`$this`: RegistrySupplier<T>, predicate: Predicate<ResourceKey<T>>): Boolean {
         `$this`.is(predicate)
      }

      @java.lang.Deprecated
      @JvmStatic
      fun <T> `is`(`$this`: RegistrySupplier<T>, tag: TagKey<T>): Boolean {
         `$this`.is(tag)
      }

      @java.lang.Deprecated
      @JvmStatic
      fun <T> tags(`$this`: RegistrySupplier<T>): Stream<TagKey<T>> {
         `$this`.tags()
      }

      @java.lang.Deprecated
      @JvmStatic
      fun <T> unwrap(`$this`: RegistrySupplier<T>): Either<ResourceKey<T>, T> {
         `$this`.unwrap()
      }

      @java.lang.Deprecated
      @JvmStatic
      fun <T> unwrapKey(`$this`: RegistrySupplier<T>): Optional<ResourceKey<T>> {
         `$this`.unwrapKey()
      }

      @java.lang.Deprecated
      @JvmStatic
      fun <T> kind(`$this`: RegistrySupplier<T>): Kind {
         `$this`.kind()
      }

      @java.lang.Deprecated
      @JvmStatic
      fun <T> canSerializeIn(`$this`: RegistrySupplier<T>, owner: HolderOwner<T>): Boolean {
         `$this`.canSerializeIn(owner)
      }

      @Deprecated(message = "Deprecated in Java")
      @java.lang.Deprecated
      @JvmStatic
      fun <T> `is`(`$this`: RegistrySupplier<T>, entry: Holder<T>): Boolean {
         `$this`.is(entry)
      }

      @java.lang.Deprecated
      @JvmStatic
      fun <T> value(`$this`: RegistrySupplier<T>): T {
         `$this`.value()
      }
   }
}
