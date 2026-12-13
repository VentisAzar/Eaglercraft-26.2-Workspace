package me.fzzyhmstrs.fzzy_config.util

import java.lang.annotation.ElementType
import java.lang.annotation.Retention
import java.lang.annotation.RetentionPolicy
import java.lang.ref.SoftReference
import java.util.ArrayList
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.function.Supplier
import java.util.function.UnaryOperator
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.annotations.Comment
import me.fzzyhmstrs.fzzy_config.annotations.IgnoreCommentsForDesc
import me.fzzyhmstrs.fzzy_config.annotations.Translation
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.peanuuutz.tomlkt.TomlComment

public interface Translatable {
   @JvmStatic
   Translatable.Utils Utils = Translatable.Utils.$$INSTANCE;

   public abstract fun translationKey(): String {
   }

   public abstract fun descriptionKey(): String {
   }

   public open fun prefixKey(): String {
      return ""
   }

   public open fun translation(fallback: String? = null): MutableComponent {
      val var10000: FcText = FcText.INSTANCE
      val var10001: java.lang.String = this.translationKey()
      var var10002: java.lang.String = fallback
      if (fallback == null) {
         var10002 = this.getClass().getSimpleName()
         var10002 = StringsKt.trimStart(CollectionsKt.joinToString$default(FcText.INSTANCE.regex.split(var10002, 0), " ", null, null, 0, null, null, 62, null))
            .toString()
         }

      return var10000.translatableWithFallback(var10001, var10002)
   }

   public open fun description(fallback: String? = null): MutableComponent {
      val var10000: FcText = FcText.INSTANCE
      val var10001: java.lang.String = this.descriptionKey()
      var var10002: java.lang.String = fallback
      if (fallback == null) {
         var10002 = ""
      }

      return var10000.translatableWithFallback(var10001, var10002)
   }

   public open fun prefix(fallback: String? = null): MutableComponent {
      val var10000: FcText = FcText.INSTANCE
      val var10001: java.lang.String = this.prefixKey()
      var var10002: java.lang.String = fallback
      if (fallback == null) {
         var10002 = ""
      }

      return var10000.translatableWithFallback(var10001, var10002)
   }

   public open fun translationOrNull(fallback: String? = null): MutableComponent? {
      return if (this.hasTranslation()) this.translation(fallback) else null
   }

   public open fun descriptionOrNull(fallback: String? = null): MutableComponent? {
      return if (this.hasDescription()) this.description(fallback) else null
   }

   public open fun prefixOrNull(fallback: String? = null): MutableComponent? {
      return if (this.hasPrefix()) this.prefix(fallback) else null
   }

   public open fun hasTranslation(): Boolean {
      return PortingUtils.INSTANCE.langKeyExists(this.translationKey())
   }

   public open fun hasDescription(): Boolean {
      return PortingUtils.INSTANCE.langKeyExists(this.descriptionKey())
   }

   public open fun hasPrefix(): Boolean {
      return PortingUtils.INSTANCE.langKeyExists(this.prefixKey())
   }

   // $VF: Class flags could not be determined
   internal class DefaultImpls {
      @Deprecated
      @JvmStatic
      fun prefixKey(`$this`: Translatable): java.lang.String {
         `$this`.prefixKey()
      }

      @Deprecated
      @JvmStatic
      fun translation(`$this`: Translatable, fallback: java.lang.String?): MutableComponent {
         `$this`.translation(fallback)
      }

      @Deprecated
      @JvmStatic
      fun description(`$this`: Translatable, fallback: java.lang.String?): MutableComponent {
         `$this`.description(fallback)
      }

      @Deprecated
      @JvmStatic
      fun prefix(`$this`: Translatable, fallback: java.lang.String?): MutableComponent {
         `$this`.prefix(fallback)
      }

      @Deprecated
      @JvmStatic
      fun translationOrNull(`$this`: Translatable, fallback: java.lang.String?): MutableComponent {
         `$this`.translationOrNull(fallback)
      }

