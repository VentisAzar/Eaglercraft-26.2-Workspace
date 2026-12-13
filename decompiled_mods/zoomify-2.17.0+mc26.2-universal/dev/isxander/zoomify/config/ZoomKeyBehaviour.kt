package dev.isxander.zoomify.config

import dev.isxander.zoomify.utils.NameableEnumKt
import java.util.Locale
import kotlin.enums.EnumEntries
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.util.StringRepresentable
import net.minecraft.util.StringRepresentable.EnumCodec

public enum class ZoomKeyBehaviour(localisedName: Component) : NameableEnumKt, StringRepresentable {
   HOLD("zoomify.zoom_key_behaviour.hold"),
   TOGGLE("zoomify.zoom_key_behaviour.toggle");

   public open val localisedName: Component

   init {
      this.localisedName = localisedName
   }

   public open fun getSerializedName(): String {
      val var10000: java.lang.String = this.name().toLowerCase(Locale.ROOT)
      return var10000
   }

   private constructor(localisedName: String)  {
      val var10003: MutableComponent = Component.translatable(localisedName)
      this(var10003 as Component)
   }

   @JvmStatic
   fun getEntries(): EnumEntries<ZoomKeyBehaviour> {
      $ENTRIES
   }

   @JvmStatic
   fun `CODEC$values`(): Array<ZoomKeyBehaviour> {
      values()
   }

   @JvmStatic
   fun {
      val var10000: EnumCodec = StringRepresentable.fromEnum(dev/isxander/zoomify/config/ZoomKeyBehaviour##Lambda_0_154())
      CODEC = var10000
   }

   public companion object {
      public final val CODEC: EnumCodec<ZoomKeyBehaviour>
   }
}
