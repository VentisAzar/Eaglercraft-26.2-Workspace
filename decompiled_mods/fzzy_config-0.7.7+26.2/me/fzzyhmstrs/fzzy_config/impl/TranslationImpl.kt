package me.fzzyhmstrs.fzzy_config.impl

import java.lang.reflect.Field
import java.lang.reflect.Modifier
import java.util.ArrayList
import java.util.LinkedHashMap
import java.util.function.BiConsumer
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.reflect.KClass
import kotlin.reflect.KFunction
import kotlin.reflect.KMutableProperty
import kotlin.reflect.KMutableProperty1
import kotlin.reflect.KParameter
import kotlin.reflect.KProperty
import kotlin.reflect.KProperty1
import kotlin.reflect.full.KClasses
import kotlin.reflect.jvm.ReflectJvmMapping
import me.fzzyhmstrs.fzzy_config.FC
import me.fzzyhmstrs.fzzy_config.annotations.Comment
import me.fzzyhmstrs.fzzy_config.annotations.Translation
import me.fzzyhmstrs.fzzy_config.entry.EntryDelegate
import me.fzzyhmstrs.fzzy_config.util.Translatable
import me.fzzyhmstrs.fzzy_config.util.Walkable
import net.minecraft.resources.Identifier
import net.peanuuutz.tomlkt.TomlComment

@SourceDebugExtension(["SMAP\nTranslationImpl.kt\nKotlin\n*S Kotlin\n*F\n+ 1 TranslationImpl.kt\nme/fzzyhmstrs/fzzy_config/impl/TranslationImpl\n+ 2 _Arrays.kt\nkotlin/collections/ArraysKt___ArraysKt\n+ 3 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 4 fzzy_config.kt\nme/fzzyhmstrs/fzzy_config/Fzzy_configKt\n+ 5 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,173:1\n3938#2:174\n4474#2,2:175\n3938#2:183\n4474#2,2:184\n1205#3,2:177\n1282#3,4:179\n1205#3,2:186\n1282#3,4:188\n777#3:192\n873#3,2:193\n1068#3:195\n672#3,4:196\n1786#3,3:200\n676#3,7:203\n812#3,12:211\n296#3,2:223\n812#3,12:225\n296#3,2:237\n812#3,12:242\n296#3,2:254\n27#4:210\n31#4:240\n31#4:241\n1#5:239\n*S KotlinDebug\n*F\n+ 1 TranslationImpl.kt\nme/fzzyhmstrs/fzzy_config/impl/TranslationImpl\n*L\n54#1:174\n54#1:175,2\n58#1:183\n58#1:184,2\n54#1:177,2\n54#1:179,4\n58#1:186,2\n58#1:188,4\n61#1:192\n61#1:193,2\n63#1:195\n86#1:196,4\n86#1:200,3\n86#1:203,7\n109#1:211,12\n109#1:223,2\n114#1:225,12\n114#1:237,2\n131#1:242,12\n131#1:254,2\n91#1:210\n116#1:240\n120#1:241\n*E\n"])
internal object TranslationImpl {
   private final val walkableClass: KClass<Walkable> = Walkable::class
   private final val entryDelegateClass: KClass<EntryDelegate> = EntryDelegate::class

   internal fun <T : Any> buildTranslations(jclazz: Class<T>, id: Identifier, lang: String, builder: BiConsumer<String, String>, logWarnings: Boolean = ...) {
      this.buildTranslations$fzzy_config(JvmClassMappingKt.getKotlinClass(jclazz), id, lang, builder, logWarnings)
   }

   internal fun <T : Any> buildTranslations(clazz: KClass<T>, id: Identifier, lang: String, builder: BiConsumer<String, String>, logWarnings: Boolean = ...) {
      val var10002: java.lang.String = id.toLanguageKey()
      buildTranslations$default(this, clazz, var10002, lang, builder, logWarnings, null, 32, null)
   }