      @Deprecated
      @JvmStatic
      fun descriptionOrNull(`$this`: Translatable, fallback: java.lang.String?): MutableComponent {
         `$this`.descriptionOrNull(fallback)
      }

      @Deprecated
      @JvmStatic
      fun prefixOrNull(`$this`: Translatable, fallback: java.lang.String?): MutableComponent {
         `$this`.prefixOrNull(fallback)
      }

      @Deprecated
      @JvmStatic
      fun hasTranslation(`$this`: Translatable): Boolean {
         `$this`.hasTranslation()
      }

      @Deprecated
      @JvmStatic
      fun hasDescription(`$this`: Translatable): Boolean {
         `$this`.hasDescription()
      }

      @Deprecated
      @JvmStatic
      fun hasPrefix(`$this`: Translatable): Boolean {
         `$this`.hasPrefix()
      }
   }

   @Target(allowedTargets = [AnnotationTarget.PROPERTY, AnnotationTarget.FIELD, AnnotationTarget.CLASS, AnnotationTarget.LOCAL_VARIABLE])
   @Repeatable
   @Retention(RetentionPolicy.RUNTIME)
   @java.lang.annotation.Target([ElementType.TYPE, ElementType.FIELD, ElementType.LOCAL_VARIABLE])
   annotation class Desc(
      val value: String,
      val lang: String = "en_us"
   )

   private data object Empty : Translatable.Result {
      public open val name: Component = FcText.INSTANCE.empty() as Component
      public open val desc: Component?
      public open val prefix: Component?

      public override fun map(nameMapper: UnaryOperator<Component>, descMapper: UnaryOperator<Component>, prefixMapper: UnaryOperator<Component>): me.fzzyhmstrs.fzzy_config.util.Translatable.Result {
         return this
      }

      public override fun mapName(nameMapper: UnaryOperator<Component>): me.fzzyhmstrs.fzzy_config.util.Translatable.Result {
         return this
      }

      public override fun mapDesc(descMapper: UnaryOperator<Component>): me.fzzyhmstrs.fzzy_config.util.Translatable.Result {
         return this
      }

      public override fun mapPrefix(prefixMapper: UnaryOperator<Component>): me.fzzyhmstrs.fzzy_config.util.Translatable.Result {
         return this
      }

      public override fun toString(): String {
         return "Empty"
      }

      public override fun hashCode(): Int {
         return -1558758082
      }

      public override operator fun equals(other: Any?): Boolean {
         return this === other || other is Translatable.Empty
      }
   }

   @SourceDebugExtension(["SMAP\nTranslatable.kt\nKotlin\n*S Kotlin\n*F\n+ 1 Translatable.kt\nme/fzzyhmstrs/fzzy_config/util/Translatable$Full\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,590:1\n1#2:591\n*E\n"])
   private data class Full(name: Component, desc: Component? = null, prefix: Component? = null) : Translatable.Result, Searcher.SearchContent {
      public open val name: Component
      public open val desc: Component?
      public open val prefix: Component?
      public open val content: me.fzzyhmstrs.fzzy_config.util.Translatable.Full
      public open val skip: Boolean

      init {
         this.name = name
         this.desc = desc
         this.prefix = prefix
         this.content = this
      }

      public override fun map(nameMapper: UnaryOperator<Component>, descMapper: UnaryOperator<Component>, prefixMapper: UnaryOperator<Component>): me.fzzyhmstrs.fzzy_config.util.Translatable.Result {
         var var10000: Any = nameMapper.apply(this.name)
         var10000 = var10000 as Component
         var var10001: Component = this.desc
         var10001 = if (var10001 != null) descMapper.apply(var10001) else null
         val var10002: Component = this.prefix
         return Translatable.Full(var10000, var10001, if (var10002 != null) prefixMapper.apply(var10002) else null)
      }

