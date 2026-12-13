package me.fzzyhmstrs.fzzy_config.util

import blue.endless.jankson.JsonArray
import blue.endless.jankson.JsonElement
import blue.endless.jankson.JsonNull
import blue.endless.jankson.JsonObject
import blue.endless.jankson.JsonPrimitive
import com.mojang.datafixers.util.Pair
import com.mojang.serialization.DataResult
import com.mojang.serialization.DynamicOps
import java.lang.annotation.Annotation
import java.util.ArrayList
import java.util.stream.Stream
import kotlin.jvm.internal.SourceDebugExtension
import net.peanuuutz.tomlkt.NativeDateTime_jvmKt
import net.peanuuutz.tomlkt.TomlArray
import net.peanuuutz.tomlkt.TomlArrayBuilder
import net.peanuuutz.tomlkt.TomlComment
import net.peanuuutz.tomlkt.TomlElement
import net.peanuuutz.tomlkt.TomlElementKt
import net.peanuuutz.tomlkt.TomlLiteral
import net.peanuuutz.tomlkt.TomlNull
import net.peanuuutz.tomlkt.TomlTable
import net.peanuuutz.tomlkt.TomlTableBuilder
import net.peanuuutz.tomlkt.TomlLiteral.Type

@SourceDebugExtension(["SMAP\nTomlOps.kt\nKotlin\n*S Kotlin\n*F\n+ 1 TomlOps.kt\nme/fzzyhmstrs/fzzy_config/util/TomlOps\n+ 2 _Maps.kt\nkotlin/collections/MapsKt___MapsKt\n*L\n1#1,279:1\n129#2:280\n158#2,3:281\n*S KotlinDebug\n*F\n+ 1 TomlOps.kt\nme/fzzyhmstrs/fzzy_config/util/TomlOps\n*L\n155#1:280\n155#1:281,3\n*E\n"])
public class TomlOps : DynamicOps<TomlElement> {
   public open fun empty(): TomlElement {
      return TomlNull.INSTANCE as TomlElement
   }

   public open fun createNumeric(i: Number): TomlElement {
      return TomlElementKt.TomlLiteral(i) as TomlElement
   }

   public open fun createByte(value: Byte): TomlElement {
      return TomlElementKt.TomlLiteral(value) as TomlElement
   }

   public open fun createShort(value: Short): TomlElement {
      return TomlElementKt.TomlLiteral(value) as TomlElement
   }

   public open fun createInt(value: Int): TomlElement {
      return TomlElementKt.TomlLiteral(value) as TomlElement
   }

   public open fun createLong(value: Long): TomlElement {
      return TomlElementKt.TomlLiteral(value) as TomlElement
   }

   public open fun createDouble(value: Double): TomlElement {
      return TomlElementKt.TomlLiteral(value) as TomlElement
   }

   public open fun createFloat(value: Float): TomlElement {
      return TomlElementKt.TomlLiteral(value) as TomlElement
   }

   public open fun createBoolean(value: Boolean): TomlElement {
      return TomlElementKt.TomlLiteral(value) as TomlElement
   }

   public open fun createString(value: String): TomlElement {
      var var2: TomlElement
      try {
         var2 = TomlElementKt.TomlLiteral(NativeDateTime_jvmKt.NativeLocalTime(value)) as TomlElement
      } catch (var13: java.lang.Throwable) {
         var var4: TomlLiteral
         try {
            var4 = TomlElementKt.TomlLiteral(NativeDateTime_jvmKt.NativeLocalDate(value))
         } catch (ex: java.lang.Throwable) {
            var var6: TomlLiteral
            try {
               var6 = TomlElementKt.TomlLiteral(NativeDateTime_jvmKt.NativeLocalDateTime(value))
            } catch (exx: java.lang.Throwable) {
               var var8: TomlLiteral
               try {
                  var8 = TomlElementKt.TomlLiteral(NativeDateTime_jvmKt.NativeOffsetDateTime(value))
               } catch (exxx: java.lang.Throwable) {
                  var8 = TomlElementKt.TomlLiteral(value)
               }

               var6 = var8
            }

            var4 = var6
         }

         var2 = var4 as TomlElement
      }

      return var2
   }

