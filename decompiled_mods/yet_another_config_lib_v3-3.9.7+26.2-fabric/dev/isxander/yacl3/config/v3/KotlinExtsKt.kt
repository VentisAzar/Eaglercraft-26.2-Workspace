package dev.isxander.yacl3.config.v3

import com.mojang.serialization.Codec
import dev.isxander.yacl3.api.Option
import dev.isxander.yacl3.dsl.OptionDsl
import dev.isxander.yacl3.dsl.OptionRegistrar
import kotlin.properties.PropertyDelegateProvider
import kotlin.properties.ReadOnlyProperty
import kotlin.reflect.KProperty
import org.jetbrains.annotations.ApiStatus.Experimental

@Experimental
public fun <T> EntryAddable.register(default: T, codec: Codec<T>): PropertyDelegateProvider<EntryAddable, ReadOnlyProperty<EntryAddable, ConfigEntry<T>>> {
   return { thisRef: EntryAddable, property: KProperty ->
      { var1: EntryAddable, var2: KProperty ->
         `$entry`
      }
   }
}

public fun <T : CodecConfig<T>> EntryAddable.register(fieldName: String? = null, configInstance: T): PropertyDelegateProvider<EntryAddable, T> {
   return { thisRef: EntryAddable, property: KProperty ->
      var var10001: java.lang.String = `$fieldName`
      if (`$fieldName` == null) {
         var10001 = property.getName()
      }

      thisRef.register(var10001, `$configInstance`)
      `$configInstance`
   }
}

public operator fun <T : CodecConfig<T>> T.getValue(thisRef: CodecConfig<*>?, property: KProperty<*>): T {
   return (T)`$this$getValue`
}

public final var value: T
   public final get() {
      return (T)`$this$value`.get()
   }

   public final set(value) {
      `$this$value`.set(value)
   }


public final val default: T
   public final get() {
      return (T)`$this$default`.defaultValue()
   }


public final val fieldName: String
   public final get() {
      val var10000: java.lang.String = `$this$fieldName`.fieldName()
      return var10000
   }


@Experimental
public fun <T : Any> OptionRegistrar.register(configEntry: ConfigEntry<T>, block: (OptionDsl<T>) -> Unit): Option<T> {
   return `$this$register`.register(fieldName, { $this$register: OptionDsl ->
      `$this$register`.binding(`$configEntry`.asBinding())
      `$block`(`$this$register`)
      Unit.INSTANCE
   })
}