   private fun buildTranslations(
      clazz: KClass<*>,
      prefix: String,
      lang: String,
      builder: BiConsumer<String, String>,
      logWarnings: Boolean,
      keyComposer: (String, String) -> String = { a: java.lang.String, b: java.lang.String ->
            "$a.$b"
         }
   ) {
      try {
         var var10000: KFunction = JvmClassMappingKt.getJavaClass(clazz).getDeclaredFields()
         var clazzPrefix: Array<Any> = var10000 as Array<Any>
         val `$this$filterTo$iv$iv`: java.util.Collection = ArrayList()

         for (propPrefix in clazzPrefix) {
            if (!Modifier.isTransient((propPrefix as Field).getModifiers())) {
               `$this$filterTo$iv$iv`.add(propPrefix)
            }
         }

         var var38: java.lang.Iterable = CollectionsKt.withIndex(`$this$filterTo$iv$iv` as java.util.List)
         val `destination$iv$ivx`: java.util.Map = LinkedHashMap(
            RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(var38, 10)), 16)
         )

         for (var72 in var38) {
            val var83: Pair = TuplesKt.to(((var72 as IndexedValue).getValue() as Field).getName(), (var72 as IndexedValue).getIndex())
            `destination$iv$ivx`.put(var83.getFirst(), var83.getSecond())
         }

         val e: java.util.Map = MapsKt.toMutableMap(`destination$iv$ivx`)

         for (var42 in KClasses.getAllSuperclasses(clazz)) {
            if (!(var42 == ConfigApiImpl.INSTANCE.configClass) && !(var42 == ConfigApiImpl.INSTANCE.configSectionClass)) {
               val var10001: Array<Field> = JvmClassMappingKt.getJavaClass(var42).getDeclaredFields()
               clazzPrefix = var10001
               val `destination$iv$ivxx`: java.util.Collection = ArrayList()

               for (var84 in clazzPrefix) {
                  if (!Modifier.isTransient((var84 as Field).getModifiers())) {
                     `destination$iv$ivxx`.add(var84)
                  }
               }

               val var48: java.lang.Iterable = CollectionsKt.withIndex(`destination$iv$ivxx` as java.util.List)
               val `destination$iv$ivxxx`: java.util.Map = LinkedHashMap(
                  RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(var48, 10)), 16)
               )

               for (var85 in var48) {
                  val var92: Pair = TuplesKt.to(((var85 as IndexedValue).getValue() as Field).getName(), (var85 as IndexedValue).getIndex())
                  `destination$iv$ivxxx`.put(var92.getFirst(), var92.getSecond())
               }