      public override fun mapName(nameMapper: UnaryOperator<Component>): me.fzzyhmstrs.fzzy_config.util.Translatable.Result {
         val var10002: Any = nameMapper.apply(this.name)
         return Translatable.Full(var10002 as Component, this.desc, this.prefix)
      }

      public override fun mapDesc(descMapper: UnaryOperator<Component>): me.fzzyhmstrs.fzzy_config.util.Translatable.Result {
         val var10001: Component = this.desc
         return Translatable.Full(this.name, if (var10001 != null) descMapper.apply(var10001) else null, this.prefix)
      }

      public override fun mapPrefix(prefixMapper: UnaryOperator<Component>): me.fzzyhmstrs.fzzy_config.util.Translatable.Result {
         val var10002: Component = this.prefix
         return Translatable.Full(this.name, this.desc, if (var10002 != null) prefixMapper.apply(var10002) else null)
      }

      public operator fun component1(): Component {
         return this.name
      }

      public operator fun component2(): Component? {
         return this.desc
      }

      public operator fun component3(): Component? {
         return this.prefix
      }

      public fun copy(name: Component = this.name, desc: Component? = this.desc, prefix: Component? = this.prefix): me.fzzyhmstrs.fzzy_config.util.Translatable.Full {
         return Translatable.Full(name, desc, prefix)
      }

      public override fun toString(): String {
         return "Full(name=${this.name}, desc=${this.desc}, prefix=${this.prefix})"
      }

      public override fun hashCode(): Int {
         return (this.name.hashCode() * 31 + (if (this.desc == null) 0 else this.desc.hashCode())) * 31
            + (if (this.prefix == null) 0 else this.prefix.hashCode())
         }

      public override operator fun equals(other: Any?): Boolean {
         label34@
         if (this === other) {
            return true
         } else {
            return other is Translatable.Full
               && this.name == (other as Translatable.Full).name
               && this.desc == (other as Translatable.Full).desc
               && this.prefix == (other as Translatable.Full).prefix
            }
      }
   }

   @SourceDebugExtension(["SMAP\nTranslatable.kt\nKotlin\n*S Kotlin\n*F\n+ 1 Translatable.kt\nme/fzzyhmstrs/fzzy_config/util/Translatable$Impls\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,590:1\n812#2,12:591\n296#2,2:603\n2792#2,3:605\n1#3:608\n*S KotlinDebug\n*F\n+ 1 Translatable.kt\nme/fzzyhmstrs/fzzy_config/util/Translatable$Impls\n*L\n233#1:591,12\n234#1:603,2\n240#1:605,3\n*E\n"])
   public object Impls {
      private const val SPACER: String = ". "
      private const val PERIOD: String = "."
      internal const val DESC: String = ".desc"
      internal const val PREFIX: String = ".prefix"

      internal fun getText(
         thing: Any,
         scope: String,
         fieldName: String,
         annotations: List<Annotation>,
         globalAnnotations: List<Annotation>,
         fallback: String = ...
      ): me.fzzyhmstrs.fzzy_config.util.Translatable.Result {
         val cachedText: Translatable.Result = Translatable.Utils.getScopedResult(scope)
         if (cachedText != null) {
            return cachedText
         } else {
            for (annotation in annotations) {
               if (annotation is Translation) {
                  for (ga in globalAnnotations) {
                     if (ga is Translation) {
                        return if ((ga as Translation).negate)
                           this.createScopedResult(thing, annotations, globalAnnotations, fallback, scope)
                           else
                           this.createKeyedScopedResult(thing, scope, fieldName, ga as Translation, annotations, globalAnnotations, fallback)
                        }
                  }

                  if ((annotation as Translation).negate) {
                     return this.createScopedResult(thing, annotations, globalAnnotations, fallback, scope)
                  }

                  return this.createKeyedScopedResult(thing, scope, fieldName, annotation as Translation, annotations, globalAnnotations, fallback)
               }
            }

            for (var13 in globalAnnotations) {
               if (var13 is Translation && !(var13 as Translation).negate) {
                  return this.createKeyedScopedResult(thing, scope, fieldName, var13 as Translation, annotations, globalAnnotations, fallback)
               }
            }

            return this.createScopedResult(thing, annotations, globalAnnotations, fallback, scope)
         }
      }

