package dev.isxander.zoomify.config

import dev.isxander.zoomify.utils.NameableEnumKt
import java.util.Locale
import kotlin.enums.EnumEntries
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.util.StringRepresentable
import net.minecraft.util.StringRepresentable.EnumCodec

public enum class SoundBehaviour(localisedName: Component) : NameableEnumKt, StringRepresentable {
   NEVER("zoomify.sound_behaviour.never"),
   ALWAYS("zoomify.sound_behaviour.always"),
   ONLY_SPYGLASS("zoomify.sound_behaviour.only_spyglass"),
   WITH_OVERLAY("zoomify.sound_behaviour.with_overlay");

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
   fun getEntries(): EnumEntries<SoundBehaviour> {
      $ENTRIES
   }

   @JvmStatic
   fun `CODEC$values`(): Array<SoundBehaviour> {
      values()
   }

   @JvmStatic
   fun {
      val var10000: EnumCodec = StringRepresentable.fromEnum(dev/isxander/zoomify/config/SoundBehaviour##Lambda_0_166())
      CODEC = var10000
   }

   public companion object {
      public final val CODEC: EnumCodec<SoundBehaviour>
   }
}