   public open fun remove(input: TomlElement, key: String): TomlElement {
      if (input is TomlTable) {
         val table: TomlTableBuilder = TomlTableBuilder((input as TomlTable).size())

         for (var5 in (input as java.util.Map).entrySet()) {
            val k: java.lang.String = var5.getKey() as java.lang.String
            val el: TomlElement = var5.getValue() as TomlElement
            if (!(k == key)) {
               TomlTableBuilder.element$default(table, k, el, null, 4, null)
            }
         }

         return table.build() as TomlElement
      } else {
         return input
      }
   }

   public open fun createList(input: Stream<TomlElement>): TomlElement {
      val array: TomlArrayBuilder = TomlArrayBuilder(0, 1, null)
      val var3: java.util.Iterator = input.iterator()

      while (var3.hasNext()) {
         val el: TomlElement = var3.next() as TomlElement
         TomlArrayBuilder.element$default(array, el, null, 2, null)
      }

      return array.build() as TomlElement
   }

   public open fun getStream(input: TomlElement): DataResult<Stream<TomlElement>> {
      if (input is TomlArray) {
         val var2: DataResult = DataResult.success((input as TomlArray).stream().filter({ p0: Any ->
            `$tmp0`(p0)
         }))
         return var2
      } else {
         val var10000: DataResult = DataResult.error({ 
            "Not a toml array: $`$input`"
         })
         return var10000
      }
   }

   public open fun createMap(map: Stream<Pair<TomlElement, TomlElement>>): TomlElement {
      val table: TomlTableBuilder = TomlTableBuilder(0, 1, null)
      val var3: java.util.Iterator = map.iterator()

      while (var3.hasNext()) {
         val pair: Pair = var3.next() as Pair
         val var10001: Any = (pair.getFirst() as TomlElement).getContent()
         val var10002: Any = pair.getSecond()
         TomlTableBuilder.element$default(table, var10001, var10002 as TomlElement, null, 4, null)
      }

      return table.build() as TomlElement
   }

   public open fun getMapValues(input: TomlElement): DataResult<Stream<Pair<TomlElement, TomlElement>>> {
      if (input !is TomlTable) {
         val var12: DataResult = DataResult.error({ 
            "Not a toml table: $`$input`"
         })
         return var12
      } else {
         val `$this$mapTo$iv$iv`: java.util.Map = input as java.util.Map
         val `destination$iv$iv`: java.util.Collection = ArrayList((input as java.util.Map).size())

         for (`item$iv$iv` in `$this$mapTo$iv$iv`.entrySet()) {
            val var10002: TomlLiteral = TomlElementKt.TomlLiteral(`item$iv$iv`.getKey() as java.lang.String)
            `destination$iv$iv`.add(Pair(var10002 as TomlElement, `item$iv$iv`.getValue()))
         }

         val var10000: DataResult = DataResult.success((`destination$iv$iv` as java.util.List).stream())
         return var10000
      }
   }

   public open fun mergeToMap(map: TomlElement, key: TomlElement, value: TomlElement): DataResult<TomlElement> {
      if (map is TomlTable) {
         val table: TomlTableBuilder = TomlTableBuilder(0, 1, null)
         TomlTableBuilder.elements$default(table, (map as TomlTable).getContent(), null, 2, null)

         try {
            TomlTableBuilder.element$default(table, key.getContent(), value, null, 4, null)
         } catch (var6: java.lang.Throwable) {
            val var7: DataResult = DataResult.error({ 
               "Not a valid map key: $`$key`"
            })
            return var7
         }

         val var8: DataResult = DataResult.success(table.build())
         return var8
      } else {
         val var10000: DataResult = DataResult.error({ 
            "Not a toml table: $`$map`"
         })
         return var10000
      }
   }

