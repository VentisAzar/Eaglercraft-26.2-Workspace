package me.fzzyhmstrs.fzzy_config.screen.context

import com.mojang.serialization.Codec
import kotlin.enums.EnumEntries
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.util.StringRepresentable
import net.minecraft.util.StringRepresentable.EnumCodec
import net.peanuuutz.tomlkt.TomlElement
import net.peanuuutz.tomlkt.TomlElementKt

@SourceDebugExtension(["SMAP\nContextInput.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ContextInput.kt\nme/fzzyhmstrs/fzzy_config/screen/context/ContextInput\n+ 2 ArraysJVM.kt\nkotlin/collections/ArraysKt__ArraysJVMKt\n*L\n1#1,48:1\n37#2,2:49\n*S KotlinDebug\n*F\n+ 1 ContextInput.kt\nme/fzzyhmstrs/fzzy_config/screen/context/ContextInput\n*L\n42#1:49,2\n*E\n"])
public enum class ContextInput(id: String) : StringRepresentable {
   KEYBOARD("keyboard"),
   MOUSE("mouse");

   private final val id: String

   init {
      this.id = id
   }

   public open fun getSerializedName(): String {
      return this.id
   }

   @JvmStatic
   fun getEntries(): EnumEntries<ContextInput> {
      $ENTRIES
   }

   @JvmStatic
   fun {
      val var10000: EnumCodec = StringRepresentable.fromEnum({ 
         (getEntries() as java.util.Collection).toArray(arrayOfNulls(0)) as Array<ContextInput>
      })
      CODEC = var10000 as Codec<ContextInput>
   }

   public companion object {
      public final val CODEC: Codec<ContextInput>

      public fun fallback(): TomlElement {
         return TomlElementKt.TomlLiteral(ContextInput.KEYBOARD.id) as TomlElement
      }
   }
}