      private fun createScopedResult(thing: Any, annotations: List<Annotation>, globalAnnotations: List<Annotation>, fallback: String, scope: String): me.fzzyhmstrs.fzzy_config.util.Translatable.Result {
         return Translatable.Utils.createScopedResult(scope, FcText.INSTANCE.transSupplied(thing, { 
            INSTANCE.getNameFallback(`$annotations`, `$fallback`)
         }) as Component, this.descGet(thing, { 
            INSTANCE.getDescFallback(`$annotations`, `$globalAnnotations`)
         }) as Component, this.prefixGet(thing, { 
            INSTANCE.getPrefixFallback(`$annotations`)
         }) as Component)
      }

      private fun createKeyedScopedResult(
         thing: Any,
         scope: String,
         fieldName: String,
         annotation: Translation,
         annotations: List<Annotation>,
         globalAnnotations: List<Annotation>,
         fallback: String
      ): me.fzzyhmstrs.fzzy_config.util.Translatable.Result {
         val bl: Boolean = fieldName.length() > 0
         val keyN: java.lang.String = if (bl) FcText.INSTANCE.concat(annotation.prefix, ".", fieldName) else annotation.prefix
         val keyD: java.lang.String = if (bl)
            FcText.INSTANCE.concat(annotation.prefix, ".", fieldName, ".desc")
            else
            FcText.INSTANCE.concat(annotation.prefix, ".desc")
            val keyP: java.lang.String = if (bl)
            FcText.INSTANCE.concat(annotation.prefix, ".", fieldName, ".prefix")
            else
            FcText.INSTANCE.concat(annotation.prefix, ".prefix")
            return Translatable.Utils
            .createScopedResult(
               scope, (if (PortingUtils.INSTANCE.langKeyExists(keyN)) FcText.INSTANCE.translate(keyN) else FcText.INSTANCE.transSupplied(thing, { 
                  INSTANCE.getNameFallback(`$annotations`, `$fallback`)
               })) as Component, (if (PortingUtils.INSTANCE.langKeyExists(keyD)) FcText.INSTANCE.translate(keyD) else this.descGet(thing, { 
                  INSTANCE.getDescFallback(`$annotations`, `$globalAnnotations`)
               })) as Component, (if (PortingUtils.INSTANCE.langKeyExists(keyP)) FcText.INSTANCE.translate(keyP) else this.prefixGet(thing, { 
                  INSTANCE.getPrefixFallback(`$annotations`)
               })) as Component
            )
         }

      private fun Any?.descGet(fallbackSupplier: Supplier<String>): MutableComponent? {
         if (`$this$descGet` is Translatable && (`$this$descGet` as Translatable).hasDescription()) {
            return Translatable.description$default(`$this$descGet` as Translatable, null, 1, null)
         } else {
            val var10000: Any = fallbackSupplier.get()
            return if (!(var10000 as java.lang.String == "")) FcText.INSTANCE.literal(var10000 as java.lang.String).withStyle(ChatFormatting.ITALIC) else null
         }
      }

      private fun Any?.prefixGet(fallbackSupplier: Supplier<String>): MutableComponent? {
         if (`$this$prefixGet` is Translatable && (`$this$prefixGet` as Translatable).hasPrefix()) {
            return Translatable.prefix$default(`$this$prefixGet` as Translatable, null, 1, null)
         } else {
            val var10000: Any = fallbackSupplier.get()
            return if (!(var10000 as java.lang.String == "")) FcText.INSTANCE.literal(var10000 as java.lang.String).withStyle(ChatFormatting.ITALIC) else null
         }
      }

