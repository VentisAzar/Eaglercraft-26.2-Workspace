package net.fabricmc.language.kotlin

import java.lang.invoke.MethodHandle
import java.lang.invoke.MethodHandleProxies
import java.lang.invoke.MethodHandles
import java.util.ArrayList
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.reflect.KClass
import kotlin.reflect.KFunction
import kotlin.reflect.KProperty1
import kotlin.reflect.KType
import kotlin.reflect.full.KClasses
import kotlin.reflect.jvm.KTypesJvm
import kotlin.reflect.jvm.ReflectJvmMapping
import net.fabricmc.loader.api.LanguageAdapter
import net.fabricmc.loader.api.LanguageAdapterException
import net.fabricmc.loader.api.ModContainer

@SourceDebugExtension(["SMAP\nKotlinAdapter.kt\nKotlin\n*S Kotlin\n*F\n+ 1 KotlinAdapter.kt\nnet/fabricmc/language/kotlin/KotlinAdapter\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 ArraysJVM.kt\nkotlin/collections/ArraysKt__ArraysJVMKt\n*L\n1#1,121:1\n742#2,9:122\n777#2:133\n873#2,2:134\n37#3,2:131\n*S KotlinDebug\n*F\n+ 1 KotlinAdapter.kt\nnet/fabricmc/language/kotlin/KotlinAdapter\n*L\n33#1:122,9\n68#1:133\n68#1:134,2\n33#1:131,2\n*E\n"])
public open class KotlinAdapter : LanguageAdapter {
   public open fun <T : Any> create(mod: ModContainer, value: String, type: Class<T>): T {
      var var49: java.util.List
      run label158@{
         val var26: java.util.List = StringsKt.split$default(value, arrayOf("::"), false, 0, 6, null)
         if (!var26.isEmpty()) {
            val k: java.util.ListIterator = var26.listIterator(var26.size())

            while (k.hasPrevious()) {
               if ((k.previous() as java.lang.String).length() != 0) {
                  var49 = CollectionsKt.take(var26, k.nextIndex() + 1)
                  return@label158
               }
            }
         }

         var49 = CollectionsKt.emptyList()
      }

      val methodSplit: Array<java.lang.String> = var49.toArray(arrayOfNulls(0))
      if (methodSplit.length >= 3) {
         throw LanguageAdapterException("Invalid handle format: $value")
      } else {
         var var32: Class
         try {
            val var50: Class = Class.forName(methodSplit[0])
            var32 = var50
         } catch (var23: ClassNotFoundException) {
            throw LanguageAdapterException(var23)
         }

         val var33: KClass = JvmClassMappingKt.getKotlinClass(var32)
         when (methodSplit.length) {
            1 -> {
               if (type.isAssignableFrom(var32)) {
                  var var56: Any = var33.getObjectInstance()
                  if (var56 == null) {
                     var56 = null
                  }

                  if (var56 == null) {
                     var var35: Any
                     try {
                        var56 = KClasses.createInstance(var33)
                        var35 = var56
                     } catch (var22: Exception) {
                        throw LanguageAdapterException(var22)
                     }

                     var56 = var35
                  }

                  return (T)var56
               }

               throw LanguageAdapterException("Class ${var32.getName()} cannot be cast to ${type.getName()}!")
            }
            2 -> {
               var var51: Any = var33.getObjectInstance()
               if (var51 == null) {
                  val var39: KotlinAdapter = this
                  var51 = LanguageAdapter.getDefault().create(mod, value, type)
                  return (T)var51
               } else {
                  val var34: Any = var51
                  val ex: java.lang.Iterable = KClasses.getMemberFunctions(var51.getClass()::class)
                  val var14: java.util.Collection = ArrayList()

                  for (var17 in ex) {
                     if ((var17 as KFunction).getName() == methodSplit[1]) {
                        var14.add(var17)
                     }
                  }

                  val methodList: java.util.List = var14 as java.util.List
                  val var43: java.util.Iterator = KClasses.getDeclaredMemberProperties(var33).iterator()

                  while (true) {
                     if (var43.hasNext()) {
                        val var45: Any = var43.next()
                        if (!((var45 as KProperty1).getName() == methodSplit[1])) {
                           continue
                        }

                        var51 = var45
                        break
                     }

                     var51 = null
                     break
                  }

                  val var36: KProperty1 = var51 as KProperty1
                  if (var51 as KProperty1 != null) {
                     val var41: KProperty1 = var36

                     try {
                        val var46: KType = var41.getReturnType()
                        if (!methodList.isEmpty()) {
                           throw LanguageAdapterException("Ambiguous $value - refers to both field and method!")
                        }

                        if (!KClasses.isSuperclassOf(JvmClassMappingKt.getKotlinClass(type), KTypesJvm.getJvmErasure(var46))) {
                           throw LanguageAdapterException("Field $value cannot be cast to ${type.getName()}!")
                        }

                        var51 = var41.get(var34)
                        return (T)var51
                     } catch (var24: NoSuchFieldException) {
                     } catch (var25: IllegalAccessException) {
                        throw LanguageAdapterException("Field $value cannot be accessed!", var25)
                     }
                  }

                  if (!type.isInterface()) {
                     throw LanguageAdapterException("Cannot proxy method $value to non-interface type ${type.getName()}!")
                  } else if (methodList.isEmpty()) {
                     throw LanguageAdapterException("Could not find $value!")
                  } else if (methodList.size() >= 2) {
                     throw LanguageAdapterException("Found multiple method entries of name $value!")
                  } else {
                     var var38: MethodHandle
                     try {
                        var38 = MethodHandles.lookup().unreflect(ReflectJvmMapping.getJavaMethod(methodList.get(0) as KFunction)).bindTo(var34)
                     } catch (var21: Exception) {
                        throw LanguageAdapterException("Failed to create method handle for $value!", var21)
                     }

                     val var37: MethodHandle = var38

                     try {
                        var51 = MethodHandleProxies.asInterfaceInstance(type, var37)
                        return (T)var51
                     } catch (var20: Exception) {
                        throw LanguageAdapterException(var20)
                     }
                  }
               }
            }
            else -> throw LanguageAdapterException("Invalid handle format: $value")
         }
      }
   }
}
