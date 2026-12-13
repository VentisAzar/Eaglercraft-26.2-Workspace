package dev.isxander.zoomify.config

import dev.isxander.zoomify.utils.NameableEnumKt
import java.util.Locale
import kotlin.enums.EnumEntries
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.util.StringRepresentable
import net.minecraft.util.StringRepresentable.EnumCodec

public enum class SpyglassBehaviour(localisedName: Component) : NameableEnumKt, StringRepresentable {
   COMBINE("zoomify.spyglass_behaviour.combine"),
   OVERRIDE("zoomify.spyglass_behaviour.override"),
   ONLY_ZOOM_WHILE_HOLDING("zoomify.spyglass_behaviour.only_zoom_while_holding"),
   ONLY_ZOOM_WHILE_CARRYING("zoomify.spyglass_behaviour.only_zoom_while_carrying");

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
   fun getEntries(): EnumEntries<SpyglassBehaviour> {
      $ENTRIES
   }

   @JvmStatic
   fun `CODEC$values`(): Array<SpyglassBehaviour> {
      values()
   }

   @JvmStatic
   fun {
      val var10000: EnumCodec = StringRepresentable.fromEnum(dev/isxander/zoomify/config/SpyglassBehaviour##Lambda_0_166())
      CODEC = var10000
   }

   public companion object {
      public final val CODEC: EnumCodec<SpyglassBehaviour>
   }
}