      private fun getNameFallback(annotations: List<Annotation>, fallback: String): String {
         val var5: java.lang.Iterable = annotations
         val `$this$firstOrNull$iv`: java.util.Collection = ArrayList()

         for (`element$iv` in var5) {
            if (`element$iv` is Translatable.Name) {
               `$this$firstOrNull$iv`.add(`element$iv`)
            }
         }

         val var13: java.util.List = `$this$firstOrNull$iv` as java.util.List
         val var19: java.util.Iterator = (`$this$firstOrNull$iv` as java.util.List).iterator()

         var var10000: Any
         while (true) {
            if (var19.hasNext()) {
               val var20: Any = var19.next()
               if (!((var20 as Translatable.Name).lang == "en_us")) {
                  continue
               }

               var10000 = (Translatable.Name)var20
               break
            }

            var10000 = null
            break
         }

         run label55@{
            var10000 = var10000
            if (var10000 != null) {
               var22 = var10000.value
               if (var22 != null) {
                  return@label55
               }
            }

            var10000 = CollectionsKt.firstOrNull(var13) as Translatable.Name
            var22 = if (var10000 != null) var10000.value else null
         }

         if (var22 == null) {
            var22 = CollectionsKt.joinToString$default(
               FcText.INSTANCE.regex.split(StringsKt.replace$default(fallback, '_', ' ', false, 4, null), 0),
               " ",
               null,
               null,
               0,
               null,
               { it: java.lang.String ->
                  var var10: java.lang.String
                  if (it.length() > 0) {
                     val var10000: StringBuilder = StringBuilder()
                     var10 = java.lang.String.valueOf(it.charAt(0))
                     var10 = var10.toUpperCase(Locale.ROOT)
                     val var9: StringBuilder = var10000.append((Object)var10)
                     val var10001: java.lang.String = it.substring(1)
                     var10 = var9.append(var10001).toString()
                  } else {
                     var10 = it
                  }

                  var10 as java.lang.CharSequence
               },
               30,
               null
            )
         }

         return var22
      }

      private fun getDescFallback(annotations: List<Annotation>, globalAnnotations: List<Annotation>): String {
         val comment: java.util.List = ArrayList()
         val `$this$none$iv`: java.lang.Iterable = globalAnnotations
         var var10000: Boolean
         if (globalAnnotations is java.util.Collection && (globalAnnotations as java.util.Collection).isEmpty()) {
            var10000 = true
         } else {
            val var6: java.util.Iterator = `$this$none$iv`.iterator()

            while (true) {
               if (!var6.hasNext()) {
                  var10000 = true
                  break
               }

               if (var6.next() as java.lang.annotation.Annotation is IgnoreCommentsForDesc) {
                  var10000 = false
                  break
               }
            }
         }

         if (var10000) {
            for (var11 in annotations) {
               if (var11 is TomlComment) {
                  comment.add((var11 as TomlComment).text())
               } else if (var11 is Comment) {
                  comment.add((var11 as Comment).value)
               } else if (var11 is Translatable.Desc && (var11 as Translatable.Desc).lang == "en_us") {
                  comment.add((var11 as Translatable.Desc).value)
               }
            }
         }

         return if (comment.isEmpty()) "" else CollectionsKt.joinToString$default(comment, ". ", null, ".", 0, null, null, 58, null)
      }

      private fun getPrefixFallback(annotations: List<Annotation>): String {
         val comment: java.util.List = ArrayList()

         for (annotation in annotations) {
            if (annotation is Translatable.Prefix && (annotation as Translatable.Prefix).lang == "en_us") {
               comment.add((annotation as Translatable.Prefix).value)
            }
         }

         return if (comment.isEmpty()) "" else CollectionsKt.joinToString$default(comment, ". ", null, ".", 0, null, null, 58, null)
      }
   }

