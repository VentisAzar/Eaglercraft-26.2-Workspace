package me.fzzyhmstrs.fzzy_config.validation.minecraft

import java.util.function.BiPredicate
import java.util.function.Predicate
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField
import net.minecraft.core.DefaultedRegistry
import net.minecraft.core.Holder
import net.minecraft.core.Registry
import net.minecraft.resources.Identifier

public object ValidatedRegistryType {
   @JvmStatic
   public fun <T : Any> of(registry: DefaultedRegistry<T>): ValidatedField<T> {
      val var10000: ValidatedIdentifier.Companion = ValidatedIdentifier.Companion
      val var10001: Identifier = registry.getDefaultKey()
      return (ValidatedField<T>)var10000.ofRegistry(var10001, registry as Registry).map({ id: Identifier ->
         `$registry`.getValue(id)
      }, { p0: Any ->
         `$tmp0`(p0) as Identifier
      })
   }

   @JvmStatic
   public fun <T : Any> of(defaultValue: T, registry: Registry<T>): ValidatedField<T> {
      return (ValidatedField<T>)ValidatedIdentifier.Companion.ofRegistry(registry).map((Object)defaultValue, { id: Identifier ->
         var var10000: Any = `$registry`.getValue(id)
         if (var10000 == null) {
            var10000 = `$defaultValue`
         }

         var10000
      }, { p0: Any ->
         `$tmp0`(p0) as Identifier
      })
   }

   @JvmStatic
   public fun <T : Any> of(defaultValue: T, registry: Registry<T>, predicate: Predicate<Holder<T>>): ValidatedField<T> {
      return (ValidatedField<T>)ValidatedIdentifier.Companion.ofRegistry(registry, predicate).map((Object)defaultValue, { id: Identifier ->
         var var10000: Any = `$registry`.getValue(id)
         if (var10000 == null) {
            var10000 = `$defaultValue`
         }

         var10000
      }, { p0: Any ->
         `$tmp0`(p0) as Identifier
      })
   }

   @JvmStatic
   public fun <T : Any> of(defaultValue: T, registry: Registry<T>, predicate: BiPredicate<Identifier, Holder<T>>): ValidatedField<T> {
      return (ValidatedField<T>)ValidatedIdentifier.Companion.ofRegistry(registry, predicate).map((Object)defaultValue, { id: Identifier ->
         var var10000: Any = `$registry`.getValue(id)
         if (var10000 == null) {
            var10000 = `$defaultValue`
         }

         var10000
      }, { p0: Any ->
         `$tmp0`(p0) as Identifier
      })
   }
}
