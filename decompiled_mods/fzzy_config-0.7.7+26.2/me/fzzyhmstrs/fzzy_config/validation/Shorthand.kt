package me.fzzyhmstrs.fzzy_config.validation

import java.awt.Color
import java.util.function.BiPredicate
import me.fzzyhmstrs.fzzy_config.entry.Entry
import me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedList
import me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedSet
import me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIdentifier
import me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedTagKey
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedEnum
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedByte
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedDouble
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedFloat
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedLong
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedShort
import net.minecraft.core.Holder
import net.minecraft.core.Registry
import net.minecraft.resources.Identifier
import net.minecraft.tags.TagKey
import org.jetbrains.annotations.NotNull
import org.jetbrains.annotations.ApiStatus.Internal

public object Shorthand {
   @Internal
   @NotNull
   public final val shorthandValidationMap: Map<Class<*>, ValidatedField<*>> =
      MapsKt.mapOf(
         arrayOf(
            TuplesKt.to(Integer.class, ValidatedInt(0)),
            TuplesKt.to(java.lang.Short.class, ValidatedShort((short)0)),
            TuplesKt.to(java.lang.Byte.class, ValidatedByte((byte)0)),
            TuplesKt.to(java.lang.Long.class, ValidatedLong(0L)),
            TuplesKt.to(java.lang.Double.class, ValidatedDouble(0.0)),
            TuplesKt.to(java.lang.Float.class, ValidatedFloat(0.0F))
         )
      )

   @JvmStatic
   public fun <E : Enum<E>> E.validated(): ValidatedEnum<E> {
      return ValidatedEnum(`$this$validated`, null, 2, null)
   }

   @JvmStatic
   public fun <E : Enum<*>> Class<E>.validated(): ValidatedEnum<E> {
      val var10002: java.lang.Enum = (`$this$validated`.getEnumConstants() as Array<java.lang.Enum>)[0]
      return ValidatedEnum(var10002, null, 2, null)
   }

   @JvmStatic
   public fun Identifier.validated(): ValidatedIdentifier {
      return ValidatedIdentifier(`$this$validated`)
   }

   @JvmStatic
   public fun Color.validated(transparent: Boolean = true): ValidatedColor {
      return ValidatedColor(
         `$this$validated`.getRed(),
         `$this$validated`.getGreen(),
         `$this$validated`.getBlue(),
         if (!transparent && `$this$validated`.getAlpha() >= 255) Integer.MIN_VALUE else `$this$validated`.getAlpha()
      )
   }

   @JvmStatic
   public fun Int.validatedColor(transparent: Boolean = true): ValidatedColor {
      return validated(Color(`$this$validatedColor`), transparent)
   }

   @JvmStatic
   public fun <T : Any> List<T>.validated(handler: Entry<T, *>): ValidatedList<T> {
      return ValidatedList(`$this$validated`, handler)
   }

   @JvmStatic
   public fun List<Identifier>.validatedTag(tagKey: TagKey<*>): ValidatedList<Identifier> {
      return ValidatedList<>(`$this$validatedTag`, ValidatedIdentifier.Companion.ofTag(tagKey))
   }

   @JvmStatic
   public fun <T : Any> List<Identifier>.validatedRegistry(registry: Registry<T>): ValidatedList<Identifier> {
      return ValidatedList<>(`$this$validatedRegistry`, ValidatedIdentifier.Companion.ofRegistry(registry))
   }

   @JvmStatic
   public fun <T : Any> List<Identifier>.validatedRegistry(registry: Registry<T>, predicate: BiPredicate<Identifier, Holder<T>>): ValidatedList<Identifier> {
      return ValidatedList<>(`$this$validatedRegistry`, ValidatedIdentifier.Companion.ofRegistry(registry, predicate))
   }

   @Deprecated(message = "Make sure your list is available at Validation time! (Typically at ModInitializer call or earlier)")
   @JvmStatic
   public fun List<Identifier>.validatedList(list: List<Identifier>): ValidatedList<Identifier> {
      return ValidatedList<>(`$this$validatedList`, ValidatedIdentifier.Companion.ofList(list))
   }

   @JvmStatic
   public fun <T : Any> Set<T>.validated(handler: Entry<T, *>): ValidatedSet<T> {
      return ValidatedSet(`$this$validated`, handler)
   }

   @JvmStatic
   public fun Set<Identifier>.validatedTag(tagKey: TagKey<*>): ValidatedSet<Identifier> {
      return ValidatedSet<>(`$this$validatedTag`, ValidatedIdentifier.Companion.ofTag(tagKey))
   }

   @JvmStatic
   public fun <T : Any> Set<Identifier>.validatedRegistry(registry: Registry<T>): ValidatedSet<Identifier> {
      return ValidatedSet<>(`$this$validatedRegistry`, ValidatedIdentifier.Companion.ofRegistry(registry))
   }

   @JvmStatic
   public fun <T : Any> Set<Identifier>.validatedRegistry(registry: Registry<T>, predicate: BiPredicate<Identifier, Holder<T>>): ValidatedSet<Identifier> {
      return ValidatedSet<>(`$this$validatedRegistry`, ValidatedIdentifier.Companion.ofRegistry(registry, predicate))
   }

   @Deprecated(message = "Make sure your list is available at Validation time! (Typically at ModInitializer call or earlier)")
   @JvmStatic
   public fun Set<Identifier>.validatedList(list: List<Identifier>): ValidatedSet<Identifier> {
      return ValidatedSet<>(`$this$validatedList`, ValidatedIdentifier.Companion.ofList(list))
   }

   @Deprecated(message = "Use only for validation of a list or map.")
   @JvmStatic
   public fun TagKey<*>.validatedIds(): ValidatedIdentifier {
      return ValidatedIdentifier.Companion.ofTag(`$this$validatedIds`)
   }

   @Deprecated(message = "Use only for validation of a list or map.")
   @JvmStatic
   public fun <T : Any> TagKey<T>.validated(): ValidatedTagKey<T> {
      return ValidatedTagKey(`$this$validated`, null, 2, null)
   }

   @Deprecated(message = "Use only for validation of a list or map.")
   @JvmStatic
   public fun Registry<*>.validatedIds(): ValidatedIdentifier {
      return ValidatedIdentifier.Companion.ofRegistry(`$this$validatedIds`)
   }

   @Deprecated(message = "Use only for validation of a list or map.")
   @JvmStatic
   public fun <T : Any> Registry<T>.validatedIds(predicate: BiPredicate<Identifier, Holder<T>>): ValidatedIdentifier {
      return ValidatedIdentifier.Companion.ofRegistry(`$this$validatedIds`, predicate)
   }

   @Deprecated(message = "Use only for validation of a list or map. Make sure your list is available at Validation time! (Typically at ModInitializer call or earlier)")
   @JvmStatic
   public fun List<Identifier>.validatedIds(): ValidatedIdentifier {
      return ValidatedIdentifier.Companion.ofList(`$this$validatedIds`)
   }
}