   @Target(allowedTargets = [AnnotationTarget.PROPERTY, AnnotationTarget.FIELD, AnnotationTarget.CLASS, AnnotationTarget.LOCAL_VARIABLE])
   @Repeatable
   @Retention(RetentionPolicy.RUNTIME)
   @java.lang.annotation.Target([ElementType.TYPE, ElementType.FIELD, ElementType.LOCAL_VARIABLE])
   annotation class Name(
      val value: String,
      val lang: String = "en_us"
   )

   private data class NameDesc(name: Component, desc: Component) : Translatable.Result {
      public open val name: Component
      public open val desc: Component

      init {
         this.name = name
         this.desc = desc
      }

      public open val prefix: Component?
         public open get() {
            return null
         }


      public override fun map(nameMapper: UnaryOperator<Component>, descMapper: UnaryOperator<Component>, prefixMapper: UnaryOperator<Component>): me.fzzyhmstrs.fzzy_config.util.Translatable.Result {
         var var10002: Component = nameMapper.apply(this.name)
         var10002 = var10002
         val var10003: Any = descMapper.apply(this.desc)
         return Translatable.NameDesc(var10002, var10003 as Component)
      }

      public override fun mapName(nameMapper: UnaryOperator<Component>): me.fzzyhmstrs.fzzy_config.util.Translatable.Result {
         val var10002: Any = nameMapper.apply(this.name)
         return Translatable.NameDesc(var10002 as Component, this.desc)
      }

      public override fun mapDesc(descMapper: UnaryOperator<Component>): me.fzzyhmstrs.fzzy_config.util.Translatable.Result {
         val var10002: Component = this.name
         val var10003: Any = descMapper.apply(this.desc)
         return Translatable.NameDesc(var10002, var10003 as Component)
      }

      public override fun mapPrefix(prefixMapper: UnaryOperator<Component>): me.fzzyhmstrs.fzzy_config.util.Translatable.Result {
         return this
      }

      public operator fun component1(): Component {
         return this.name
      }

      public operator fun component2(): Component {
         return this.desc
      }

      public fun copy(name: Component = this.name, desc: Component = this.desc): me.fzzyhmstrs.fzzy_config.util.Translatable.NameDesc {
         return Translatable.NameDesc(name, desc)
      }

      public override fun toString(): String {
         return "NameDesc(name=${this.name}, desc=${this.desc})"
      }

      public override fun hashCode(): Int {
         return this.name.hashCode() * 31 + this.desc.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         label28@
         if (this === other) {
            return true
         } else {
            return other is Translatable.NameDesc && this.name == (other as Translatable.NameDesc).name && this.desc == (other as Translatable.NameDesc).desc
         }
      }
   }

   private data class NamePrefix(name: Component, prefix: Component) : Translatable.Result {
      public open val name: Component
      public open val prefix: Component

      init {
         this.name = name
         this.prefix = prefix
      }

      public open val desc: Component?
         public open get() {
            return null
         }


      public override fun map(nameMapper: UnaryOperator<Component>, descMapper: UnaryOperator<Component>, prefixMapper: UnaryOperator<Component>): me.fzzyhmstrs.fzzy_config.util.Translatable.Result {
         var var10002: Component = nameMapper.apply(this.name)
         var10002 = var10002
         val var10003: Any = prefixMapper.apply(this.prefix)
         return Translatable.NamePrefix(var10002, var10003 as Component)
      }

      public override fun mapName(nameMapper: UnaryOperator<Component>): me.fzzyhmstrs.fzzy_config.util.Translatable.Result {
         val var10002: Any = nameMapper.apply(this.name)
         return Translatable.NamePrefix(var10002 as Component, this.prefix)
      }

      public override fun mapDesc(descMapper: UnaryOperator<Component>): me.fzzyhmstrs.fzzy_config.util.Translatable.Result {
         return this
      }

      public override fun mapPrefix(prefixMapper: UnaryOperator<Component>): me.fzzyhmstrs.fzzy_config.util.Translatable.Result {
         val var10002: Component = this.name
         val var10003: Any = prefixMapper.apply(this.prefix)
         return Translatable.NamePrefix(var10002, var10003 as Component)
      }

