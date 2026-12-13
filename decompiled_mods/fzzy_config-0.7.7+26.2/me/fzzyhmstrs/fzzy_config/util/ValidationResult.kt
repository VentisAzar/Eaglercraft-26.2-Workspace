package me.fzzyhmstrs.fzzy_config.util

import com.mojang.serialization.DataResult
import java.util.ArrayList
import java.util.function.BiConsumer
import java.util.function.Consumer
import java.util.function.Function
import java.util.function.Predicate
import java.util.function.Supplier
import java.util.function.UnaryOperator
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.FC
import me.fzzyhmstrs.fzzy_config.annotations.Action
import org.slf4j.Logger
import org.slf4j.event.Level

public class ValidationResult<T> private constructor(storedVal: Any,
   errorContext: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry = ValidationResult.NonErrorEntry.INSTANCE as ValidationResult.ErrorEntry
) {
   private final val storedVal: Any
   private final val errorContext: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry

   init {
      this.storedVal = (T)storedVal
      this.errorContext = errorContext
   }

   public fun isValid(): Boolean {
      return !this.errorContext.isError()
   }

   public fun isError(): Boolean {
      return this.errorContext.isError()
   }

   public fun isCritical(): Boolean {
      return this.errorContext.isCritical()
   }

   @Deprecated(message = "Replace with logging or inspection of the underlying ErrorEntry in most situations")
   public fun getError(): String {
      return this.errorContext.getString()
   }

   @Deprecated(message = "Replace with logging or inspection of the underlying ErrorEntry in most situations")
   public fun getErrorEntry(): me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry {
      return this.errorContext
   }

   public fun <C : Any> consume(
      t: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<C>,
      c: Consumer<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<C>>
   ) {
      this.errorContext.consumeType(t, c)
   }

   public fun consume(c: Consumer<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<*>>) {
      this.errorContext.consumeAll(c)
   }

   public fun <C : Any> iterate(t: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<C>): Iterable<
         me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<C>
      > {
      return this.errorContext.iterateType(t)
   }

   public fun iterate(): Iterable<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<*>> {
      return this.errorContext.iterateAll()
   }

   public fun <C : Any> has(t: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<C>): Boolean {
      return this.errorContext.hasType(t)
   }

   public fun <C : Any> test(
      t: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<C>,
      p: Predicate<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<C>>
   ): Boolean {
      return this.errorContext.predicateType(t, p)
   }

   public fun test(p: Predicate<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<*>>) {
      this.errorContext.predicateAll(p)
   }

   public fun get(): Any {
      return this.storedVal
   }

   public fun getOrNull(): Any? {
      return if (this.isError()) null else this.get()
   }

   @Deprecated(message = "Use the new overloads that consume strings and pass the appropriate logger consumer in")
   public fun writeError(errors: List<String>) {
      if (this.isError()) {
         FC.INSTANCE.LOGGER.error(">>>>>>>>>>>>>>>")
         FC.INSTANCE.LOGGER.error(this.getError())
         FC.INSTANCE.LOGGER.error(">>>>>>>>>>>>>>>")

         for (e in errors) {
            FC.INSTANCE.LOGGER.error(e)
         }

         FC.INSTANCE.LOGGER.error(">>>>>>>>>>>>>>>")
      }
   }

   @Deprecated(message = "Use the new overloads that consume strings and pass the appropriate logger consumer in")
   public fun writeWarning(errors: List<String>) {
      if (this.isError()) {
         FC.INSTANCE.LOGGER.warn(">>>>>>>>>>>>>>>")
         FC.INSTANCE.LOGGER.warn(this.getError())
         FC.INSTANCE.LOGGER.warn(">>>>>>>>>>>>>>>")

         for (e in errors) {
            FC.INSTANCE.LOGGER.warn(e)
         }

         FC.INSTANCE.LOGGER.warn(">>>>>>>>>>>>>>>")
      }
   }

   @JvmOverloads
   public fun log(writer: BiConsumer<String, Throwable?> = ValidationResult.ErrorEntry.Companion.ENTRY_WARN_LOGGER): ValidationResult<Any> {
      if (this.isValid()) {
         return this
      } else {
         writer.accept(">>>>>>>>>>>>>>>", null)
         this.errorContext.log(writer)
         writer.accept(">>>>>>>>>>>>>>>", null)
         return this
      }
   }

   @JvmOverloads
   public fun logPlain(writer: BiConsumer<String, Throwable?> = ValidationResult.ErrorEntry.Companion.ENTRY_WARN_LOGGER): ValidationResult<Any> {
      if (this.isValid()) {
         return this
      } else {
         this.errorContext.log(writer)
         return this
      }
   }

   public override fun toString(): String {
      return "ValidationResult(${if (this.isError()) (if (this.isCritical()) "critical error" else "error") else "success"}:${this.storedVal})"
   }

   @JvmOverloads
   fun log(): ValidationResult<T> {
      log$default(this, null, 1, null)
   }

   @JvmOverloads
   fun logPlain(): ValidationResult<T> {
      logPlain$default(this, null, 1, null)
   }

   public companion object {
      public fun <T> success(storedVal: T): ValidationResult<T> {
         return ValidationResult<>(storedVal, null, 2, null)
      }

      @Deprecated(message = "Plain error strings are deprecated but acceptable. Most of the time passing in ErrorContext is preferred")
      public fun <T> error(storedVal: T, error: String): ValidationResult<T> {
         return ValidationResult<>(storedVal, ValidationResult.ErrorEntry.Companion.basic(error), null)
      }

      public fun <T> error(storedVal: T, errorEntry: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry): ValidationResult<T> {
         return ValidationResult<>(storedVal, errorEntry, null)
      }

      public fun <T, C : Any> error(
         storedVal: T,
         type: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<C>,
         builder: UnaryOperator<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Builder<C>>
      ): ValidationResult<T> {
         return ValidationResult<>(storedVal, builder.apply(ValidationResult.ErrorEntry.Builder(type)).build(), null)
      }

      @JvmOverloads
      public fun <T> error(storedVal: T, type: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<String>, error: String, e: Throwable? = null): ValidationResult<
            T
         > {
         return ValidationResult<>(storedVal, ValidationResult.ErrorEntry.Builder<java.lang.String>(type).content(error).exception(e).build(), null)
      }

      @Deprecated(message = "Plain error strings are deprecated but acceptable. Most of the time passing in ErrorContext is preferred")
      public fun <T> predicated(storedVal: T, valid: Boolean, error: String): ValidationResult<T> {
         return if (valid)
            ValidationResult<>(storedVal, null, 2, null)
            else
            ValidationResult<>(storedVal, ValidationResult.ErrorEntry.Companion.basic(error), null)
         }

      @Deprecated(message = "Plain error strings are deprecated but acceptable. Most of the time passing in ErrorContext is preferred")
      public fun <T> predicated(storedVal: T, valid: Boolean, error: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry): ValidationResult<T> {
         return if (valid) ValidationResult<>(storedVal, null, 2, null) else ValidationResult<>(storedVal, error, null)
      }

      @Deprecated(message = "Plain error strings are deprecated but acceptable. Most of the time passing in ErrorContext is preferred")
      public fun <T> predicated(storedVal: T, valid: Boolean, error: Supplier<String>): ValidationResult<T> {
         val var10000: ValidationResult
         if (valid) {
            var10000 = ValidationResult(storedVal, null, 2, null)
         } else {
            val var10003: ValidationResult.ErrorEntry.Companion = ValidationResult.ErrorEntry.Companion
            val var10004: Any = error.get()
            var10000 = ValidationResult(storedVal, var10003.basic(var10004 as java.lang.String), null)
         }

         return var10000
      }

      public fun <T, C : Any> predicated(
         storedVal: T,
         valid: Boolean,
         type: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<C>,
         builder: UnaryOperator<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Builder<C>>
      ): ValidationResult<T> {
         return if (valid)
            ValidationResult<>(storedVal, null, 2, null)
            else
            ValidationResult<>(storedVal, builder.apply(ValidationResult.ErrorEntry.Builder(type)).build(), null)
         }

      public fun <T, C : Any> predicated(
         storedVal: T,
         valid: Predicate<T>,
         type: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<C>,
         builder: UnaryOperator<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Builder<C>>
      ): ValidationResult<T> {
         return if (valid.test(storedVal))
            ValidationResult<>(storedVal, null, 2, null)
            else
            ValidationResult<>(storedVal, builder.apply(ValidationResult.ErrorEntry.Builder(type)).build(), null)
         }

      public fun <T> ofMutable(storedVal: T, mutable: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Mutable): ValidationResult<T> {
         return ValidationResult<>(storedVal, mutable.entry, null)
      }

      public fun <T> mapDataResult(result: DataResult<T>, fallback: T): ValidationResult<T> {
         val var10000: Any = result.mapOrElse({ p0: Any ->
            `$tmp0`(p0) as ValidationResult
         }, { p0: Any ->
            `$tmp0`(p0) as ValidationResult
         })
         return var10000 as ValidationResult<T>
      }

      public fun <T> mapDataResult(result: DataResult<T>): ValidationResult<T?> {
         val var10000: Any = result.mapOrElse({ p0: Any ->
            `$tmp0`(p0) as ValidationResult
         }, { p0: Any ->
            `$tmp0`(p0) as ValidationResult
         })
         return var10000 as ValidationResult<T>
      }

      public fun createMutable(header: String = ""): me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Mutable {
         return ValidationResult.ErrorEntry.Companion.empty(header).mutable()
      }

      public fun <T> ValidationResult<*>.wrap(newVal: T): ValidationResult<T> {
         return ValidationResult<>(newVal, `$this$wrap`.errorContext, null)
      }

      @Deprecated(message = "Plain error strings are deprecated but acceptable. Most of the time passing in ErrorContext is preferred")
      public fun <T> ValidationResult<T>.also(newTest: Boolean, error: String): ValidationResult<T> {
         return if (!newTest)
            this.error(`$this$also`.storedVal, `$this$also`.errorContext.addError(ValidationResult.ErrorEntry.Companion.basic(error)))
            else
            `$this$also`
         }

      public fun <T, C : Any> ValidationResult<T>.also(
         newTest: Boolean,
         type: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<C>,
         builder: UnaryOperator<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Builder<C>>
      ): ValidationResult<T> {
         return if (!newTest)
            this.error(`$this$also`.storedVal, `$this$also`.errorContext.addError(builder.apply(ValidationResult.ErrorEntry.Builder(type)).build()))
            else
            `$this$also`
         }

      public fun <T> ValidationResult<T>.also(
         newTest: Boolean,
         type: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<String>,
         error: String,
         e: Throwable? = null
      ): ValidationResult<T> {
         return if (!newTest)
            this.error(
               `$this$also`.storedVal,
               `$this$also`.errorContext.addError(ValidationResult.ErrorEntry.Builder<java.lang.String>(type).content(error).exception(e).build())
            )
            else
            `$this$also`
         }

      @Deprecated(message = "Errors should be reported with log or the overload that takes a biConsumer")
      public fun <T> ValidationResult<T>.report(errorBuilder: MutableList<String>): ValidationResult<T> {
         `$this$report`.errorContext.log({ s: java.lang.String, var2: java.lang.Throwable ->
            `$errorBuilder`.add(s)
         })
         return `$this$report`
      }

      @Deprecated(message = "Errors should be reported with log or the overload that takes a biConsumer")
      public fun <T> ValidationResult<T>.report(errorReporter: Consumer<String>): ValidationResult<T> {
         `$this$report`.errorContext.log({ s: java.lang.String, var2: java.lang.Throwable ->
            `$errorReporter`.accept(s)
         })
         return `$this$report`
      }

      public fun <T> ValidationResult<T>.reportTo(errorReporter: BiConsumer<String, Throwable?>): ValidationResult<T> {
         if (!`$this$reportTo`.errorContext.isError()) {
            return `$this$reportTo`
         } else {
            `$this$reportTo`.errorContext.log(errorReporter)
            return `$this$reportTo`
         }
      }

      public fun <T> ValidationResult<T>.attachTo(mutable: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Mutable): ValidationResult<T> {
         mutable.addError(`$this$attachTo`)
         return `$this$attachTo`
      }

      public fun <N, T> ValidationResult<T>.map(to: Function<T, out N>): ValidationResult<N> {
         return ValidationResult(to.apply(`$this$map`.storedVal), `$this$map`.errorContext, null)
      }

      public fun <N, T> ValidationResult<T>.inmap(to: Function<ValidationResult<T>, out N>): ValidationResult<N> {
         return ValidationResult(to.apply(`$this$inmap`), `$this$inmap`.errorContext, null)
      }

      public fun <N, T> ValidationResult<T>.outmap(to: Function<T, ValidationResult<out N>>): ValidationResult<N> {
         val var10000: Any = to.apply(`$this$outmap`.storedVal)
         return ValidationResult((var10000 as ValidationResult).get(), `$this$outmap`.errorContext.addError((var10000 as ValidationResult).errorContext), null)
      }

      public fun <N, T> ValidationResult<T>.bimap(to: Function<ValidationResult<T>, ValidationResult<out N>>): ValidationResult<N> {
         val var10000: Any = to.apply(`$this$bimap`)
         return ValidationResult((var10000 as ValidationResult).get(), (var10000 as ValidationResult).errorContext.addError(`$this$bimap`.errorContext), null)
      }

      @JvmOverloads
      fun <T> error(storedVal: T, type: ValidationResult.ErrorEntry.Type<java.lang.String>, error: java.lang.String): ValidationResult<T> {
         error$default(this, storedVal, type, error, null, 8, null)
      }
   }

   @SourceDebugExtension(["SMAP\nValidationResult.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ValidationResult.kt\nme/fzzyhmstrs/fzzy_config/util/ValidationResult$CompoundErrorEntry\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,1501:1\n1786#2,3:1502\n1807#2,3:1505\n1807#2,3:1508\n1807#2,3:1511\n1391#2:1514\n1480#2,5:1515\n1391#2:1520\n1480#2,5:1521\n1807#2,3:1526\n1807#2,3:1529\n1807#2,3:1532\n*S KotlinDebug\n*F\n+ 1 ValidationResult.kt\nme/fzzyhmstrs/fzzy_config/util/ValidationResult$CompoundErrorEntry\n*L\n1407#1:1502,3\n1411#1:1505,3\n1414#1:1508,3\n1418#1:1511,3\n1443#1:1514\n1443#1:1515,5\n1446#1:1520\n1446#1:1521,5\n1449#1:1526,3\n1452#1:1529,3\n1456#1:1532,3\n*E\n"])
   private class CompoundErrorEntry(headerEntry: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry,
         children: MutableList<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry>
      ) :
      ValidationResult.ErrorEntry {
      private final val headerEntry: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry
      private final val children: MutableList<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry>

      init {
         this.headerEntry = headerEntry
         this.children = children
      }

      public constructor(headerEntry: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry,
         childEntry: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry
      ) : this(headerEntry, CollectionsKt.mutableListOf(arrayOf(childEntry)))
      public override fun isEmpty(): Boolean {
         if (this.headerEntry.isEmpty()) {
            val `$this$all$iv`: java.lang.Iterable = this.children
            var var10000: Boolean
            if (this.children is java.util.Collection && this.children.isEmpty()) {
               var10000 = true
            } else {
               val var3: java.util.Iterator = `$this$all$iv`.iterator()

               while (true) {
                  if (!var3.hasNext()) {
                     var10000 = true
                     break
                  }

                  if (!(var3.next() as ValidationResult.ErrorEntry).isEmpty()) {
                     var10000 = false
                     break
                  }
               }
            }

            if (var10000) {
               return true
            }
         }

         return false
      }

      public override fun isError(): Boolean {
         if (!this.headerEntry.isError()) {
            val `$this$any$iv`: java.lang.Iterable = this.children
            var var10000: Boolean
            if (this.children is java.util.Collection && this.children.isEmpty()) {
               var10000 = false
            } else {
               val var3: java.util.Iterator = `$this$any$iv`.iterator()

               while (true) {
                  if (!var3.hasNext()) {
                     var10000 = false
                     break
                  }

                  if ((var3.next() as ValidationResult.ErrorEntry).isError()) {
                     var10000 = true
                     break
                  }
               }
            }

            if (!var10000) {
               return false
            }
         }

         return true
      }

      public override fun isCritical(): Boolean {
         if (!this.headerEntry.isCritical()) {
            val `$this$any$iv`: java.lang.Iterable = this.children
            var var10000: Boolean
            if (this.children is java.util.Collection && this.children.isEmpty()) {
               var10000 = false
            } else {
               val var3: java.util.Iterator = `$this$any$iv`.iterator()

               while (true) {
                  if (!var3.hasNext()) {
                     var10000 = false
                     break
                  }

                  if ((var3.next() as ValidationResult.ErrorEntry).isCritical()) {
                     var10000 = true
                     break
                  }
               }
            }

            if (!var10000) {
               return false
            }
         }

         return true
      }

      public override fun isLoggable(): Boolean {
         val `$this$any$iv`: java.lang.Iterable = this.children
         var var10000: Boolean
         if (this.children is java.util.Collection && this.children.isEmpty()) {
            var10000 = false
         } else {
            val var3: java.util.Iterator = `$this$any$iv`.iterator()

            while (true) {
               if (!var3.hasNext()) {
                  var10000 = false
                  break
               }

               if ((var3.next() as ValidationResult.ErrorEntry).isLoggable()) {
                  var10000 = true
                  break
               }
            }
         }

         return var10000
      }

      public override fun addError(other: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry): me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry {
         if (!other.isEmpty()) {
            this.children.add(other)
         }

         return this
      }

      public override fun <C : Any> addError(
         type: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<C>,
         builder: UnaryOperator<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Builder<C>>
      ): me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry {
         return this.addError(builder.apply(ValidationResult.ErrorEntry.Builder(type)).build())
      }

      public override fun <C : Any> consumeType(
         t: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<C>,
         c: Consumer<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<C>>
      ) {
         this.headerEntry.consumeType(t, c)

         for (entry in this.children) {
            entry.consumeType(t, c)
         }
      }

      public override fun consumeAll(c: Consumer<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<*>>) {
         this.headerEntry.consumeAll(c)

         for (entry in this.children) {
            entry.consumeAll(c)
         }
      }

      public override fun <C : Any> iterateType(t: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<C>): Iterable<
            me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<C>
         > {
         val `$this$flatMapTo$iv$iv`: java.lang.Iterable = CollectionsKt.listOf(this.headerEntry)
         var `destination$iv$iv`: java.util.Collection = ArrayList()

         for (`element$iv$iv` in `$this$flatMapTo$iv$iv`) {
            CollectionsKt.addAll(`destination$iv$iv`, (`element$iv$iv` as ValidationResult.ErrorEntry).iterateType(t))
         }

         val var10000: java.util.Collection = `destination$iv$iv` as java.util.List
         val var12: java.lang.Iterable = this.children
         `destination$iv$iv` = ArrayList()

         for (var18 in var12) {
            CollectionsKt.addAll(`destination$iv$iv`, (var18 as ValidationResult.ErrorEntry).iterateType(t))
         }

         return CollectionsKt.plus(var10000, `destination$iv$iv` as java.util.List)
      }

      public override fun iterateAll(): Iterable<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<*>> {
         val `$this$flatMapTo$iv$iv`: java.lang.Iterable = CollectionsKt.listOf(this.headerEntry)
         var `destination$iv$iv`: java.util.Collection = ArrayList()

         for (`element$iv$iv` in `$this$flatMapTo$iv$iv`) {
            CollectionsKt.addAll(`destination$iv$iv`, (`element$iv$iv` as ValidationResult.ErrorEntry).iterateAll())
         }

         val var10000: java.util.Collection = `destination$iv$iv` as java.util.List
         val var11: java.lang.Iterable = this.children
         `destination$iv$iv` = ArrayList()

         for (var17 in var11) {
            CollectionsKt.addAll(`destination$iv$iv`, (var17 as ValidationResult.ErrorEntry).iterateAll())
         }

         return CollectionsKt.plus(var10000, `destination$iv$iv` as java.util.List)
      }

      public override fun <C : Any> hasType(t: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<C>): Boolean {
         val `$this$any$iv`: java.lang.Iterable = this.children
         var var10000: Boolean
         if (this.children is java.util.Collection && this.children.isEmpty()) {
            var10000 = false
         } else {
            val var4: java.util.Iterator = `$this$any$iv`.iterator()

            while (true) {
               if (!var4.hasNext()) {
                  var10000 = false
                  break
               }

               if ((var4.next() as ValidationResult.ErrorEntry).hasType(t)) {
                  var10000 = true
                  break
               }
            }
         }

         return var10000 || this.headerEntry.hasType(t)
      }

      public override fun <C : Any> predicateType(
         t: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<C>,
         p: Predicate<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<C>>
      ): Boolean {
         val `$this$any$iv`: java.lang.Iterable = this.children
         var var10000: Boolean
         if (this.children is java.util.Collection && this.children.isEmpty()) {
            var10000 = false
         } else {
            val var5: java.util.Iterator = `$this$any$iv`.iterator()

            while (true) {
               if (!var5.hasNext()) {
                  var10000 = false
                  break
               }

               if ((var5.next() as ValidationResult.ErrorEntry).predicateType(t, p)) {
                  var10000 = true
                  break
               }
            }
         }

         return var10000 || this.headerEntry.predicateType(t, p)
      }

      public override fun predicateAll(p: Predicate<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<*>>): Boolean {
         val `$this$any$iv`: java.lang.Iterable = this.children
         var var10000: Boolean
         if (this.children is java.util.Collection && this.children.isEmpty()) {
            var10000 = false
         } else {
            val var4: java.util.Iterator = `$this$any$iv`.iterator()

            while (true) {
               if (!var4.hasNext()) {
                  var10000 = false
                  break
               }

               if ((var4.next() as ValidationResult.ErrorEntry).predicateAll(p)) {
                  var10000 = true
                  break
               }
            }
         }

         return var10000 || this.headerEntry.predicateAll(p)
      }

      public override fun getString(): String {
         val list: java.util.List = ArrayList()
         list.add(this.headerEntry.getString())

         for (entry in this.children) {
            if (entry.isLoggable()) {
               list.add(entry.getString())
            }
         }

         return CollectionsKt.joinToString$default(list, " ", null, null, 0, null, null, 62, null)
      }

      public override fun getPlainString(): String {
         val list: java.util.List = ArrayList()
         list.add(this.headerEntry.getPlainString())

         for (entry in this.children) {
            if (entry.isLoggable()) {
               list.add(entry.getPlainString())
            }
         }

         return CollectionsKt.joinToString$default(list, " ", null, null, 0, null, null, 62, null)
      }

      public override fun log(writer: BiConsumer<String, Throwable?>) {
         this.headerEntry.log(writer)
         if (!this.children.isEmpty()) {
            val consumer: BiConsumer = { str: java.lang.String, e: java.lang.Throwable ->
               `$writer`.accept("  $str", e)
            }

            for (entry in this.children) {
               entry.log(consumer)
            }
         }
      }

      public override fun logPlain(writer: BiConsumer<String, Throwable?>) {
         this.headerEntry.logPlain(writer)
         if (!this.children.isEmpty()) {
            val consumer: BiConsumer = { str: java.lang.String, e: java.lang.Throwable ->
               `$writer`.accept("  $str", e)
            }

            for (entry in this.children) {
               entry.logPlain(consumer)
            }
         }
      }

      public override fun toString(): String {
         return "Compound Error Entry - Header[${this.headerEntry}] Children[${this.children.size()}]"
      }
   }

   @SourceDebugExtension(["SMAP\nValidationResult.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ValidationResult.kt\nme/fzzyhmstrs/fzzy_config/util/ValidationResult$EmptyErrorEntry\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,1501:1\n1#2:1502\n*E\n"])
   private class EmptyErrorEntry(header: String = "") : ValidationResult.ErrorEntry {
      private final val header: String

      init {
         this.header = header
      }

      public override fun isError(): Boolean {
         return false
      }

      public override fun isEmpty(): Boolean {
         return true
      }

      public override fun isCritical(): Boolean {
         return false
      }

      public override fun isLoggable(): Boolean {
         return this.header.length() > 0
      }

      public override fun addError(other: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry): me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry {
         return if (other.isEmpty()) this else (if (this.header.length() == 0) other else ValidationResult.CompoundErrorEntry(this, other))
      }

      public override fun <C : Any> addError(
         type: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<C>,
         builder: UnaryOperator<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Builder<C>>
      ): me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry {
         return if (this.header.length() == 0)
            builder.apply(ValidationResult.ErrorEntry.Builder(type)).build()
            else
            ValidationResult.CompoundErrorEntry(this, builder.apply(ValidationResult.ErrorEntry.Builder(type)).build())
         }

      public override fun <C : Any> consumeType(
         t: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<C>,
         c: Consumer<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<C>>
      ) {
      }

      public override fun consumeAll(c: Consumer<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<*>>) {
      }

      public override fun <C : Any> iterateType(t: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<C>): Iterable<
            me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<C>
         > {
         return CollectionsKt.emptyList()
      }

      public override fun iterateAll(): Iterable<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<*>> {
         return CollectionsKt.emptyList()
      }

      public override fun <C : Any> hasType(t: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<C>): Boolean {
         return false
      }

      public override fun <C : Any> predicateType(
         t: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<C>,
         p: Predicate<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<C>>
      ): Boolean {
         return false
      }

      public override fun predicateAll(p: Predicate<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<*>>): Boolean {
         return false
      }

      public override fun getString(): String {
         val var1: java.lang.CharSequence = this.header
         return (if (this.header.length() == 0) "Empty Error" else var1) as java.lang.String
      }

      public override fun getPlainString(): String {
         val var1: java.lang.CharSequence = this.header
         return (if (this.header.length() == 0) "Empty Error" else var1) as java.lang.String
      }

      public override fun toString(): String {
         return if (this.header.length() > 0) "Empty Error Entry: ${this.header}" else "Empty Error Entry"
      }

      fun EmptyErrorEntry() {
         this(null, 1, null)
      }
   }

   public sealed interface ErrorEntry {
      @JvmStatic
      ValidationResult.ErrorEntry.Companion Companion = ValidationResult.ErrorEntry.Companion.$$INSTANCE;

      public abstract fun isError(): Boolean {
      }

      public open fun isEmpty(): Boolean {
         return false
      }

      public abstract fun isCritical(): Boolean {
      }

      public abstract fun isLoggable(): Boolean {
      }

      public abstract fun addError(other: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry): me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry {
      }

      public abstract fun <C : Any> addError(
         type: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<C>,
         builder: UnaryOperator<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Builder<C>>
      ): me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry {
      }

      public open fun addError(builder: UnaryOperator<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Builder<String>>): me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry {
         return this.addError(ValidationResult.Errors.INSTANCE.BASIC, builder)
      }

      public abstract fun <C : Any> consumeType(
         t: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<C>,
         c: Consumer<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<C>>
      ) {
      }

      public abstract fun consumeAll(c: Consumer<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<*>>) {
      }

      public abstract fun <C : Any> hasType(t: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<C>): Boolean {
      }

      public abstract fun <C : Any> predicateType(
         t: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<C>,
         p: Predicate<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<C>>
      ): Boolean {
      }

      public abstract fun predicateAll(p: Predicate<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<*>>): Boolean {
      }

      public abstract fun <C : Any> iterateType(t: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<C>): Iterable<
            me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<C>
         > {
      }

      public abstract fun iterateAll(): Iterable<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<*>> {
      }

      public abstract fun getString(): String {
      }

      public abstract fun getPlainString(): String {
      }

      public open fun log(writer: BiConsumer<String, Throwable?>) {
         if (this.isLoggable()) {
            writer.accept(this.getString(), null)
         }
      }

      public open fun logPlain(writer: BiConsumer<String, Throwable?>) {
         writer.accept(this.getPlainString(), null)
      }

      public open fun mutable(): me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Mutable {
         return ValidationResult.ErrorEntry.Mutable(this)
      }

      public class Builder<C> internal constructor(type: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<Any>) {
         private final val type: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<Any>
         private final var header: String
         private final var content: Any?
         private final var e: Throwable?
         private final var msg: String
         private final var children: MutableList<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry>

         init {
            this.type = type
            this.header = ""
            this.msg = ""
            this.children = ArrayList<>()
         }

         public fun header(header: String): me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Builder<Any> {
            this.header = header
            return this
         }

         public fun content(content: Any): me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Builder<Any> {
            this.content = (C)content
            return this
         }

         public fun exception(e: Throwable?): me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Builder<Any> {
            this.e = e
            return this
         }

         public fun message(msg: String): me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Builder<Any> {
            this.msg = msg
            return this
         }

         public fun addError(child: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry): me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Builder<
               Any
            > {
            this.children.add(child)
            return this
         }

         public fun addError(child: ValidationResult<*>): me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Builder<Any> {
            this.children.add(child.getErrorEntry())
            return this
         }

         public fun build(): me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry {
            val var10000: ValidationResult.ErrorEntry
            if (this.content == null) {
               if (this.msg.length() > 0 && this.type.isString) {
                  FC.INSTANCE.DEVLOG.warn("String-type ErrorEntry built with message() instead of content()")
                  val var6: ValidationResult.ErrorEntry.Type = this.type
                  val entry: ValidationResult.ErrorEntry = ValidationResult.ErrorEntry.Type.create$fzzy_config$default(var6, this.msg, this.e, null, 4, null)
                  var10000 = if (this.header.length() > 0) ValidationResult.EmptyErrorEntry(this.header).addError(entry) else entry
               } else {
                  var10000 = ValidationResult.EmptyErrorEntry(this.header)
               }
            } else {
               val var7: ValidationResult.ErrorEntry.Type = this.type
               val var10001: Any = this.content
               val var4: ValidationResult.ErrorEntry = var7.create$fzzy_config(var10001, this.e, this.msg)
               var10000 = if (this.header.length() > 0) ValidationResult.EmptyErrorEntry(this.header).addError(var4) else var4
            }

            var entry: ValidationResult.ErrorEntry = var10000

            for (child in this.children) {
               entry = entry.addError(child)
            }

            return entry
         }
      }

      public companion object {
         public final val LOGGER: Consumer<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<*>> =
            createLogger$default($$INSTANCE, FC.INSTANCE.LOGGER, null, false, 6, null)
            public final val ENTRY_ERROR_LOGGER: BiConsumer<String, Throwable?> = $$INSTANCE.createEntryLogger(FC.INSTANCE.LOGGER, Level.ERROR)
         public final val ENTRY_WARN_LOGGER: BiConsumer<String, Throwable?> = createEntryLogger$default($$INSTANCE, FC.INSTANCE.LOGGER, null, 2, null)
         public final val ENTRY_INFO_LOGGER: BiConsumer<String, Throwable?> = $$INSTANCE.createEntryLogger(FC.INSTANCE.LOGGER, Level.INFO)

         public fun createLogger(logger: Logger, level: Level = Level.WARN, errorsOnly: Boolean = false): Consumer<
               me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<*>
            > {
            return { e: ValidationResult.ErrorEntry.Entry ->
               if (`$errorsOnly` && e.type.isError || !`$errorsOnly`) {
                  e.log(`$entryConsumer`)
               }
            }
         }

         public fun createEntryLogger(logger: Logger, level: Level = Level.WARN): BiConsumer<String, Throwable?> {
            var var10000: BiConsumer
            when (ValidationResult.ErrorEntry.Companion.WhenMappings.$EnumSwitchMapping$0[level.ordinal()]) {
               1 -> {
                  var10000 = { s: java.lang.String, e: java.lang.Throwable ->
                     if (e != null) {
                        `$logger`.error(s, e)
                     } else {
                        `$logger`.error(s)
                     }
                  }
               }
               2 -> {
                  var10000 = { s: java.lang.String, e: java.lang.Throwable ->
                     if (e != null) {
                        `$logger`.warn(s, e)
                     } else {
                        `$logger`.warn(s)
                     }
                  }
               }
               3 -> {
                  var10000 = { s: java.lang.String, e: java.lang.Throwable ->
                     if (e != null) {
                        `$logger`.info(s, e)
                     } else {
                        `$logger`.info(s)
                     }
                  }
               }
               4 -> {
                  var10000 = { s: java.lang.String, e: java.lang.Throwable ->
                     if (e != null) {
                        `$logger`.debug(s, e)
                     } else {
                        `$logger`.debug(s)
                     }
                  }
               }
               5 -> {
                  var10000 = { s: java.lang.String, e: java.lang.Throwable ->
                     if (e != null) {
                        `$logger`.trace(s, e)
                     } else {
                        `$logger`.trace(s)
                     }
                  }
               }
               else -> throw NoWhenBranchMatchedException()
            }

            return var10000
         }

         public fun empty(header: String = ""): me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry {
            return ValidationResult.EmptyErrorEntry(header)
         }

         public fun basic(error: String): me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry {
            return ValidationResult.SingleErrorEntry(ValidationResult.Errors.INSTANCE.BASIC, error, null, null, 12, null)
         }

         public fun <C : Any> builder(type: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<C>): me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Builder<
               C
            > {
            return ValidationResult.ErrorEntry.Builder(type)
         }

         public fun builder(): me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Builder<String> {
            return ValidationResult.ErrorEntry.Builder<>(ValidationResult.Errors.INSTANCE.BASIC)
         }
      }

      public sealed interface Entry<C> {
         public val type: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<Any>

         public val content: Any

         public val e: Throwable?

         public abstract fun log(writer: BiConsumer<String, Throwable?>) {
         }
      }

      public class Mutable(entry: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry) {
         internal final var entry: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry

         init {
            this.entry = entry
         }

         public fun addError(result: ValidationResult<*>): me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Mutable {
            if (!result.isValid()) {
               this.entry = this.entry.addError(result.getErrorEntry())
            }

            return this
         }

         public fun addError(other: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry): me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Mutable {
            this.entry = this.entry.addError(other)
            return this
         }

         public fun addError(other: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Mutable): me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Mutable {
            this.entry = this.entry.addError(other.entry)
            return this
         }

         public fun <C : Any> addError(
            type: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<C>,
            builder: UnaryOperator<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Builder<C>>
         ): me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Mutable {
            this.entry = this.entry.addError(type, builder)
            return this
         }

         public fun addError(builder: UnaryOperator<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Builder<String>>): me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Mutable {
            return this.addError(ValidationResult.Errors.INSTANCE.BASIC, builder)
         }

         public fun addError(type: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<String>, error: String, e: Throwable? = null): me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Mutable {
            this.entry = this.entry.addError(ValidationResult.ErrorEntry.Builder<java.lang.String>(type).content(error).exception(e).build())
            return this
         }

         public fun <T> report(value: T, type: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<String>, error: String, e: Throwable? = null): T {
            this.entry = this.entry.addError(ValidationResult.ErrorEntry.Builder<java.lang.String>(type).content(error).exception(e).build())
            return (T)value
         }
      }

      public class Type<C>(name: String, isString: Boolean = true, isLoggable: Boolean = true, isError: Boolean = true) {
         public final val name: String
         public final val isString: Boolean
         public final val isLoggable: Boolean
         public final val isError: Boolean

         init {
            this.name = name
            this.isString = isString
            this.isLoggable = isLoggable
            this.isError = isError
         }

         internal fun create(content: Any, e: Throwable?, msg: String = ...): me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry {
            return ValidationResult.SingleErrorEntry<>(this, (C)content, e, msg)
         }

         public override fun toString(): String {
            return "Type: ${this.name}"
         }
      }
   }

   public object Errors {
      public final val BASIC: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<String> =
         ValidationResult.ErrorEntry.Type("Error", false, false, false, 14, null)
         public final val PARSE: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<String> =
         ValidationResult.ErrorEntry.Type("Parsing Error", false, false, false, 14, null)
         public final val SERIALIZATION: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<String> =
         ValidationResult.ErrorEntry.Type("Serialization Error", false, false, false, 14, null)
         public final val DESERIALIZATION: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<String> =
         ValidationResult.ErrorEntry.Type("Deserialization Error", false, false, false, 14, null)
         public final val OUT_OF_BOUNDS: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<String> =
         ValidationResult.ErrorEntry.Type("Value(s) Out of Bounds", false, false, false, 14, null)
         public final val INVALID: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<String> =
         ValidationResult.ErrorEntry.Type("Value(s) Invalid", false, false, false, 14, null)
         public final val FILE_STRUCTURE: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<String> =
         ValidationResult.ErrorEntry.Type("File Structure Problem", false, false, false, 14, null)
         public final val RESTART: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<Action> =
         ValidationResult.ErrorEntry.Type("Restart Required", false, true, false)
         public final val ACTION: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<Action> =
         ValidationResult.ErrorEntry.Type("Action Required", false, false, false)
         public final val VERSION: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<Int> =
         ValidationResult.ErrorEntry.Type("Version Number", false, false, false)
         public final val ACCESS_VIOLATION: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<String> =
         ValidationResult.ErrorEntry.Type("Access Violation", false, false, false, 14, null)
         public final val CHANGED: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<Unit> =
         ValidationResult.ErrorEntry.Type("Value Changed", false, false, false)
      }

   private data object NonErrorEntry : ValidationResult.ErrorEntry {
      public override fun isError(): Boolean {
         return false
      }

      public override fun isEmpty(): Boolean {
         return true
      }

      public override fun isCritical(): Boolean {
         return false
      }

      public override fun isLoggable(): Boolean {
         return false
      }

      public override fun addError(other: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry): me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry {
         return other
      }

      public override fun <C : Any> addError(
         type: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<C>,
         builder: UnaryOperator<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Builder<C>>
      ): me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry {
         return builder.apply(ValidationResult.ErrorEntry.Builder(type)).build()
      }

      public override fun <C : Any> consumeType(
         t: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<C>,
         c: Consumer<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<C>>
      ) {
      }

      public override fun consumeAll(c: Consumer<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<*>>) {
      }

      public override fun <C : Any> iterateType(t: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<C>): Iterable<
            me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<C>
         > {
         return CollectionsKt.emptyList()
      }

      public override fun iterateAll(): Iterable<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<*>> {
         return CollectionsKt.emptyList()
      }

      public override fun <C : Any> hasType(t: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<C>): Boolean {
         return false
      }

      public override fun <C : Any> predicateType(
         t: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<C>,
         p: Predicate<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<C>>
      ): Boolean {
         return false
      }

      public override fun predicateAll(p: Predicate<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<*>>): Boolean {
         return false
      }

      public override fun getString(): String {
         return "No Error"
      }

      public override fun getPlainString(): String {
         return "No Error"
      }

      public override fun toString(): String {
         return "Non-Error Entry"
      }

      public override fun hashCode(): Int {
         return 1310461773
      }

      public override operator fun equals(other: Any?): Boolean {
         return this === other || other is ValidationResult.NonErrorEntry
      }
   }

   @SourceDebugExtension(["SMAP\nValidationResult.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ValidationResult.kt\nme/fzzyhmstrs/fzzy_config/util/ValidationResult$SingleErrorEntry\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 3 fzzy_config.kt\nme/fzzyhmstrs/fzzy_config/Fzzy_configKt\n*L\n1#1,1501:1\n1#2:1502\n27#3:1503\n27#3:1504\n*S KotlinDebug\n*F\n+ 1 ValidationResult.kt\nme/fzzyhmstrs/fzzy_config/util/ValidationResult$SingleErrorEntry\n*L\n1364#1:1503\n1374#1:1504\n*E\n"])
   private class SingleErrorEntry<T>(type: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<Any>,
         content: Any,
         e: Throwable? = null,
         msg: String = ""
      ) :
      ValidationResult.ErrorEntry,
      ValidationResult.ErrorEntry.Entry<T> {
      public open val type: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<Any>
      public open val content: Any
      public open val e: Throwable?
      private final val msg: String

      init {
         this.type = type
         this.content = (T)content
         this.e = e
         this.msg = msg
      }

      public override fun isError(): Boolean {
         return this.type.isError
      }

      public override fun isCritical(): Boolean {
         return this.e != null
      }

      public override fun isLoggable(): Boolean {
         return this.type.isLoggable
      }

      public override fun addError(other: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry): me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry {
         return if (other.isEmpty()) this else ValidationResult.CompoundErrorEntry(this, other)
      }

      public override fun <C : Any> addError(
         type: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<C>,
         builder: UnaryOperator<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Builder<C>>
      ): me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry {
         return ValidationResult.CompoundErrorEntry(this, builder.apply(ValidationResult.ErrorEntry.Builder(type)).build())
      }

      public override fun <C : Any> consumeType(
         t: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<C>,
         c: Consumer<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<C>>
      ) {
         if (t == this.type) {
            val var10000: ValidationResult.ErrorEntry.Entry = this as? ValidationResult.ErrorEntry.Entry
            if ((this as? ValidationResult.ErrorEntry.Entry) != null) {
               c.accept(var10000)
            }
         }
      }

      public override fun consumeAll(c: Consumer<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<*>>) {
         c.accept(this)
      }

      public override fun <C : Any> iterateType(t: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<C>): Iterable<
            me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<C>
         > {
         val var10000: java.lang.Iterable
         if (!(t == this.type)) {
            var10000 = CollectionsKt.emptyList()
         } else {
            val `$this$cast$iv`: Any = CollectionsKt.listOf(this)
            if (`$this$cast$iv` == null) {
               throw NullPointerException(
                  "null cannot be cast to non-null type kotlin.collections.Iterable<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<C>>"
               )
            }

            var10000 = `$this$cast$iv` as java.lang.Iterable
         }

         return var10000
      }

      public override fun iterateAll(): Iterable<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<*>> {
         return CollectionsKt.listOf(this)
      }

      public override fun <C : Any> hasType(t: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<C>): Boolean {
         return t == this.type
      }

      public override fun <C : Any> predicateType(
         t: me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type<C>,
         p: Predicate<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<C>>
      ): Boolean {
         if (!(t == this.type)) {
            return false
         } else if (this == null) {
            throw NullPointerException("null cannot be cast to non-null type me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<C>")
         } else {
            return p.test(this as ValidationResult.ErrorEntry.Entry)
         }
      }

      public override fun predicateAll(p: Predicate<me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Entry<*>>): Boolean {
         return p.test(this)
      }

      public override fun getString(): String {
         val crit: java.lang.String = if (this.e != null) "Critical " else ""
         return if (this.msg.length() > 0) "$crit${this.type.name}: ${this.msg} (${this.content})" else "$crit${this.type.name}: ${this.content}"
      }

      public override fun getPlainString(): String {
         return if (this.msg.length() > 0) "${this.msg} (${this.content})" else java.lang.String.valueOf(this.content)
      }

      public override fun log(writer: BiConsumer<String, Throwable?>) {
         if (this.isLoggable()) {
            writer.accept(this.getString(), this.e)
         }
      }

      public override fun toString(): String {
         return "Single Error Entry - [${this.type}]"
      }
   }
}