               e.putAll(`destination$iv$ivxxx`)
            }
         }

         val var55: java.lang.Iterable = KClasses.getMemberProperties(clazz)
         val `destination$iv$ivxx`: java.util.Collection = ArrayList()

         for (var75 in var55) {
            run label258@{
               val var80: KProperty1 = var75 as KProperty1
               if (var75 as KProperty1 is KMutableProperty) {
                  val var101: Field = ReflectJvmMapping.getJavaField(var80 as KProperty)
                  if (!Modifier.isTransient(if (var101 != null) var101.getModifiers() else 128)) {
                     var102 = true
                     return@label258
                  }
               }

               var102 = false
            }

            if (var102) {
               `destination$iv$ivxx`.add(var75)
            }
         }

         var38 = CollectionsKt.sortedWith(`destination$iv$ivxx` as java.util.List, TranslationImpl$buildTranslations$$inlined$sortedBy$1(e))
         FC.INSTANCE.LOGGER.info("Building $lang entries for ${clazz.getSimpleName()} @ $prefix")
         val var45: java.util.List = clazz.getAnnotations()
         val var51: java.lang.String = this.clazzPrefix(prefix, var45)
         if (JvmClassMappingKt.getJavaClass(ConfigApiImpl.INSTANCE.configClass).isAssignableFrom(JvmClassMappingKt.getJavaClass(clazz))) {
            this.applyTranslation(var51, var45, lang, builder, logWarnings)
         }

         for (var61 in var38) {
            try {
               val var71: java.util.List = var61.getAnnotations()
               val var81: java.lang.String = keyComposer(this.getPrefix(prefix, var71, var45), var61.getName()) as java.lang.String
               this.applyTranslation(var81, var71, lang, builder, logWarnings)
               val var103: Field = ReflectJvmMapping.getJavaField(var61 as KProperty)
               val var87: Class = if (var103 != null) var103.getType() else null
               if (var87 == null
                  || !JvmClassMappingKt.getJavaClass(ConfigApiImpl.INSTANCE.configSectionClass).isAssignableFrom(var87)
                     && !JvmClassMappingKt.getJavaClass(walkableClass).isAssignableFrom(var87)) {
                  if (var87 != null && JvmClassMappingKt.getJavaClass(entryDelegateClass).isAssignableFrom(var87)) {
                     try {
                        val var94: java.lang.Iterable = clazz.getConstructors()
                        var it: Any = null
                        var var23: Boolean = false
                        val var24: java.util.Iterator = var94.iterator()

                        while (true) {
                           if (!var24.hasNext()) {
                              var10000 = (KFunction)(if (!var23) null else it)
                              break
                           }

                           val `element$iv`: Any = var24.next()
                           val `$this$all$iv`: java.lang.Iterable = (`element$iv` as KFunction).getParameters()
                           var var104: Boolean
                           if (`$this$all$iv` is java.util.Collection && (`$this$all$iv` as java.util.Collection).isEmpty()) {
                              var104 = true
                           } else {
                              val var30: java.util.Iterator = `$this$all$iv`.iterator()

                              while (true) {
                                 if (!var30.hasNext()) {
                                    var104 = true
                                    break
                                 }

                                 if (!(var30.next() as KParameter).isOptional()) {
                                    var104 = false
                                    break
                                 }
                              }
                           }

                           if (var104) {
                              if (var23) {
                                 var10000 = null
                                 break
                              }

                              it = `element$iv`
                              var23 = true
                           }
                        }

                        val var90: Any = if (var10000 as KFunction != null) var10000.callBy(MapsKt.emptyMap()) else null
                        if (var90 == null) {
                           FC.INSTANCE.LOGGER
                              .error("Delegate validation [$var81] found in config without empty constructor. Fzzy Config won't be able to apply translations")
                           } else {
                           if (var61 == null) {
                              throw NullPointerException("null cannot be cast to non-null type kotlin.reflect.KMutableProperty1<kotlin.Any, *>")
                           }

                           val var95: Any = (var61 as KMutableProperty1).get(var90)
                           val var93: EntryDelegate = var95 as? EntryDelegate
                           if ((var95 as? EntryDelegate) != null) {
                              val var106: KClass = var93.delegateClass()
                              if (var106 != null) {
                                 buildTranslations$default(INSTANCE, var106, var81, lang, builder, logWarnings, null, 32, null)
                              }
                           }
                        }
                     } catch (var35: Exception) {
                        FC.INSTANCE.LOGGER.error("Exception while building translations for delegate validation [$var81]", var35)
                     }
                  }
               } else {
                  buildTranslations$default(this, JvmClassMappingKt.getKotlinClass(var87), var81, lang, builder, logWarnings, null, 32, null)
               }
            } catch (var36: Exception) {
               FC.INSTANCE.LOGGER.error("Critical error building translation for ${var61.getName()} in ${clazz.getSimpleName()}", var36)
            }
         }
      } catch (var37: Exception) {
         FC.INSTANCE.LOGGER.error("Exception while building translations for ${clazz.getSimpleName()}", var37)
      }
   }

   private fun applyTranslation(key: String, annotations: List<Annotation>, lang: String, builder: BiConsumer<String, String>, logWarnings: Boolean) {
      var var9: java.lang.Iterable = annotations
      var `element$iv`: java.util.Collection = ArrayList()

      for (`element$iv$iv` in var9) {
         if (`element$iv$iv` is Translatable.Name) {
            `element$iv`.add(`element$iv$iv`)
         }
      }

      val var42: java.util.Iterator = (`element$iv` as java.util.List).iterator()

      var var10000: Comment
      while (true) {
         if (var42.hasNext()) {
            val var53: Any = var42.next()
            if (!((var53 as Translatable.Name).lang == lang)) {
               continue
            }

            var10000 = (Comment)var53
            break
         }

         var10000 = null
         break
      }

      if (var10000 as Translatable.Name == null) {
         FC.INSTANCE.LOGGER.error("  No $lang name entry for $key")
      }

      val var6: Translatable.Name = var10000 as Translatable.Name
      if (var10000 as Translatable.Name != null) {
         builder.accept(key, var6.value)
      }

      var9 = annotations
      `element$iv` = ArrayList()

      for (var75 in var9) {
         if (var75 is Translatable.Desc) {
            `element$iv`.add(var75)
         }
      }

      val var46: java.util.Iterator = (`element$iv` as java.util.List).iterator()

      while (true) {
         if (var46.hasNext()) {
            val var55: Any = var46.next()
            if (!((var55 as Translatable.Desc).lang == lang)) {
               continue
            }

            var10000 = (Comment)var55
            break
         }

         var10000 = null
         break
      }

      if (var10000 as Translatable.Desc == null) {
         run label183@{
            for (var62 in annotations) {
               var10000 = var62
               if (var62 !is Comment) {
                  var10000 = null
               }

               var62 = var10000
               if (var10000 != null) {
                  var10000 = var62
                  return@label183
               }
            }

            var10000 = null
         }

         if (var10000 != null && lang == "en_us") {
            builder.accept("$key.desc", var10000.value)
         } else {
            run label188@{
               for (var71 in annotations) {
                  var10000 = var71
                  if (var71 !is TomlComment) {
                     var10000 = null
                  }

                  val var72: TomlComment = var10000 as TomlComment
                  if (var10000 as TomlComment != null) {
                     var10000 = var72
                     return@label188
                  }
               }

               var10000 = null
            }

            if (var10000 != null && lang == "en_us") {
               builder.accept("$key.desc", var10000.text())
            } else if (logWarnings) {
               FC.INSTANCE.LOGGER.warn("  No $lang description entry for $key")
            }
         }
      }

      val var18: Translatable.Desc = var10000 as Translatable.Desc
      if (var10000 as Translatable.Desc != null) {
         builder.accept("$key.desc", var18.value)
      }

      var9 = annotations
      `element$iv` = ArrayList()

      for (var78 in var9) {
         if (var78 is Translatable.Prefix) {
            `element$iv`.add(var78)
         }
      }

      val var50: java.util.Iterator = (`element$iv` as java.util.List).iterator()

      while (true) {
         if (var50.hasNext()) {
            val var58: Any = var50.next()
            if (!((var58 as Translatable.Prefix).lang == lang)) {
               continue
            }

            var10000 = (Comment)var58
            break
         }

         var10000 = null
         break
      }

      if (var10000 as Translatable.Prefix == null && logWarnings) {
         FC.INSTANCE.LOGGER.warn("  No $lang prefix entry for $key")
      }

      val var19: Translatable.Prefix = var10000 as Translatable.Prefix
      if (var10000 as Translatable.Prefix != null) {
         builder.accept("$key.prefix", var19.value)
      }
   }

   private fun getPrefix(basePrefix: String, annotations: List<Annotation>, globalAnnotations: List<Annotation>): String {
      for (ga in annotations) {
         if (ga is Translation) {
            for (gax in globalAnnotations) {
               if (gax is Translation) {
                  return if ((gax as Translation).negate) basePrefix else (ga as Translation).prefix
               }
            }

            return if ((ga as Translation).negate) basePrefix else (ga as Translation).prefix
         }
      }

      for (var9 in globalAnnotations) {
         if (var9 is Translation && !(var9 as Translation).negate) {
            return (var9 as Translation).prefix
         }
      }

      return basePrefix
   }

   private fun clazzPrefix(basePrefix: String, globalAnnotations: List<Annotation>): String {
      for (ga in globalAnnotations) {
         if (ga is Translation && !(ga as Translation).negate) {
            return (ga as Translation).prefix
         }
      }

      return basePrefix
   }
}