      public operator fun component1(): Component {
         return this.name
      }

      public operator fun component2(): Component {
         return this.prefix
      }

      public fun copy(name: Component = this.name, prefix: Component = this.prefix): me.fzzyhmstrs.fzzy_config.util.Translatable.NamePrefix {
         return Translatable.NamePrefix(name, prefix)
      }

      public override fun toString(): String {
         return "NamePrefix(name=${this.name}, prefix=${this.prefix})"
      }

      public override fun hashCode(): Int {
         return this.name.hashCode() * 31 + this.prefix.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         label28@
         if (this === other) {
            return true
         } else {
            return other is Translatable.NamePrefix
               && this.name == (other as Translatable.NamePrefix).name
               && this.prefix == (other as Translatable.NamePrefix).prefix
            }
      }
   }

   private data class Named(name: Component) : Translatable.Result {
      public open val name: Component

      init {
         this.name = name
      }

      public open val desc: Component?
         public open get() {
            return null
         }


      public open val prefix: Component?
         public open get() {
            return null
         }


      public override fun map(nameMapper: UnaryOperator<Component>, descMapper: UnaryOperator<Component>, prefixMapper: UnaryOperator<Component>): me.fzzyhmstrs.fzzy_config.util.Translatable.Result {
         val var10002: Any = nameMapper.apply(this.name)
         return Translatable.Named(var10002 as Component)
      }

      public override fun mapName(nameMapper: UnaryOperator<Component>): me.fzzyhmstrs.fzzy_config.util.Translatable.Result {
         val var10002: Any = nameMapper.apply(this.name)
         return Translatable.Named(var10002 as Component)
      }

      public override fun mapDesc(descMapper: UnaryOperator<Component>): me.fzzyhmstrs.fzzy_config.util.Translatable.Result {
         return this
      }

      public override fun mapPrefix(prefixMapper: UnaryOperator<Component>): me.fzzyhmstrs.fzzy_config.util.Translatable.Result {
         return this
      }

      public operator fun component1(): Component {
         return this.name
      }

      public fun copy(name: Component = this.name): me.fzzyhmstrs.fzzy_config.util.Translatable.Named {
         return Translatable.Named(name)
      }

      public override fun toString(): String {
         return "Named(name=${this.name})"
      }

      public override fun hashCode(): Int {
         return this.name.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         label22@
         if (this === other) {
            return true
         } else {
            return other is Translatable.Named && this.name == (other as Translatable.Named).name
         }
      }
   }

   @Target(allowedTargets = [AnnotationTarget.PROPERTY, AnnotationTarget.FIELD, AnnotationTarget.CLASS, AnnotationTarget.LOCAL_VARIABLE])
   @Repeatable
   @Retention(RetentionPolicy.RUNTIME)
   @java.lang.annotation.Target([ElementType.TYPE, ElementType.FIELD, ElementType.LOCAL_VARIABLE])
   annotation class Prefix(
      val value: String,
      val lang: String = "en_us"
   )

   @FunctionalInterface
   public fun interface Provider<T, S> {
      @JvmStatic
      Translatable.Provider.Companion Companion = Translatable.Provider.Companion.$$INSTANCE;

      public abstract fun provide(t: Any, default: Any): Any {
      }

      public companion object {
         @JvmStatic
         public final val WIDGET_TITLE: me.fzzyhmstrs.fzzy_config.util.Translatable.Provider.Type<Component> =
            object : me.fzzyhmstrs.fzzy_config.util.Translatable.Provider.Type<Component> as Translatable.Provider.Type

         @JvmStatic
         public final val WIDGET_WIDTH: me.fzzyhmstrs.fzzy_config.util.Translatable.Provider.Type<Int> =
            object : me.fzzyhmstrs.fzzy_config.util.Translatable.Provider.Type<Int> as Translatable.Provider.Type

         @JvmStatic
         public final val NUMBER_STEP: me.fzzyhmstrs.fzzy_config.util.Translatable.Provider.Type<Number> =
            object : me.fzzyhmstrs.fzzy_config.util.Translatable.Provider.Type<Number> as Translatable.Provider.Type
         }

      public interface Type<S>
   }