   public open fun mergeToList(list: TomlElement, value: TomlElement): DataResult<TomlElement> {
      if (list is TomlArray) {
         val array: TomlArrayBuilder = TomlArrayBuilder((list as TomlArray).size() + 1)
         TomlArrayBuilder.elements$default(array, list as java.util.List, null, 2, null)
         TomlArrayBuilder.element$default(array, value, null, 2, null)
         val var4: DataResult = DataResult.success(array.build())
         return var4
      } else {
         val var10000: DataResult = DataResult.error({ 
            "Not a toml array: $`$list`"
         })
         return var10000
      }
   }

   public open fun mergeToList(list: TomlElement, values: MutableList<TomlElement>): DataResult<TomlElement> {
      if (list is TomlArray) {
         val array: TomlArrayBuilder = TomlArrayBuilder((list as TomlArray).size() + values.size())
         TomlArrayBuilder.elements$default(array, list as java.util.List, null, 2, null)
         TomlArrayBuilder.elements$default(array, values, null, 2, null)
         val var4: DataResult = DataResult.success(array.build())
         return var4
      } else {
         val var10000: DataResult = DataResult.error({ 
            "Not a toml array: $`$list`"
         })
         return var10000
      }
   }

   public open fun getStringValue(input: TomlElement): DataResult<String> {
      if (input is TomlLiteral && (input as TomlLiteral).getType() === Type.String) {
         val var2: DataResult = DataResult.success((input as TomlLiteral).toString())
         return var2
      } else {
         val var10000: DataResult = DataResult.error({ 
            "Not a string: $`$input`"
         })
         return var10000
      }
   }

   public open fun getNumberValue(input: TomlElement): DataResult<Number> {
      if (input is TomlLiteral) {
         var var10: DataResult
         when (TomlOps.WhenMappings.$EnumSwitchMapping$0[(input as TomlLiteral).getType().ordinal()]) {
            1 -> {
               val var9: DataResult = DataResult.success(TomlElementKt.toLong(input as TomlLiteral))
               var10 = var9
            }
            2 -> {
               val var8: DataResult = DataResult.success(TomlElementKt.toDouble(input as TomlLiteral))
               var10 = var8
            }
            3 -> {
               val var7: DataResult = DataResult.success(if (TomlElementKt.toBoolean(input as TomlLiteral)) 1 else 0)
               var10 = var7
            }
            4 -> {
               var var3: DataResult
               try {
                  var3 = DataResult.success(java.lang.Long.parseLong((input as TomlLiteral).toString()))
               } catch (var5: java.lang.Throwable) {
                  var3 = DataResult.error({ 
                     "Not a number: $`$input`"
                  })
               }

               var10 = var3
               break
            }
            else -> {
               val var2: DataResult = DataResult.error({ 
                  "Not a number: $`$input`"
               })
               var10 = var2
            }
         }

         return var10
      } else {
         val var10000: DataResult = DataResult.error({ 
            "Not a number: $`$input`"
         })
         return var10000
      }
   }

   public open fun getBooleanValue(input: TomlElement): DataResult<Boolean> {
      var var2: DataResult
      try {
         var2 = DataResult.success(TomlElementKt.toBoolean(input as TomlLiteral))
         var2 = var2
      } catch (var5: java.lang.Throwable) {
         val var4: DataResult = DataResult.error({ 
            "Not a boolean: $`$input`"
         })
         var2 = var4
      }

      return var2
   }

   public open fun <U : Any?> convertTo(outOps: DynamicOps<U>, input: TomlElement): U {
      if (input is TomlTable) {
         return (U)this.convertMap(outOps, input)
      } else if (input is TomlArray) {
         return (U)this.convertList(outOps, input)
      } else if (input is TomlNull) {
         return (U)outOps.empty()
      } else {
         val literal: TomlLiteral = TomlElementKt.asTomlLiteral(input)
         when (TomlOps.WhenMappings.$EnumSwitchMapping$0[literal.getType().ordinal()]) {
            1 -> {
               val var6: Long = TomlElementKt.toLong(literal)
               return (U)(if (var6 <= 127L && var6 >= -128L)
                  outOps.createByte((byte)((int)var6))
                  else
                  (
                     if (var6 <= 32767L && var6 >= -32768L)
                        outOps.createShort((short)((int)var6))
                        else
                        (if (var6 <= 2147483647L && var6 >= -2147483648L) outOps.createInt((int)var6) else outOps.createLong(var6))
                  ))
            }
            2 -> {
               val d: Double = TomlElementKt.toDouble(literal)
               return (U)(if (d <= java.lang.Float.MAX_VALUE && d >= -java.lang.Float.MAX_VALUE) outOps.createFloat((float)d) else outOps.createDouble(d))
            }
            3 -> return (U)outOps.createBoolean(TomlElementKt.toBoolean(literal))
            4 -> return (U)outOps.createString(literal.toString())
            else -> return (U)outOps.createString(literal.toString())
         }
      }
   }

