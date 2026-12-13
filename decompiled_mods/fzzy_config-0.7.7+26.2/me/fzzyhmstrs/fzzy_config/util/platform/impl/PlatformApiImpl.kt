package me.fzzyhmstrs.fzzy_config.util.platform.impl

import java.io.File
import java.lang.reflect.Field
import java.util.ArrayList
import java.util.LinkedHashMap
import java.util.Optional
import java.util.function.BiConsumer
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.reflect.KClass
import kotlin.reflect.KProperty
import kotlin.reflect.full.KClasses
import kotlin.reflect.jvm.ReflectJvmMapping
import me.fzzyhmstrs.fzzy_config.FC
import me.fzzyhmstrs.fzzy_config.util.PlatformApi
import me.fzzyhmstrs.fzzy_config.util.Translatable
import me.fzzyhmstrs.fzzy_config.util.platform.Platform
import me.fzzyhmstrs.fzzy_config.util.platform.Registrar
import me.fzzyhmstrs.fzzy_config.util.platform.RegistryBuilder
import me.fzzyhmstrs.fzzy_config.util.platform.RegistrySupplier
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.core.Registry
import net.minecraft.resources.Identifier
import net.minecraft.util.Util
import org.slf4j.Logger

@SourceDebugExtension(["SMAP\nPlatformApiImpl.kt\nKotlin\n*S Kotlin\n*F\n+ 1 PlatformApiImpl.kt\nme/fzzyhmstrs/fzzy_config/util/platform/impl/PlatformApiImpl\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,130:1\n1205#2,2:131\n1282#2,4:133\n1068#2:137\n812#2,12:138\n296#2,2:150\n812#2,12:152\n296#2,2:164\n*S KotlinDebug\n*F\n+ 1 PlatformApiImpl.kt\nme/fzzyhmstrs/fzzy_config/util/platform/impl/PlatformApiImpl\n*L\n93#1:131,2\n93#1:133,4\n94#1:137\n111#1:138,12\n111#1:150,2\n116#1:152,12\n116#1:164,2\n*E\n"])
internal object PlatformApiImpl : PlatformApi {
   private final val regSupplierClass: Class<RegistrySupplier<*>> = RegistrySupplier::class.java
   private final val identifierClass: Class<Identifier> = Identifier::class.java

   public override fun isClient(): Boolean {
      return PlatformUtils.INSTANCE.isClient()
   }

   public override fun configDir(): File {
      return PlatformUtils.INSTANCE.configDir()
   }

   public override fun gameDir(): File {
      return PlatformUtils.INSTANCE.gameDir()
   }

   public override fun isModLoaded(mod: String): Boolean {
      return PlatformUtils.INSTANCE.isModLoaded(mod)
   }

   public override fun isDev(): Boolean {
      return PlatformUtils.INSTANCE.isDev()
   }

   public override fun devLogger(name: String): Logger {
      return DevLogger(name)
   }

   public override fun <T : Any> createRegistrar(namespace: String, registry: Registry<T>): Registrar<T> {
      return RegistrarImpl(namespace, registry)
   }

   public override fun <T> createRegistryBuilder(namespace: String): RegistryBuilder {
      return RegistryBuilderImpl(namespace)
   }

   public override fun <T : Any> buildRegistryTranslations(obj: T, prefix: String, lang: String, logWarnings: Boolean, builder: BiConsumer<String, String>) {
      this.buildRegistryTranslations(obj, prefix, lang, builder, logWarnings)
   }

   public override fun testVersion(id: String, version: String): Optional<Int> {
      var var3: Optional
      try {
         var3 = FabricLoader.getInstance().getModContainer(id).map({ p0: Any ->
            `$tmp0`(p0) as Int
         })
         var3 = var3
      } catch (var6: java.lang.Throwable) {
         FC.INSTANCE.DEVLOG.error("Critical error encountered parsing version in PlatformApi", var6)
         val var5: Optional = Optional.empty()
         var3 = var5
      }

      return var3
   }

   public override fun platform(): Platform {
      return Platform.FABRIC
   }