   public abstract class Result : Searcher.SearchContent {
      public abstract val name: Component

      public abstract val desc: Component?

      public abstract val prefix: Component?

      public abstract fun map(nameMapper: UnaryOperator<Component>, descMapper: UnaryOperator<Component>, prefixMapper: UnaryOperator<Component>): me.fzzyhmstrs.fzzy_config.util.Translatable.Result {
      }

      public abstract fun mapName(nameMapper: UnaryOperator<Component>): me.fzzyhmstrs.fzzy_config.util.Translatable.Result {
      }

      public abstract fun mapDesc(descMapper: UnaryOperator<Component>): me.fzzyhmstrs.fzzy_config.util.Translatable.Result {
      }

      public abstract fun mapPrefix(prefixMapper: UnaryOperator<Component>): me.fzzyhmstrs.fzzy_config.util.Translatable.Result {
      }

      public open val content: me.fzzyhmstrs.fzzy_config.util.Translatable.Result
         public open get() {
            return this
         }


      public open val skip: Boolean
         public open get() {
            return false
         }

   }

   public companion object Utils {
      private final var cache: SoftReference<ConcurrentHashMap<String, me.fzzyhmstrs.fzzy_config.util.Translatable.Result>> =
         SoftReference(ConcurrentHashMap())
         public final val EMPTY: me.fzzyhmstrs.fzzy_config.util.Translatable.Result = Translatable.Empty.INSTANCE as Translatable.Result

      internal fun invalidate() {
         cache = SoftReference<>(ConcurrentHashMap<>())
      }

      public fun getScopedResult(scope: String): me.fzzyhmstrs.fzzy_config.util.Translatable.Result? {
         val var10000: ConcurrentHashMap = cache.get()
         return if (var10000 == null) null else var10000.get(scope) as Translatable.Result
      }

      public fun cacheScopedResult(scope: String, result: me.fzzyhmstrs.fzzy_config.util.Translatable.Result): me.fzzyhmstrs.fzzy_config.util.Translatable.Result {
         val m: ConcurrentHashMap = cache.get()
         if (m == null) {
            val m2: ConcurrentHashMap = ConcurrentHashMap()
            cache = SoftReference<>(m2)
            m2.put(scope, result)
            return result
         } else {
            m.put(scope, result)
            return result
         }
      }

      @JvmOverloads
      public fun createScopedResult(scope: String, name: Component, desc: Component? = null, prefix: Component? = null): me.fzzyhmstrs.fzzy_config.util.Translatable.Result {
         return this.cacheScopedResult(scope, this.createResult(name, desc, prefix))
      }

      @JvmOverloads
      public fun createResult(name: Component, desc: Component? = null, prefix: Component? = null): me.fzzyhmstrs.fzzy_config.util.Translatable.Result {
         return if (desc == null)
            (if (prefix == null) Translatable.Named(name) else Translatable.NamePrefix(name, prefix))
            else
            (if (prefix == null) Translatable.NameDesc(name, desc) else Translatable.Full(name, desc, prefix))
         }

      @JvmOverloads
      fun createScopedResult(scope: java.lang.String, name: Component, desc: Component?): Translatable.Result {
         createScopedResult$default(this, scope, name, desc, null, 8, null)
      }

      @JvmOverloads
      fun createScopedResult(scope: java.lang.String, name: Component): Translatable.Result {
         createScopedResult$default(this, scope, name, null, null, 12, null)
      }

      @JvmOverloads
      fun createResult(name: Component, desc: Component?): Translatable.Result {
         createResult$default(this, name, desc, null, 4, null)
      }

      @JvmOverloads
      fun createResult(name: Component): Translatable.Result {
         createResult$default(this, name, null, null, 6, null)
      }
   }
}