   @SourceDebugExtension(["SMAP\nTomlOps.kt\nKotlin\n*S Kotlin\n*F\n+ 1 TomlOps.kt\nme/fzzyhmstrs/fzzy_config/util/TomlOps$Companion\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fzzy_config.kt\nme/fzzyhmstrs/fzzy_config/Fzzy_configKt\n*L\n1#1,279:1\n296#2,2:280\n31#3:282\n*S KotlinDebug\n*F\n+ 1 TomlOps.kt\nme/fzzyhmstrs/fzzy_config/util/TomlOps$Companion\n*L\n36#1:280,2\n36#1:282\n*E\n"])
   public companion object {
      @JvmStatic
      public final val INSTANCE: TomlOps

      public fun convertToJson5(tomlTable: TomlTable): JsonObject {
         val obj: JsonObject = JsonObject()

         for (var4 in tomlTable.getContent().entrySet()) {
            var key: java.lang.String
            var value: TomlElement
            var var21: java.lang.String
            run label53@{
               key = var4.getKey() as java.lang.String
               value = var4.getValue() as TomlElement
               val var10000: java.util.List = tomlTable.getAnnotations().get(key) as java.util.List
               if (var10000 != null) {
                  val `$i$f$nullCast`: java.util.Iterator = var10000.iterator()

                  while (true) {
                     if (!`$i$f$nullCast`.hasNext()) {
                        var17 = null
                        break
                     }

                     val `element$iv`: Any = `$i$f$nullCast`.next()
                     if (`element$iv` as Annotation is TomlComment) {
                        var17 = `element$iv`
                        break
                     }
                  }

                  val var18: Any = var17 as Annotation
                  if (var17 as Annotation != null) {
                     var var19: TomlComment = (TomlComment)var18
                     if (var18 !is TomlComment) {
                        var19 = null
                     }

                     var19 = var19
                     if (var19 != null) {
                        var21 = var19.text()
                        return@label53
                     }
                  }
               }

               var21 = null
            }

            obj.put(key, this.convertElement(value), var21)
         }

         return obj
      }

      private fun convertElement(input: TomlElement): JsonElement {
         val var10000: JsonElement
         if (input is TomlTable) {
            var10000 = this.convertToJson5(input as TomlTable) as JsonElement
         } else if (input is TomlArray) {
            val arr: JsonArray = JsonArray()

            for (value in input as TomlArray) {
               arr.add(this.convertElement(value))
            }

            var10000 = arr as JsonElement
         } else if (input is TomlLiteral) {
            var var6: JsonPrimitive
            when (TomlOps.Companion.WhenMappings.$EnumSwitchMapping$0[(input as TomlLiteral).getType().ordinal()]) {
               1 -> var6 = JsonPrimitive(TomlElementKt.toBoolean(input as TomlLiteral))
               2 -> var6 = JsonPrimitive(TomlElementKt.toLong(input as TomlLiteral))
               3 -> var6 = JsonPrimitive(TomlElementKt.toDouble(input as TomlLiteral))
               else -> var6 = JsonPrimitive((input as TomlLiteral).toString())
            }

            var10000 = var6 as JsonElement
         } else {
            val var7: JsonNull = JsonNull.INSTANCE
            var10000 = var7 as JsonElement
         }

         return var10000
      }
   }
}