   private fun <T : Any> buildRegistryTranslations(obj: T, prefix: String, lang: String, builder: BiConsumer<String, String>, logWarnings: Boolean = true) {
      try {
         val e: KClass = JvmClassMappingKt.getKotlinClass(obj.getClass())
         var var10000: Field = JvmClassMappingKt.getJavaClass(e).getDeclaredFields()
         val props: java.lang.Iterable = ArraysKt.withIndex(var10000 as Array<Any>)
         val ex: java.util.Map = LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(props, 10)), 16))

         for (key in props) {
            val var38: Pair = TuplesKt.to(((key as IndexedValue).getValue() as Field).getName(), (key as IndexedValue).getIndex())
            ex.put(var38.getFirst(), var38.getSecond())
         }

         label148@ for (var30 in CollectionsKt.sortedWith(
            KClasses.getMemberProperties(e), PlatformApiImpl$buildRegistryTranslations$$inlined$sortedBy$1(MapsKt.toMutableMap(ex))
         )) {
            try {
               var10000 = ReflectJvmMapping.getJavaField(var30 as KProperty)
               if (var10000 != null && (regSupplierClass.isAssignableFrom(var10000.getType()) || identifierClass.isAssignableFrom(var10000.getType()))) {
                  val var32: Any = var30.get(obj)
                  if (var32 is RegistrySupplier) {
                     var10000 = (var32 as RegistrySupplier).getId()
                  } else {
                     if (var32 !is Identifier) {
                        continue
                     }

                     var10000 = var32 as Identifier
                  }

                  val var34: java.util.List = var30.getAnnotations()
                  val var74: java.lang.String = Util.makeDescriptionId(prefix, var10000)
                  var var19: java.lang.Iterable = var34
                  var `destination$iv$ivx`: java.util.Collection = ArrayList()

                  for (`element$iv$iv` in var19) {
                     if (`element$iv$iv` is Translatable.Name) {
                        `destination$iv$ivx`.add(`element$iv$iv`)
                     }
                  }

                  val var55: java.util.Iterator = (`destination$iv$ivx` as java.util.List).iterator()

                  while (true) {
                     if (var55.hasNext()) {
                        val var62: Any = var55.next()
                        if (!((var62 as Translatable.Name).lang == lang)) {
                           continue
                        }

                        var10000 = (Field)var62
                        break
                     }

                     var10000 = null
                     break
                  }

                  if (var10000 as Translatable.Name == null) {
                     FC.INSTANCE.LOGGER.error("  No $lang name entry for $var74")
                  }

                  val var36: Translatable.Name = var10000 as Translatable.Name
                  if (var10000 as Translatable.Name != null) {
                     builder.accept(var74, var36.value)
                  }

                  var19 = var34
                  `destination$iv$ivx` = ArrayList()

                  for (var71 in var19) {
                     if (var71 is Translatable.Desc) {
                        `destination$iv$ivx`.add(var71)
                     }
                  }

                  val var59: java.util.Iterator = (`destination$iv$ivx` as java.util.List).iterator()

                  while (true) {
                     if (var59.hasNext()) {
                        val var64: Any = var59.next()
                        if (!((var64 as Translatable.Desc).lang == lang)) {
                           continue
                        }

                        var10000 = (Field)var64
                     } else {
                        var10000 = null
                     }

                     if (var10000 as Translatable.Desc == null && logWarnings) {
                        FC.INSTANCE.LOGGER.warn("  No $lang description entry for $var74")
                     }

                     val var37: Translatable.Desc = var10000 as Translatable.Desc
                     if (var10000 as Translatable.Desc != null) {
                        builder.accept("$var74.desc", var37.value)
                     }
                     continue@label148
                  }
               }
            } catch (var24: Exception) {
               FC.INSTANCE.LOGGER.error("Critical error building registry translation for ${var30.getName()} in $obj", var24)
            }
         }
      } catch (var25: Exception) {
         FC.INSTANCE.LOGGER.error("Exception while building registry translations for $obj", var25)
      }
   }
}
